import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useToast } from '../../../shared/contexts/ToastContext.js';
import '../styles/Signup.css';

const MAX_LENGTH = {
  name: 20,
  email: 50,
  password: 30,
};

const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

// 입력값 검증 — 문제가 있으면 안내 문구, 없으면 null
function validate({ name, email, password, passwordConfirm }) {
  if (!name.trim() || !email.trim() || !password || !passwordConfirm) {
    return '모든 항목을 입력하세요.';
  }
  if (!EMAIL_PATTERN.test(email.trim())) {
    return '올바른 이메일 형식이 아니에요.';
  }
  if (password.length < 8) {
    return '비밀번호는 8자 이상이어야 해요.';
  }
  if (password !== passwordConfirm) {
    return '비밀번호가 일치하지 않아요.';
  }
  return null;
}

export default function Signup() {
  const navigate = useNavigate();
  const toast = useToast();
  const [form, setForm] = useState({
    name: '',
    email: '',
    password: '',
    passwordConfirm: '',
  });
  const [error, setError] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  const { name, email, password, passwordConfirm } = form;

  function handleChange(event) {
    const { name, value } = event.target;
    setForm((prev) => ({ ...prev, [name]: value }));
  }

  async function handleSubmit(event) {
    event.preventDefault();
    const message = validate(form);
    if (message) {
      setError(message);
      return;
    }

    setSubmitting(true);
    setError(null);

    try {
      // TODO: 회원가입 API 호출 예정
      toast.success(`${name.trim()}님, 가입을 환영해요`);
      navigate('/');
    } catch (err) {
      toast.error(`회원가입에 실패했어요 (${err.message})`);
      setSubmitting(false);
    }
  }

  return (
    <section className="signup">
      <h2>회원가입</h2>
      <p className="signup-desc muted">몇 가지만 입력하면 바로 시작할 수 있어요.</p>

      <form className="form" onSubmit={handleSubmit} noValidate>
        <label>
          이름
          <input
            name="name"
            value={name}
            onChange={handleChange}
            placeholder="이름을 입력해주세요."
            maxLength={MAX_LENGTH.name}
            autoComplete="name"
          />
        </label>

        <label>
          이메일
          <input
            type="email"
            name="email"
            value={email}
            onChange={handleChange}
            placeholder="example@email.com"
            maxLength={MAX_LENGTH.email}
            autoComplete="email"
          />
        </label>

        <label>
          비밀번호
          <input
            type="password"
            name="password"
            value={password}
            onChange={handleChange}
            placeholder="8자 이상 입력해주세요."
            maxLength={MAX_LENGTH.password}
            autoComplete="new-password"
          />
        </label>

        <label>
          비밀번호 확인
          <input
            type="password"
            name="passwordConfirm"
            value={passwordConfirm}
            onChange={handleChange}
            placeholder="비밀번호를 한 번 더 입력해주세요."
            maxLength={MAX_LENGTH.password}
            autoComplete="new-password"
          />
          {passwordConfirm && (
            <span
              className={`signup-hint ${password === passwordConfirm ? 'signup-hint-ok' : 'signup-hint-error'}`}
            >
              {password === passwordConfirm
                ? '비밀번호가 일치해요.'
                : '비밀번호가 일치하지 않아요.'}
            </span>
          )}
        </label>

        {error && <p className="error">{error}</p>}

        <div className="btn-group">
          <Link to="/" className="btn">
            취소
          </Link>
          <button className="btn btn-primary" type="submit" disabled={submitting}>
            {submitting ? '가입 중…' : '가입하기'}
          </button>
        </div>
      </form>
    </section>
  );
}
