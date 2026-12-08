import { Link } from 'react-router-dom';
import BookShelf from '../components/BookShelf.jsx';
import '../styles/BookList.css';
import useBookOpenEffect from '../hooks/useBookOpenEffect.js';
import useBooks from '../hooks/useBooks.js';
import useBookSearch from '../hooks/useBookSearch.js';
import BookChatbot from '../components/BookChatbot.jsx';

export default function BookList() {
  const [effectOn, setEffectOn] = useBookOpenEffect();
  const { books, loading, error } = useBooks();
  const {
    query,
    setQuery,
    selectedCoverFilter,
    setSelectedCoverFilter,
    sortOrder,
    setSortOrder,
    isFiltered,
    filteredBooks,
    handleSearch,
  } = useBookSearch(books);

  return (
    <section className="book-list-section">
      <div className="page-title">
        <div className="page-title-text">
          <span className="page-title-eyebrow">WRITER'S WALK</span>
          <h2>도서 목록</h2>
          {!loading && !error && books.length > 0 && (
            <p className="page-title-count">
              {isFiltered
                ? `검색 결과 ${filteredBooks.length}권 · 전체 ${books.length}권`
                : `지금 ${books.length}권이 진열되어 있어요`}
            </p>
          )}
        </div>
        <button
          type="button"
          className="effect-toggle"
          role="switch"
          aria-checked={effectOn}
          onClick={() => setEffectOn(!effectOn)}
          title={effectOn ? '책 펼침 효과 끄기' : '책 펼침 효과 켜기'}
        >
          <span className="effect-toggle-label">펼침 효과</span>
          <span className="effect-toggle-track" aria-hidden="true">
            <span className="effect-toggle-thumb" />
          </span>
        </button>
      </div>

      {!loading && !error && books.length > 0 && (
        <form className="book-list-filters" onSubmit={handleSearch}>
          <label className="book-list-search">
            <span>도서 검색</span>
            <input
              name="book-query"
              type="search"
              value={query}
              onChange={(event) => setQuery(event.target.value)}
              placeholder="제목 또는 작가 검색"
            />
          </label>

          <label className="book-list-sort-filter">
            <span>정렬</span>
            <select value={sortOrder} onChange={(event) => setSortOrder(event.target.value)}>
              <option value="date">최신 날짜순</option>
              <option value="title">제목순</option>
              <option value="author">작가 이름순</option>
            </select>
          </label>

          <label className="book-list-cover-filter">
            <span>표지</span>
            <select
              value={selectedCoverFilter}
              onChange={(event) => setSelectedCoverFilter(event.target.value)}
            >
              <option value="all">전체</option>
              <option value="with-cover">표지 있음</option>
              <option value="without-cover">표지 없음</option>
            </select>
          </label>

          <button className="btn btn-primary book-list-search-button" type="submit">
            <svg
              width="18"
              height="18"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              strokeWidth="2"
              strokeLinecap="round"
              aria-hidden="true"
            >
              <circle cx="11" cy="11" r="7" />
              <path d="m20 20-4-4" />
            </svg>
            <span>검색</span>
          </button>
        </form>
      )}

      {loading && <p>불러오는 중…</p>}
      {!loading && error && <p className="error">{error}</p>}

      {!loading && !error && books.length === 0 && (
        <div className="empty">
          <p>아직 등록된 도서가 없어요</p>
          <Link to="/books/new" className="btn">
            새 도서 등록
          </Link>
        </div>
      )}

      {!loading && !error && books.length > 0 && (
        <BookShelf books={filteredBooks} emptyMessage="검색 조건에 맞는 도서가 없어요" />
      )}

      <BookChatbot books={books} />
    </section>
  );
}
