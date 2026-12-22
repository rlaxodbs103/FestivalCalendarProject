package com.example.festival.service;

import java.net.URI;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.example.festival.dto.FestivalDTO;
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
		
		List<FestivalDTO> all = fetchFestivals(monthStart, region);
		
		
		
	}
	
	
//	searchFestivals2 호출하는 fetchFestivals 함수
	private List<FestivalDTO> fetchFestivals(LocalDate from, String region){
		List<FestivalDTO> list = new ArrayList<>();
		
		String url = BASE_URL + "/searchFestival2"
				+ "?serviceKey=" + serviceKey
				+ COMMON_PARAMS
				+ "&eventStartDate=" + from.format(YMD) // 행사 시작일 (필수)
				+ "&arrange=A"                          // 정렬은 우리가 직접 하므로 제목순으로 받음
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
        dto.setImage(item.path("firstimage").asString());
        dto.setStartDate(item.path("eventstartdate").asString());
        dto.setEndDate(item.path("eventenddate").asString());
        return dto;
    }
}

