import { useState, useEffect } from "react";
import { useSearchParams } from "react-router";
import regions from "../js/region";
import FestivalCard from "./FestivalCard";
import Pagination from "./Pagination";

// 검색 조건(지역, 연·월, 검색어, 페이지)을 state가 아니라 "주소 뒤 ?값"에 저장한다
//   예) /?region=11&year=2026&month=12&keyword=빛&page=2
// 이렇게 하면 상세 화면에서 "목록으로"를 눌러 돌아와도 보던 조건과 페이지가 그대로 남는다
// useSearchParams() : 주소의 ?뒤 값을 읽고(get) 바꾸는(set) 함수

function FestivalList() {
  const [searchParams, setSearchParams] = useSearchParams();

  // 오늘 날짜 -> 월 기본값(이번 달)
  // useState(() => ...) : 처음 화면이 뜰 때 한 번만 오늘 날짜를 만든다
  const [today] = useState(() => new Date());

  // 주소에서 검색 조건 꺼내기 (없으면 기본값)
  // - 주소에서 꺼낸 값은 항상 문자열이라 숫자는 Number()로 바꾼다
  const region = searchParams.get("region") ?? "";                            // 기본 : 전체
  const year = Number(searchParams.get("year")) || today.getFullYear();     // 기본 : 올해
  const month = Number(searchParams.get("month")) || today.getMonth() + 1;  // 기본 : 이번 달 (getMonth는 0부터)
  const keyword = searchParams.get("keyword") ?? "";                          // 기본 : 검색 안 함
  const page = Number(searchParams.get("page")) || 1;                         // 기본 : 1페이지

  // 검색창에 치는 중인 글자 (검색 버튼을 누르기 전까지는 주소에 넣지 않는다)
  const [keywordInput, setKeywordInput] = useState(keyword);

  // 서버에서 받은 결과 state
  const [festivals, setFestivals] = useState([]);  // 축제 목록
  const [totalCount, setTotalCount] = useState(0); // 전체 개수
  const [totalPages, setTotalPages] = useState(0); // 전체 페이지 수
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  // 검색 조건 일부만 바꿔서 주소에 다시 저장하는 함수
  // changes : 바꿀 값만 담은 객체 (예: { page: 2 })
  function updateParams(changes) {
    const next = { region, year, month, keyword, page, ...changes };
    setSearchParams({
      region: next.region,
      year: String(next.year),
      month: String(next.month),
      keyword: next.keyword,
      page: String(next.page),
    });
  }

  // 검색 조건이 바뀔 때마다 Spring Boot에 목록 요청
  useEffect(() => {
    // 응답이 늦게 온 "이전 요청"의 결과가 화면을 덮어쓰지 않게 하는 표시
    let ignore = false;

    async function loadFestivals() {
      setLoading(true);
      setError("");

      try {
        // encodeURIComponent() : 한글 검색어를 주소에 넣을 수 있게 인코딩
        const url = `/api/festivals?region=${region}&year=${year}&month=${month}`
          + `&keyword=${encodeURIComponent(keyword)}&page=${page}`;

        const response = await fetch(url);
        if (!response.ok) {
          throw new Error("서버 오류");
        }

        const data = await response.json();

        if (!ignore) {
          setFestivals(data.items);
          setTotalCount(data.totalCount);
          setTotalPages(data.totalPages);
        }
      } catch (err) {
        if (!ignore) {
          setError("축제 정보를 불러오지 못했습니다.");
        }
        console.log(err);
      }

      if (!ignore) {
        setLoading(false);
      }
    }

    loadFestivals();

    // 조건이 또 바뀌어 다음 요청을 보내기 전에 실행됨 -> 이전 요청 결과는 무시
    return () => {
      ignore = true;
    };
  }, [region, year, month, keyword, page]);

  // 지역 선택 -> 1페이지부터 다시
  function handleRegionChange(e) {
    updateParams({ region: e.target.value, page: 1 });
  }

  // 월 이동 (diff : -1 이전 달, +1 다음 달)
  // 12월에서 다음 -> 다음 해 1월, 1월에서 이전 -> 지난 해 12월 (버튼 비활성화 없음)
  function moveMonth(diff) {
    let nextYear = year;
    let nextMonth = month + diff;

    if (nextMonth > 12) {
      nextMonth = 1;
      nextYear += 1;
    } else if (nextMonth < 1) {
      nextMonth = 12;
      nextYear -= 1;
    }

    updateParams({ year: nextYear, month: nextMonth, page: 1 });
  }

  // 검색 폼 제출
  function handleSearch(e) {
    e.preventDefault(); // 새로고침 방지
    updateParams({ keyword: keywordInput.trim(), page: 1 });
  }

  // 페이지 이동 + 화면 맨 위로
  function handlePageChange(nextPage) {
    updateParams({ page: nextPage });
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  return (
    <div>
      {/* -- 검색 조건 영역 -- */}
      <div className="toolbar">
        {/* 지역 선택 (드롭다운) */}
        <label className="field">
          <span>지역</span>
          <select value={region} onChange={handleRegionChange}>
            {regions.map((r) => (
              <option key={r.code} value={r.code}>{r.name}</option>
            ))}
          </select>
        </label>

        {/* 월 이동 */}
        <div className="month-nav">
          <button type="button" onClick={() => moveMonth(-1)} aria-label="이전 달">‹</button>
          <strong>{year}년 {month}월</strong>
          <button type="button" onClick={() => moveMonth(1)} aria-label="다음 달">›</button>
        </div>

        {/* 축제 이름 검색 */}
        <form className="search" onSubmit={handleSearch}>
          <span>검색어</span>
          <input
            value={keywordInput}
            onChange={(e) => setKeywordInput(e.target.value)}
            placeholder="축제 이름 입력"
          />
          <button type="submit">검색</button>
        </form>
      </div>

      {/* 로딩, 오류 */}
      {loading && <p className="message">불러오는 중...</p>}
      {error && <p className="message error">{error}</p>}

      {/* 목록 */}
      {!loading && !error && (
        <>
          <p className="summary">
            {year}년 {month}월 축제 <strong>{totalCount}</strong>건
            {keyword && <> · "{keyword}" 검색 결과</>}
          </p>

          {festivals.length === 0 && (
            <p className="message">조건에 맞는 축제가 없습니다.</p>
          )}

          <div className="card-list">
            {festivals.map((f) => (
              <FestivalCard key={f.id} festival={f} />
            ))}
          </div>

          <Pagination page={page} totalPages={totalPages} onChange={handlePageChange} />
        </>
      )}
    </div>
  );
}

export default FestivalList;
