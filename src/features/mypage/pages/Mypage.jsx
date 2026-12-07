import { useEffect, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { useToast } from '../../../shared/contexts/ToastContext.js';
import { fetchMyProfile, logout } from '../api/mypage.js';
import MyBookList from '../components/MyBookList.jsx';
import LikedBookList from '../components/LikedBookList.jsx';
import '../../books/styles/BookList.css';
import '../styles/Mypage.css';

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
  const [profile, setProfile] = useState({ name: '', email: '' });
  const [activeKey, setActiveKey] = useState(TABS[0].key);

  useEffect(() => {
    let ignore = false;
    fetchMyProfile().then((data) => {
      if (!ignore) setProfile(data);
    });
    return () => {
      ignore = true;
    };
  }, []);

  async function handleLogout() {
    await logout();
    toast.success('로그아웃 되었어요');
    navigate('/');
  }

  function handleTabChange(key) {
    setActiveKey(key);
    setSearchParams({});
  }

  const { Panel } = TABS.find((tab) => tab.key === activeKey);

  return (
    <section className="mypage">
      <div className="mypage-profile">
        <i className="bi-person-circle" aria-hidden="true" />
        <div className="mypage-info">
          <h2 className="mypage-name">{profile.name || '이름'}</h2>
          <p className="mypage-email">{profile.email || '이메일'}</p>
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
            <i
              className={`${tab.icon} tab-icon ${tab.key === activeKey ? ' is-active' : ''}`}
              aria-hidden="true"
            />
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
