// 시, 도 코드 목록 (법정동 시·도 코드 lDongRegnCd)
// - code가 빈 문자열("")이면 "전체" : Spring Boot가 지역 조건 없이 조회한다

const regions = [
  { code: "", name: "전체" },
  { code: "11", name: "서울" },
  { code: "26", name: "부산" },
  { code: "27", name: "대구" },
  { code: "28", name: "인천" },
  { code: "12", name: "광주(전남광주)" },
  { code: "30", name: "대전" },
  { code: "31", name: "울산" },
  { code: "36110", name: "세종" },
  { code: "41", name: "경기" },
  { code: "51", name: "강원" },
  { code: "43", name: "충북" },
  { code: "44", name: "충남" },
  { code: "52", name: "전북" },
  { code: "47", name: "경북" },
  { code: "48", name: "경남" },
  { code: "50", name: "제주" },
];

export default regions;
