import { useToast } from '../../../shared/contexts/ToastContext.js';
import useModalBehavior from '../../../shared/hooks/useModalBehavior.js';
import { useAuth } from '../../../shared/contexts/AuthContext.js';
import useLogin from '../hooks/useLogin.js';
import '../styles/LoginModal.css';


export default function LoginModal({ onClose, onLoginSuccess }) {
  const toast = useToast();
  const { loginState } = useAuth();
  const { email,
    setEmail,
    password,
    setPassword,
    error,
    submitting,
    handleLogin } = useLogin();

  useModalBehavior(onClose);

  async function handleSubmit(event) {
    event.preventDefault();

    const result = await handleLogin();

    if (!result) return;

    await loginState();

    toast.success('로그인되었어요');
    onLoginSuccess?.(result);
    onClose();
  }

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div
        className="modal"
        role="dialog"
        aria-modal="true"
        aria-labelledby="login-title"
        onClick={(e) => e.stopPropagation()}
      >
        <button type="button" className="modal-close" onClick={onClose} aria-label="닫기">
          ×
        </button>
        <h2 id="login-title">로그인</h2>

        <form className="form" onSubmit={handleSubmit} noValidate>
          <label>
            이메일
            <input
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="example@email.com"
              autoComplete="email"
              autoFocus
            />
          </label>

          <label>
            비밀번호
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="비밀번호를 입력해주세요."
              autoComplete="current-password"
            />
          </label>

          {error && <p className="error">{error}</p>}

          <div className="btn-group">
            <button type="button" className="btn" onClick={onClose}>
              취소
            </button>
            <button className="btn btn-primary" type="submit" disabled={submitting}>
              {submitting ? '로그인 중…' : '로그인'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
