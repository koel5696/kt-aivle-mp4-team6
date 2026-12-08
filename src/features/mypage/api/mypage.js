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

export async function fetchMyBooks() {
  // TODO: 등록 도서 목록 API 연결
  return [];
}

export async function fetchLikedBooks() {
  // TODO: 좋아요 도서 목록 API 연결
  return [];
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
