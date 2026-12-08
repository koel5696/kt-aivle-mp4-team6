const OPENAI_URL = 'https://api.openai.com/v1/responses';
const MODEL = 'gpt-5.4-mini';

export default async function handler(req, res) {
  if (req.method !== 'POST') {
    return res.status(405).json({ error: 'POST 요청만 허용됩니다.' });
  }

  try {
    const { books, apiKey, messages } = req.body;

    if (!apiKey?.trim()) {
      return res.status(400).json({ error: 'OpenAI API 키를 입력해 주세요.' });
    }

    const bookCatalog = books.slice(0, 50).map((book) => ({
      id: String(book.id),
      title: book.title,
      author: book.author,
      content: String(book.content || '').slice(0, 500),
    }));

    const prompt = `
너는 '작가의 산책' 도서 추천 챗봇이야.

[도서 목록]
${JSON.stringify(bookCatalog)}

[대화 내용]
${messages.map((m) => `${m.role}: ${m.text}`).join('\n')}

[규칙]
1. 등록된 도서만 추천해.
2. 최대 3권까지 추천해.
3. 친절한 한국어로 답변해.
4. 이전 대화를 참고해.
5. 추천 도서가 없으면 빈 배열을 반환해.

JSON 형식으로 답변해.
{
  "message": "답변",
  "recommendations": ["도서 ID"]
}
`;

    const response = await fetch(OPENAI_URL, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${apiKey.trim()}`,
      },
      body: JSON.stringify({
        model: MODEL,
        store: false,
        input: prompt,
        text: {
          format: {
            type: 'json_object',
          },
        },
      }),
    });

    const data = await response.json();

    if (!response.ok) {
      console.error('OpenAI API 오류:', response.status, data);

      return res.status(response.status).json({
        error: response.status === 401
          ? 'OpenAI API 키가 올바르지 않습니다.'
          : response.status === 429
            ? 'API 사용 한도를 초과했습니다. 결제 설정을 확인해 주세요.'
            : data.error?.message || 'OpenAI API 요청에 실패했습니다.',
      });
    }

    const outputText = data.output
      ?.filter((item) => item.type === 'message')
      .flatMap((item) => item.content || [])
      .find((item) => item.type === 'output_text')?.text;

    if (!outputText) {
      console.error('OpenAI 응답:', data);

      throw new Error(
        data.incomplete_details?.reason ||
        data.error?.message ||
        'OpenAI 응답에 텍스트가 없습니다.',
      );
    }

    const result = JSON.parse(outputText);
    const validIds = books.map((book) => String(book.id));

    const recommendations = (result.recommendations || [])
      .filter((id) => validIds.includes(String(id)))
      .slice(0, 3);

    return res.status(200).json({
      message: result.message,
      recommendations,
    });
  } catch (error) {
    console.error('Book chat error:', error);

    return res.status(500).json({
      error: error.message || '챗봇 응답을 처리하지 못했습니다.',
    });
  }
}