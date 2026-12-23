package com.example.festival.controller;

import java.time.YearMonth;
import java.time.ZoneId;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.festival.dto.FestivalDetailDTO;
import com.example.festival.dto.FestivalPageDTO;
import com.example.festival.service.FestivalService;

@RestController
public class FestivalController {
	
	@Autowired
	private FestivalService festivalService;
	
//	[목록, 검색]
	@GetMapping("/api/festivals")
	public FestivalPageDTO list(
			@RequestParam(name = "region", defaultValue = "") String region,
			@RequestParam(name = "year", required = false) Integer year,
			@RequestParam(name = "month", required = false) Integer month,
			@RequestParam(name = "keyword", defaultValue = "") String keyword,
			@RequestParam(name = "page", defaultValue = "1") int page) {
		YearMonth now = YearMonth.now(ZoneId.of("Asia/Seoul"));

		int y = (year == null || year < 2000 || year > 2100) ? now.getYear() : year;
		int m = (month == null || month < 1 || month > 12) ? now.getMonthValue() : month;
		
		if(page < 1) {
			page = 1;
		}
		
		return festivalService.getFestivals(region, m, y, keyword, page);
	}
	
	
//	[상세]
	@GetMapping("/api/festivals/{id}")
	public ResponseEntity<FestivalDetailDTO> detail(@PathVariable(name = "id") String id) {
		FestivalDetailDTO dto = festivalService.getFestival(id);

		// 축제를 찾지 못했을 때 -> 404 (React가 "없는 축제입니다" 표시)
		if (dto == null) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(dto); // 200 + JSON
	} 
	
}
