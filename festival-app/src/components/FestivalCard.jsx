import { Link } from "react-router";
import { formatPeriod, shortRegion } from "../js/format";

// festival : 축제 1개 {id, title, address, image, startDate, endDate, ...}
//  (부모 FestivalList가 보내주는 props)
function FestivalCard({ festival }) {
  return (
    // 카드 전체를 Link로 감싸서, 누르면 상세 주소(/festivals/고유번호)로 이동
    <Link to={`/festivals/${festival.id}`} className="card">
      {/* 이미지가 있으면 이미지, 없으면(빈 문자열) 회색 상자 */}
      <div className="card-image">
        {festival.image ? (
          <img src={festival.image} alt={festival.title} />
        ) : (
          <div className="no-image">이미지 없음</div>
        )}
      </div>

      <div className="card-body">
        <h3>{festival.title}</h3>
        <div className="card-meta">
          {/* 기간 : 2026.12.01 ~ 2027.01.05 */}
          <span>{formatPeriod(festival.startDate, festival.endDate)}</span>
          {/* 지역 : 주소 앞부분(시·도) */}
          <span className="card-region">{shortRegion(festival.address)}</span>
        </div>
      </div>
    </Link>
  );
}

export default FestivalCard;
