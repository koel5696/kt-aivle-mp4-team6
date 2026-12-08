// const API_BASE_URL = import.meta.env.VITE_API_BASE;
// TODO: 로컬주소 사용
const API_BASE_URL = 'http://localhost:8080';

export async function getUser() {
  const response = await fetch(`${API_BASE_URL}/users/me`, {
    method: 'GET',
    credentials: 'include',
  });

  if (!response.ok) {
    throw new Error('내 정보를 불러오지 못했어요.');
  }

  return await response.json();
}

export async function myBooks() {
  const response = await fetch(`${API_BASE_URL}/users/me/books`, {
    method: 'GET',
    credentials: 'include',
  });

  if (!response.ok) {
    throw new Error('내 정보를 불러오지 못했어요.');
  }

  return await response.json();
}

export async function likedBooks() {
  const response = await fetch(`${API_BASE_URL}/users/me/liked-books`, {
    method: 'GET',
    credentials: 'include',
  });

  if (!response.ok) {
    throw new Error('내 정보를 불러오지 못했어요.');
  }

  return await response.json();
}

export async function logout() {
  const response = await fetch(`${API_BASE_URL}/auth/signout`, {
    method: 'POST',
    credentials: 'include',
  });

  if (!response.ok) {
    throw new Error('로그아웃에 실패했어요.');
  }
}
