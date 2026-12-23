import { BrowserRouter, Routes, Route, Link } from 'react-router';
import './App.css'
import FestivalList from './components/FestivalList';
import FestivalDetail from './components/FestivalDetail';

function App() {

  return (
    <BrowserRouter>
      <header className='header'>
        {/* 모든 페이지 위에 항상 보이는 헤더 - 제목을 누르면 목록(/)으로 이동 */}
        <Link to="/">지역 축제 달력</Link>
      </header>

      <main className='main'>
        <Routes>
          {/* 목록(메인) 화면 */}
          <Route path='/' element={<FestivalList />} />
          {/* 상세 화면 - :id 자리에 축제 고유번호(contentid) */}
          <Route path='/festivals/:id' element={<FestivalDetail />} />
          <Route path='*' element={<p className='message'>없는 페이지입니다.</p>} />
        </Routes>
      </main>
    </BrowserRouter>
  );
}

export default App
