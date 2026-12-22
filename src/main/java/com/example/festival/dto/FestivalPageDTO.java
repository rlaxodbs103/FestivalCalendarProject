package com.example.festival.dto;

import java.util.List;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
// 목록 화면에 돌려줄 전체 응답
public class FestivalPageDTO {
	
	private int totalCount;				// 조건에 맞는 총 축제 개수
	private int page;					// 현재 페이지
	private int totalPages;				// 전체 페이지 수
	private List<FestivalDTO> items;	// 현재 페이지에 있는 축제 카드(최대 6개)
}
