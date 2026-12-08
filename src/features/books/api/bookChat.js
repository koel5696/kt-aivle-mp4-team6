export async function requestBookChat({ books, apiKey, messages }) {
  const response = await fetch('/api/book-chat', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({ books, apiKey, messages }),
  });

  const data = await response.json();

  if (!response.ok) {
    throw new Error(data.error || 'OpenAI API 요청에 실패했어요.');
  }

  return data;
}
