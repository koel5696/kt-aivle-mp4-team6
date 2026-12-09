import { Link } from 'react-router-dom';
import '../styles/BookChatbot.css';
import useBookChat from '../hooks/useBookChat.js';

export default function BookChatbot({ books = [] }) {
  const {
    isOpen,
    apiKey,
    setApiKey,
    input,
    loading,
    messages,
    setInput,
    toggleChat,
    closeChat,
    handleSubmit,
  } = useBookChat(books);
  const isApiKeyEmpty = !apiKey.trim();

  return (
    <div className="book-chatbot">
      <button type="button" className="chatbot-toggle" onClick={toggleChat}>
        <i className={isOpen ? 'bi-x-lg' : 'bi-robot'} />
      </button>

      {isOpen && (
        <section className="chatbot-modal">
          <header className="chatbot-header">
            <div>
              <strong>책 추천 도우미</strong>
              <span>작가의 산책 AI 도서관</span>
            </div>

            <button type="button" onClick={closeChat}>
              <i className="bi-x-lg" />
            </button>
          </header>

          <div className="chatbot-api-key">
            <label htmlFor="chatbot-api-key">OpenAI API 키</label>
            {/* type="password"면 Chrome이 비밀번호 저장·업데이트를 물어봐서, 텍스트 칸을 CSS로 가림 */}
            <input
              id="chatbot-api-key"
              type="text"
              className="api-key-input"
              name="openai-api-key"
              placeholder="sk-..."
              autoComplete="off"
              spellCheck={false}
              data-1p-ignore
              data-lpignore="true"
              value={apiKey}
              onChange={(event) => setApiKey(event.target.value)}
              disabled={loading}
            />
          </div>

          <div className="chatbot-messages">
            {messages.map((message, index) => (
              <div
                key={index}
                className={`chat-message ${message.role === 'user' ? 'user' : message.role === 'error' ? 'error' : 'bot'
                  }`}
              >
                <p>{message.text}</p>

                {message.recommendations?.length > 0 && (
                  <div className="chat-recommendations">
                    {message.recommendations.map((book) => (
                      <article key={book.id} className="chat-recommendation-card">
                        {book.coverImageUrl && (
                          <img src={book.coverImageUrl} alt={`${book.title} 표지`} />
                        )}

                        <div className="chat-recommendation-info">
                          <strong>{book.title}</strong>
                          <span>{book.author}</span>

                          <Link
                            to={`/books/${book.id}`}
                            className="chat-book-link"
                            onClick={closeChat}
                          >
                            책 보러 가기
                            <i className="bi-arrow-right" />
                          </Link>
                        </div>
                      </article>
                    ))}
                  </div>
                )}
              </div>
            ))}

            {loading && (
              <div className="chat-message bot">
                <p>책을 찾고 있어요... 📚</p>
              </div>
            )}
          </div>

          <form className="chatbot-input-area" onSubmit={handleSubmit}>
            <input
              type="text"
              value={input}
              onChange={(event) => setInput(event.target.value)}
              placeholder={
                isApiKeyEmpty
                  ? '먼저 API 키를 입력해 주세요.'
                  : '원하는 책을 이야기해 주세요.'
              }
              disabled={isApiKeyEmpty || loading}
            />

            <button type="submit" disabled={isApiKeyEmpty || !input.trim() || loading}>
              <i className="bi-send-fill" />
            </button>
          </form>
        </section>
      )}
    </div>
  );
}
