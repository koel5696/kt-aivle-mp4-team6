// const API_BASE_URL = import.meta.env.VITE_API_BASE;
// TODO: 로컬주소 사용
const API_BASE_URL = 'http://localhost:8080';

export async function login(data) {
  const response = await fetch(`${API_BASE_URL}/auth/signin`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    credentials: 'include',
    body: JSON.stringify(data),
  });

  const result = await response.json();
  if (!response.ok) {
    throw new Error(result.message || '로그인에 실패했어요.');
  }

  return result;
}

export async function signup(data) {
  const response = await fetch(`${API_BASE_URL}/auth/signup`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    credentials: 'include',
    body: JSON.stringify(data),
  });

  const result = await response.json();
  if (!response.ok) {
    throw new Error(result.message || '회원가입에 실패했어요.');
  }

  return result;
}
