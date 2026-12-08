import { useState } from 'react';
import { loginApi } from '../../api/authApi';

const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

export default function useLogin() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  async function handleLogin() {
    if (!email.trim() || !password) {
      setError('이메일과 비밀번호를 입력하세요.');
      return false;
    }

    if (!EMAIL_PATTERN.test(email.trim())) {
      setError('올바른 이메일 형식이 아니에요.');
      return false;
    }

    setSubmitting(true);
    setError(null);

    try {
      const result = await loginApi({
        email: email.trim(),
        password,
      });

      return result;
    } catch (err) {
      setError(err.message);
      return false;
    } finally {
      setSubmitting(false);
    }
  }

  return {
    email,
    setEmail,
    password,
    setPassword,
    error,
    submitting,
    handleLogin,
  };
}
