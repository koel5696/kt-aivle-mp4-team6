import { useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { useToast } from '../../../shared/contexts/ToastContext.js';
import MyBookList from '../components/MyBookList.jsx';
import LikedBookList from '../components/LikedBookList.jsx';
import '../../books/styles/BookList.css';
import '../styles/Mypage.css';
import { useAuth } from '../../../shared/contexts/AuthContext.js';

const TABS = [
  {
    key: 'books',
    icon: 'bi-bookmark-star-fill',
    label: '내 서재',
    Panel: MyBookList,
  },
  {
    key: 'likes',
    icon: 'bi-bookmark-heart-fill',
    label: '좋아요 목록',
    Panel: LikedBookList,
  },
];

export default function Mypage() {
  const navigate = useNavigate();
  const toast = useToast();
  const [, setSearchParams] = useSearchParams();

  const { user, loading, logoutState } = useAuth();
  const [activeKey, setActiveKey] = useState(TABS[0].key);

  async function handleLogout() {
    try {
      await logoutState();
      toast.success('로그아웃 되었어요');
      navigate('/');
    } catch (error) {
      toast.error(error.message);
    }
  }

  function handleTabChange(key) {
    setActiveKey(key);
    setSearchParams({});
  }

  const { Panel } = TABS.find((tab) => tab.key === activeKey);

  if (loading) {
    return <section className="mypage">사용자 정보를 불러오는 중...</section>;
  }

  return (
    <section className="mypage">
      <div className="mypage-profile">
        <i className="bi-person-circle" />
        <div className="mypage-info">
          <h2 className="mypage-name">{user?.name || '이름'}</h2>
          <p className="mypage-email">{user?.email || '이메일'}</p>
        </div>
        <button type="button" className="mypage-logout" onClick={handleLogout}>
          로그아웃
        </button>
      </div>

      <div className="mypage-tabs" role="tablist">
        {TABS.map((tab) => (
          <button
            key={tab.key}
            type="button"
            role="tab"
            aria-selected={tab.key === activeKey}
            className={`mypage-tab${tab.key === activeKey ? ' is-active' : ''}`}
            onClick={() => handleTabChange(tab.key)}
          >
            <i className={`${tab.icon} tab-icon ${tab.key === activeKey ? ' is-active' : ''}`} />
            {tab.label}
          </button>
        ))}
      </div>

      <div className="mypage-panel" role="tabpanel">
        <Panel key={activeKey} />
      </div>
    </section>
  );
}
