// 페이지 번호 버튼 묶음
// - page       : 현재 페이지
// - totalPages : 전체 페이지 수
// - onChange   : 페이지 버튼을 눌렀을 때 실행할 함수 (부모가 보내줌)

// 한 번에 보여줄 페이지 번호 개수 (1 2 3 4 5 / 6 7 8 9 10 ...)
const BLOCK_SIZE = 5;

function Pagination({ page, totalPages, onChange }) {
  // 1페이지뿐이면 페이지 버튼을 그리지 않는다
  if (totalPages <= 1) {
    return null;
  }

  // 현재 페이지가 속한 묶음의 첫 번호, 끝 번호
  // 예) page 7 -> 6 ~ 10
  const blockStart = Math.floor((page - 1) / BLOCK_SIZE) * BLOCK_SIZE + 1;
  const blockEnd = Math.min(blockStart + BLOCK_SIZE - 1, totalPages);

  // [6, 7, 8, 9, 10] 같은 번호 배열 만들기
  const numbers = [];
  for (let n = blockStart; n <= blockEnd; n++) {
    numbers.push(n);
  }

  return (
    <div className="pagination">
      <button onClick={() => onChange(page - 1)} disabled={page === 1}>
        ‹ 이전
      </button>

      {numbers.map((n) => (
        <button
          key={n}
          onClick={() => onChange(n)}
          className={n === page ? "active" : ""}
        >
          {n}
        </button>
      ))}

      <button onClick={() => onChange(page + 1)} disabled={page === totalPages}>
        다음 ›
      </button>
    </div>
  );
}

export default Pagination;
