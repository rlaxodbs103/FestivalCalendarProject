package com.example.festival.service;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.example.festival.dto.FestivalDTO;
import com.example.festival.dto.FestivalDetailDTO;
import com.example.festival.dto.FestivalPageDTO;

import tools.jackson.databind.JsonNode;

@Service
public class FestivalService {
	
	// 관광공사 서비스 기본 주소
	private static final String BASE_URL = "https://apis.data.go.kr/B551011/KorService2";
	
	// 모든 요청에 붙는 필수 파라미터 3종
	private static final String COMMON_PARAMS = "&MobileOS=ETC&MobileApp=FestivalApp&_type=json";
	
	// 한 페이지에 보여줄 카드 수
	public static final int PAGE_SIZE = 6;
	
	// 공공 API 날짜 형식 yyyyMMdd (예: 20261201)
	private static final DateTimeFormatter YMD = DateTimeFormatter.BASIC_ISO_DATE;

	// "오늘"의 기준 시간대 (서버가 해외에 있어도 한국 날짜로 계산)
	private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

	// application.properties 의 인증키
	@Value("${festival.api.key}")
	private String serviceKey;

	// 다른 서버(공공 API)를 부르는 도구
	private final RestClient restClient = RestClient.create();
	
	
//	[목록] 지역, 월, 검색어에 맞는 축제를 시작일 빠른 순으로 6개씩
	public FestivalPageDTO getFestivals(String region, int month, int year, String keyword, int page) {
		
		// 선택한 달의 첫날과 마지막 날 (예: 2026-12-01 ~ 2026-12-31)
		YearMonth ym = YearMonth.of(year, month);
		LocalDate monthStart = ym.atDay(1);
		LocalDate monthEnd = ym.atEndOfMonth();
		
		// 공공 api에서 그 달 1일 이후의 축제를 모두 받아온다
		List<FestivalDTO> all = fetchFestivals(monthStart, region);
		
		// 그 중, 조건에 맞는 것만 남기기
		String kw = keyword == null ? "" : keyword.trim();
		List <FestivalDTO> filterList = new ArrayList<>();
		
		for (FestivalDTO f : all) {
			LocalDate start = parseDate(f.getStartDate());
			LocalDate end = parseDate(f.getEndDate());
			
			if(start == null || end == null) {
				continue;
			}
			
			if(start.isAfter(monthEnd) || end.isBefore(monthStart)) {
				continue;
			}
			
			if(!kw.isEmpty() && !f.getTitle().contains(kw)) {
				continue;
			}
			
			filterList.add(f);
		}
		
		// 시작일 빠른 순 정렬(같을 시, 이름순 정렬)
		filterList.sort(Comparator.comparing(FestivalDTO::getEndDate)
				.thenComparing(FestivalDTO::getTitle));

		// 페이지 계산 후 앞 6개만 잘라서 응답
		int totalCount = filterList.size();
		int totalPages = (int)Math.ceil((double)totalCount / PAGE_SIZE);
		
		// 없는 페이지를 요청하면 1 ~ 마지막 페이지 사이로 맞춘다
		int existPage = Math.max(1, Math.min(page, Math.max(totalPages, 1)));
		int from = (existPage - 1) * PAGE_SIZE;
		int to = Math.min(from + PAGE_SIZE, totalCount);
		
		FestivalPageDTO result = new FestivalPageDTO();
		result.setTotalCount(totalCount);
		result.setPage(existPage);
		result.setTotalPages(totalPages);
		result.setItems(new ArrayList<>(filterList.subList(from, to)));
		return result;
	}
	
//	[상세] 축제 하나 - 공통 정보 + 소개 정보를 합쳐서 돌려준다
//	찾으면 FestivalDetailDTO, 없으면 null (-)

	public FestivalDetailDTO getFestival(String id) {
		
		// 공통정보 (detailCommon2)
		String commonUrl = BASE_URL + "/detailCommon2"
				+ "?serviceKey=" + serviceKey
				+ COMMON_PARAMS
				+ "&contentId=" + id;

		JsonNode common = callApi(commonUrl).path("items").path("item").path(0);

//		데이터가 없을 경우
//		: 받은 id가 없는 번호라 배열이 비어 있으면 null 반환
		if (common.isMissingNode()) {
			return null;
		}
		
		// 소개정보 (detailIntro2, contentType 추가로 필요)
		String introUrl = BASE_URL + "/detailIntro2"
				+ "?serviceKey=" + serviceKey
				+ COMMON_PARAMS
				+ "&contentId=" + id
				+ "&contentTypeId=15";

		JsonNode intro = callApi(introUrl).path("items").path("item").path(0);

		// 두 응답을 하나의 DTO로 합치기
		FestivalDetailDTO dto = new FestivalDetailDTO();
		
		// 공통정보
		dto.setId(common.path("contentid").asString());
		dto.setTitle(common.path("title").asString());
		dto.setImage(common.path("firstimage").asString());
		dto.setAddress(common.path("addr1").asString());
		dto.setMapx(common.path("mapx").asString());
		dto.setMapy(common.path("mapy").asString());
		dto.setTel(common.path("tel").asString());
		dto.setHomepage(extractUrl(common.path("homepage").asString()));
		dto.setOverview(cleanText(common.path("overview").asString()));

		// 소개정보
		dto.setStartDate(intro.path("eventstartdate").asString());
		dto.setEndDate(intro.path("eventenddate").asString());
		dto.setPlayTime(cleanText(intro.path("playtime").asString()));
		dto.setFee(cleanText(intro.path("usetimefestival").asString()));
		dto.setProgram(cleanText(intro.path("program").asString()));

		// 직접 만들어 넣는 값
		dto.setMapUrl(makeMapUrl(dto.getTitle(), dto.getMapy(), dto.getMapx()));
		dto.setStatus(makeStatus(dto.getStartDate(), dto.getEndDate()));

		return dto;
	}
	
	
//	searchFestivals2 호출하는 함수 (fetchFestivals)
	private List<FestivalDTO> fetchFestivals(LocalDate from, String region){
		List<FestivalDTO> list = new ArrayList<>();
		
		String url = BASE_URL + "/searchFestival2"
				+ "?serviceKey=" + serviceKey
				+ COMMON_PARAMS
				+ "&eventStartDate=" + from.format(YMD) // 행사 시작일 (필수)
				+ "&arrange=A"                          // 정렬은 우리가 직접 하므로 일단 제목순으로 받음
				+ "&numOfRows=1000"
				+ "&pageNo=1";

			// 지역이 "전체"(빈 문자열)가 아니면 지역 코드 추가
		if (region != null) {
			url += "&lDongRegnCd=" + region;
		}

		JsonNode body = callApi(url);
		for (JsonNode item : items(body)) {
			list.add(toFestival(item));
		}

		return list;
	}
	
	
	
// [공통] 공공 API 호출 -> 응답의 body 부분만 돌려준다
	private JsonNode callApi(String url) {
		// URI.create(url) : 완성된 주소를 넘겨서 Spring이 한 번 더 인코딩하지 않게 한다
		JsonNode root = restClient.get()
				.uri(URI.create(url))
				.retrieve()
				.body(JsonNode.class);

		// resultCode가 "0000"이 아니면 공공 API가 실패를 알려온 것
		String resultCode = root.path("response").path("header").path("resultCode").asString();
		if (!"0000".equals(resultCode)) {
			System.out.println("공공데이터 API 오류 응답 : " + root);
			throw new RuntimeException("공공데이터 API 호출 실패");
		}
		return root.path("response").path("body");
	}

// body.items.item 을 List로 꺼낸다
// - 결과가 없으면 items가 빈 문자열("")로 와서 item이 없다 -> 빈 List
// - 결과가 1개일 때 배열이 아니라 객체로 오는 경우도 대비
	private List<JsonNode> items(JsonNode body) {
		List<JsonNode> list = new ArrayList<>();
		JsonNode item = body.path("items").path("item");

		if (item.isArray()) {
			for (JsonNode node : item) {
				list.add(node);
			}
		} else if (item.isObject()) {
			list.add(item);
		}
		return list;
	}

//	[공통] 공공 API의 item 하나 -> FestivalDTO로 저장
	private FestivalDTO toFestival(JsonNode item) {
        FestivalDTO dto = new FestivalDTO();
        dto.setId(item.path("contentid").asString());
        dto.setTitle(item.path("title").asString());
        dto.setAddress(item.path("addr1").asString());
        dto.setRegionCode(item.path("lDongRegnCd").asString());
        dto.setImage(item.path("firstimage2").asString());
        dto.setStartDate(item.path("eventstartdate").asString());
        dto.setEndDate(item.path("eventenddate").asString());
        return dto;
    }

	
//	============================================
//					필요 함수 정리
//	============================================
	
	
//	문자열을 LocalDate로 캐스팅하는 함수 (parseDate)
	private LocalDate parseDate(String yyyymmdd) {
		if(yyyymmdd == null || yyyymmdd.isBlank()) {
			return null;
		}
		try {
			return LocalDate.parse(yyyymmdd, YMD);
		}catch(DateTimeParseException e) {
			return null;
		}
	}


//	homepage 정리 (extractUrl)
//	- 주소가 1개면 -> 주소만 잘라서 보낸다 (React가 링크로 만든다)
//	- 주소가 없거나 2개 이상이면 -> 받은 글자 그대로 보낸다 (React가 글자로 보여준다)

	private String extractUrl(String homepage) {
		int start = homepage.indexOf("http");

		// 주소가 없으면 그대로
		if (start == -1) {
			return homepage;
		}
		
		// 주소가 2개 이상이면 그대로
		if (homepage.indexOf("http", start + 1) != -1) {
			return homepage;
		}
		
		// 주소 1개 : http부터 띄어쓰기·줄바꿈 전까지 자르기
		int end = start;
		
		while (end < homepage.length() && !Character.isWhitespace(homepage.charAt(end))) {
			end++;
		}
		return homepage.substring(start, end);
	}

	
//	overview, program 등에 섞여 오는 <br>, 태그, &nbsp; 정리 (cleanText)
//	-> 줄바꿈은 \n 으로 남기고, React에서는 CSS(white-space: pre-line)로 줄을 바꾼다
	private String cleanText(String html) {
		if (html.isEmpty()) {
			return "";
		}
		return html
				.replaceAll("(?i)<br\\s*/?>\\r?\\n?", "\n") // <br>, <br/>, <BR /> -> 줄바꿈 (뒤에 붙은 줄바꿈은 한 번만)
				.replaceAll("<[^>]+>", "")           // 나머지 태그 제거
				.replace("&nbsp;", " ")
				.replace("&lt;", "<")
				.replace("&gt;", ">")
				.replace("&quot;", "\"")
				.replace("&#39;", "'")
				.replace("&amp;", "&")
				.replaceAll("\n{3,}", "\n\n")      // 빈 줄이 너무 많으면 2줄로
				.trim();
	}
		
	
//	카카오맵 링크 이동 (makeMapUrl)
	private String makeMapUrl(String title, String mapy, String mapx) {
		if (mapx.isEmpty() || mapy.isEmpty()) {
			return "";
		}
	// URLEncoder는 공백을 +로 바꾸므로 %20으로 다시 바꿔준다
		String name = URLEncoder.encode(title, StandardCharsets.UTF_8).replace("+", "%20");
		return "https://map.kakao.com/link/map/" + name + "," + mapy + "," + mapx;
	}

	
// 진행 상태 계산 - 오늘(한국 날짜)과 기간 비교 (makeStatus)
	private String makeStatus(String startDate, String endDate) {
		LocalDate start = parseDate(startDate);
		LocalDate end = parseDate(endDate);
		if (start == null || end == null) {
			return ""; // 기간 정보가 없으면 배지를 표시하지 않는다
		}

		LocalDate today = LocalDate.now(SEOUL);
		if (today.isBefore(start)) {
			return "예정";
		}
		if (today.isAfter(end)) {
			return "종료";
		}
		return "진행 중";
	}

}