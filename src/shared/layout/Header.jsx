import { useCallback, useState } from 'react'
import { Link, NavLink, useLocation, useNavigate } from 'react-router-dom'
import LoginModal from '../../features/auth/components/LoginModal.jsx'
import './styles/Header.css'

export default function Header() {
  const [loginOpen, setLoginOpen] = useState(false)
  const [menuOpen, setMenuOpen] = useState(false)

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

  function closeMenu() {
    setMenuOpen(false)
  }

  return (
    <header className="header">
      <div className="container header-inner">
        <Link to="/" className="logo">
          <img src="/logo.png" alt="logo" className="logo-img" />
          <span>작가의 산책</span>
        </Link>

        <button
          type="button"
          className={`hamburger ${menuOpen ? 'active' : ''}`}
          onClick={() => setMenuOpen(prev => !prev)}
          aria-label={menuOpen ? '메뉴 닫기' : '메뉴 열기'}
          aria-expanded={menuOpen}
          aria-controls="header-nav"
        >
          <span></span>
          <span></span>
          <span></span>
        </button>

        <nav
          id="header-nav"
          className={`nav ${menuOpen ? 'open' : ''}`}
        >
          <NavLink to="/" end onClick={closeMenu}>
            도서 목록
          </NavLink>

          <NavLink to="/books/new" onClick={closeMenu}>
            신규 등록
          </NavLink>

          <button
            type="button"
            className="nav-login"
            onClick={() => {
              closeMenu()
              setLoginOpen(true)
            }}
          >
            로그인
          </button>

          <NavLink to="/signup" onClick={closeMenu}>
            회원가입
          </NavLink>

          <NavLink to="/mypage" onClick={closeMenu}>
            마이페이지
          </NavLink>
        </nav>
      </div>
      
      {loginOpen && (
        <LoginModal
          onClose={closeLogin}
          onLoginSuccess={handleLoginSuccess}
        />
      )}
    </header>
  )
}
