package com.example.festival.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class FestivalDetailDTO {
	
//	detailCommon2
	private String id;			// contentid - 축제 고유번호
	private String title;		// title - 축제 이름
	private String image;		// firstimage - 대표 이미지
	private String address;		// addr1 - 주소
	private String mapx;		// mapX - 경도
	private String mapy;		// mapY - 위도
	private String tel;			// tel - 문의 전화번호
	private String homepage;	// homepage - 축제 관련 홈페이지 주소 링크
	private String overview;	// overview - 축제 소개
	
//	detailIntro2
	private String startDate;	// eventstartdate - 기간(시작일)
	private String endDate;		// eventenddate - 기간(종료일)
	private String playTime;	// playtime - 축제 운영시간
	private String fee;			// usetimefestival - 요금 
	private String program;		// program - 축제 상세 소개(프로그램 설명)
	
//	Service에서 만들 값
	private String mapUrl;		// 카카오맵 링크 (mapx, mapy로 생성 / 없을 경우 빈 문자열)
	private String status;		// 진행 상태 표시 (진행중, 예정, 종료)
}
