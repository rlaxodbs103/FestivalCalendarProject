import { useState, useEffect } from "react";
import { useParams, useNavigate, Link } from "react-router";
import { formatPeriod } from "../js/format";

// 진행 상태 -> 배지 CSS 클래스
const STATUS_CLASS = {
  "진행 중": "badge ongoing",
  "예정": "badge upcoming",
  "종료": "badge ended",
};

function FestivalDetail() {
  // 주소 /festivals/2786391 의 :id 자리 값
  const { id } = useParams();
  const navigate = useNavigate();

  const [festival, setFestival] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let ignore = false;

    async function loadFestival() {
      setLoading(true);
      setError("");

      try {
        const response = await fetch(`/api/festivals/${id}`);

        // 404 : Controller가 "없는 축제"라고 알려준 경우
        if (response.status === 404) {
          throw new Error("없는 축제입니다.");
        }
        if (!response.ok) {
          throw new Error("축제 정보를 불러오지 못했습니다.");
        }

        const data = await response.json();
        if (!ignore) {
          setFestival(data);
        }
      } catch (err) {
        if (!ignore) {
          setError(err.message);
        }
      }

      if (!ignore) {
        setLoading(false);
      }
    }

    loadFestival();
    return () => {
      ignore = true;
    };
  }, [id]);

  // 목록으로 돌아가기
  // - 목록에서 들어왔으면 뒤로 가기 -> 보던 지역·월·페이지가 그대로
  // - 주소를 직접 입력해서 들어왔으면 뒤로 갈 곳이 없으니 첫 화면으로
  function goBack() {
    if (window.history.state && window.history.state.idx > 0) {
      navigate(-1);
    } else {
      navigate("/");
    }
  }

  // 1) 로딩
  if (loading) {
    return <p className="message">불러오는 중...</p>;
  }

  // 2) 오류
  if (error) {
    return (
      <div>
        <p className="message error">{error}</p>
        <Link to="/" className="back-link">← 목록으로</Link>
      </div>
    );
  }

  // 3) 상세 화면
  return (
    <div className="detail">
      <button type="button" className="back-link" onClick={goBack}>← 목록으로</button>

      <div className="detail-top">
        {/* 왼쪽 : 포스터 이미지 */}
        <div className="detail-image">
          {festival.image ? (
            <img src={festival.image} alt={festival.title} />
          ) : (
            <div className="no-image">이미지 없음</div>
          )}
        </div>

        {/* 오른쪽 : 기본 정보 + 행사 소개 */}
        <div className="detail-info">
          {/* 진행 상태 배지 (상태 값이 있을 때만) */}
          {festival.status && (
            <span className={STATUS_CLASS[festival.status] ?? "badge"}>{festival.status}</span>
          )}

          <h2>{festival.title}</h2>

          <div className="info-list">
            <div className="info-row">
              <span className="info-label">기간</span>
              <span>{formatPeriod(festival.startDate, festival.endDate)}</span>
            </div>

            <div className="info-row">
              <span className="info-label">주소</span>
              <div>
                {festival.address || "-"}
                {/* 좌표가 있어 링크를 만들었을 때만 */}
                {festival.mapUrl && (
                  <a href={festival.mapUrl} target="_blank" rel="noreferrer" className="map-link">
                    카카오맵에서 위치 보기 ↗
                  </a>
                )}
              </div>
            </div>

            <div className="info-row">
              <span className="info-label">운영시간</span>
              <span className="multiline">{festival.playTime || "-"}</span>
            </div>

            <div className="info-row">
              <span className="info-label">요금</span>
              <span className="multiline">{festival.fee || "-"}</span>
            </div>

            <div className="info-row">
              <span className="info-label">문의</span>
              <span>{festival.tel || "-"}</span>
            </div>

            <div className="info-row">
              <span className="info-label">홈페이지</span>
              <span>
                {festival.homepage ? (
                  <a href={festival.homepage} target="_blank" rel="noreferrer">
                    행사 홈페이지 바로가기 ↗
                  </a>
                ) : (
                  "-"
                )}
              </span>
            </div>
          </div>

          <section className="box">
            <h3>행사 소개</h3>
            <p className="multiline">{festival.overview || "등록된 소개글이 없습니다."}</p>
          </section>
        </div>
      </div>

      {/* 아래 : 행사 세부 내용 및 프로그램 */}
      <section className="box">
        <h3>행사 세부 내용 및 프로그램</h3>
        <p className="multiline">{festival.program || "등록된 프로그램 정보가 없습니다."}</p>
      </section>
    </div>
  );
}

export default FestivalDetail;
