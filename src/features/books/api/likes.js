// const API_BASE_URL = import.meta.env.VITE_API_BASE;
// TODO: 로컬주소 사용
const API_BASE_URL = 'http://localhost:8080';

export async function addLike(bookId) {
  const response = await fetch(`${API_BASE_URL}/books/${bookId}/likes`, {
    method: 'POST',
    credentials: 'include',
  });

  if (!response.ok) {
    throw new Error('좋아요 등록에 실패했습니다.');
  }

  return response;
}

export async function removeLike(bookId) {
  const response = await fetch(`${API_BASE_URL}/books/${bookId}/likes`, {
    method: 'DELETE',
    credentials: 'include',
  });

  if (!response.ok) {
    throw new Error('좋아요 취소에 실패했습니다.');
  }

  return response;
}
