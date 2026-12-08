import { useCallback, useState } from 'react';
import { Link, NavLink, useLocation, useNavigate } from 'react-router-dom';
import { useToast } from '../contexts/ToastContext.js';
import { useAuth } from '../contexts/AuthContext.js';
import LoginModal from '../../features/auth/components/LoginModal.jsx';
import './styles/Header.css';

export default function Header() {
  const [loginOpen, setLoginOpen] = useState(false);
  const [menuOpen, setMenuOpen] = useState(false);

  const closeLogin = useCallback(() => setLoginOpen(false), []);

  const navigate = useNavigate();
  const toast = useToast();
  const { isLoggedIn, loading, logoutState } = useAuth();
  const location = useLocation();

  function handleLoginSuccess() {
    if (location.pathname === '/signup') navigate('/');
  }

  async function handleLogout() {
    closeMenu();
    try {
      await logoutState();
      toast.success('로그아웃 되었어요');
      navigate('/');
    } catch (error) {
      toast.error(error.message);
    }
  }

  function closeMenu() {
    setMenuOpen(false);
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
          onClick={() => setMenuOpen((prev) => !prev)}
          aria-label={menuOpen ? '메뉴 닫기' : '메뉴 열기'}
          aria-expanded={menuOpen}
          aria-controls="header-nav"
        >
          <span></span>
          <span></span>
          <span></span>
        </button>

        <nav id="header-nav" className={`nav ${menuOpen ? 'open' : ''}`}>
          <NavLink to="/" end onClick={closeMenu}>
            도서 목록
          </NavLink>

          {!loading && isLoggedIn && (
            <>
              <NavLink to="/books/new" onClick={closeMenu}>
                신규 등록
              </NavLink>

              <NavLink to="/mypage" onClick={closeMenu}>
                마이페이지
              </NavLink>

              <button type="button" className="nav-login" onClick={handleLogout}>
                로그아웃
              </button>
            </>
          )}

          {!loading && !isLoggedIn && (
            <>
              <button
                type="button"
                className="nav-login"
                onClick={() => {
                  closeMenu();
                  setLoginOpen(true);
                }}
              >
                로그인
              </button>

              <NavLink to="/signup" onClick={closeMenu}>
                회원가입
              </NavLink>
            </>
          )}
        </nav>
      </div>

      {loginOpen && <LoginModal onClose={closeLogin} onLoginSuccess={handleLoginSuccess} />}
    </header>
  );
}
