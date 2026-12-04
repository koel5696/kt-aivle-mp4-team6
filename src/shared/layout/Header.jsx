import { useCallback, useState } from 'react'
import { Link, NavLink, useLocation, useNavigate } from 'react-router-dom'
import LoginModal from '../../features/auth/components/LoginModal.jsx'
import './styles/Header.css'

// C-01 공통 레이아웃: 로고 + 네비게이션
export default function Header() {
  const [loginOpen, setLoginOpen] = useState(false)
  const closeLogin = useCallback(() => setLoginOpen(false), [])

  const navigate = useNavigate()
  const location = useLocation()

  function handleLoginSuccess() {
    if (location.pathname === '/signup') 
      navigate('/')
  }

  // TODO: 로그인 여부 받아와서 메뉴 표시 항목 변경 예정
  // 로그인X: 도서 목록 / 로그인 / 회원가입
  // 로그인O: 도서 목록 / 신규 등록 / 프로필아이콘(마이페이지)

  return (
    <header className="header">
      <div className="container header-inner">
        <Link to="/" className="logo">
          <img src="/logo.png" alt="logo" className="logo-img" />
          <span>작가의 산책</span>
        </Link>
        <nav className="nav">
          <NavLink to="/" end>도서 목록</NavLink>
          <NavLink to="/books/new">신규 등록</NavLink>
          <button type="button" className="nav-login" onClick={() => setLoginOpen(true)}>
            로그인
          </button>
          <NavLink to="/signup">회원가입</NavLink>
          <NavLink to="/mypage">마이페이지</NavLink>
        </nav>
      </div>
      {loginOpen && <LoginModal onClose={closeLogin} onLoginSuccess={handleLoginSuccess} />}
    </header>
  )
}
