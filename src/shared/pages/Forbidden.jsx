import { Link } from 'react-router-dom';
import './styles/NotFound.css';

// 접근 불가 안내 화면
const MESSAGES = {
  unauthenticated: {
    icon: <i className="bi-shield-lock" aria-hidden="true" />,
    title: '로그인이 필요해요',
    desc: '이 페이지는 로그인 후에 이용할 수 있어요.\n로그인 후 다시 시도해주세요.',
  },
  forbidden: {
    icon: <i className="bi-shield-x" aria-hidden="true" />,
    title: '접근 권한이 없어요',
    desc: '작성자 본인만 수정/삭제할 수 있어요.',
  },
  alreadyAuthenticated: {
    icon: <i className="bi-person-check" aria-hidden="true" />,
    title: '이미 로그인되어 있어요',
    desc: '이미 로그인한 상태예요.\n로그아웃 후 다시 이용해주세요.',
  },
};

export default function Forbidden({ reason = 'unauthenticated', title, desc }) {
  const message = MESSAGES[reason] ?? MESSAGES.unauthenticated;

  return (
    <section className="not-found">
      <p className="not-found-icon">{message.icon}</p>
      <h2 className="not-found-title">{title ?? message.title}</h2>
      <p className="not-found-desc">{desc ?? message.desc}</p>
      <Link to="/" className="btn btn-primary">
        목록으로 돌아가기
      </Link>
    </section>
  );
}
