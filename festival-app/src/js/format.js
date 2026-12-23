// 화면에 보여줄 값을 다듬는 함수 모음

// "20261201" -> "2026.12.01"
export function formatDate(yyyymmdd) {
  if (!yyyymmdd || yyyymmdd.length !== 8) {
    return "";
  }
  return `${yyyymmdd.slice(0, 4)}.${yyyymmdd.slice(4, 6)}.${yyyymmdd.slice(6, 8)}`;
}

// 시작일, 종료일 -> "2026.12.01 ~ 2027.01.05"
export function formatPeriod(startDate, endDate) {
  const start = formatDate(startDate);
  const end = formatDate(endDate);
  if (!start && !end) {
    return "기간 정보 없음";
  }
  return `${start} ~ ${end}`;
}

// 주소의 첫 단어(시·도)를 짧은 이름으로
// "서울특별시 중구 세종대로 110" -> "서울"
const SHORT_NAMES = {
  서울특별시: "서울",
  부산광역시: "부산",
  대구광역시: "대구",
  인천광역시: "인천",
  광주광역시: "광주",
  대전광역시: "대전",
  울산광역시: "울산",
  세종특별자치시: "세종",
  경기도: "경기",
  강원특별자치도: "강원",
  강원도: "강원",
  충청북도: "충북",
  충청남도: "충남",
  전북특별자치도: "전북",
  전라북도: "전북",
  전라남도: "전남",
  경상북도: "경북",
  경상남도: "경남",
  제주특별자치도: "제주",
};

export function shortRegion(address) {
  if (!address) {
    return "";
  }
  const first = address.trim().split(" ")[0];
  return SHORT_NAMES[first] ?? first;
}
