package com.example.festival.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
// 목록 화면에서 축제 카드 1개에 들어갈 정보 - searchFestival2
public class FestivalDTO {
	
	private String id;			// contentid - 축제 고유번호(상세 화면 이동용)
	private String title;		// title - 축제 이름
	private String address;		// addr1 - 주소(카드에는 앞부분 시, 도만 간단히 표시)
	private String regionCode;	// lDongRegnCd - 지역 코드 번호
	private String image;		// firstimage - 대표 이미지 주소(없으면 빈 문자열)
	private String startDate;	// eventstartdate - 기간(시작일)
	private String endDate;		// eventenddate - 기간(종료일)
}
