import { useState } from 'react';
import { signup } from '../../api/authApi';

const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

export default function useSignup() {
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

    setForm((prev) => ({
      ...prev,
      [name]: value,
    }));
  }

  function validate() {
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

  async function handleSignup() {
    const message = validate();

    if (message) {
      setError(message);
      return false;
    }

    setSubmitting(true);
    setError(null);

    try {
      const result = await signup({
        name: name.trim(),
        email: email.trim(),
        password,
        passwordConfirm,
      });
      return result ?? true;
    } catch (err) {
      setError(err.message);
      return false;
    } finally {
      setSubmitting(false);
    }
  }

  return {
    name,
    email,
    password,
    passwordConfirm,
    error,
    submitting,
    handleChange,
    handleSignup,
  };
}
