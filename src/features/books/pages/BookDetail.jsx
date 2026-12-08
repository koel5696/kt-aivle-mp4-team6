import { useEffect } from 'react';
import { Link, useParams } from 'react-router-dom';
import { downloadCover } from '../../cover/api/images.js';
import useBook from '../hooks/useBook.js';
import useDeleteBook from '../hooks/useDeleteBook.js';
import { useToast } from '../../../shared/contexts/ToastContext.js';
import '../styles/BookDetail.css';
import NotFound from '../../../shared/pages/NotFound.jsx';
import LoginModal from '../../auth/components/LoginModal.jsx';
import useBookLike from '../hooks/useBookLike.js';

// 2026년 11월 23일 형태로 표시
function formatDate(iso) {
  return new Date(iso).toLocaleDateString('ko-KR', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
  });
}

export default function BookDetail() {
  const { id } = useParams();
  const toast = useToast();

  const { book, loading, error: loadError } = useBook(id);
  const { deleting, handleDelete } = useDeleteBook(book);

  const { liked, likeCount, liking, authLoading, loginOpen, setLoginOpen, handleLike } =
    useBookLike(book);

  if (loading) return <p>불러오는 중…</p>;

  if (!book) {
    if (loadError === '서버에 연결할 수 없습니다') {
      return <NotFound title="서버에 연결할 수 없어요" desc="잠시 후 다시 시도해주세요." />;
    }

    if (loadError && loadError !== '도서를 찾을 수 없습니다') {
      return <NotFound title="도서를 불러오지 못했어요" desc={loadError} />;
    }

    return <NotFound title="도서를 찾을 수 없어요" desc="삭제되었거나 존재하지 않는 도서예요." />;
  }

  const coverImageUrl = book.coverImageUrl;
  const isEdited = book.updatedAt && book.updatedAt !== book.createdAt;

  return (
    <div className="book-detail-section">
      <Link to="/" className="detail-back">
        ← 목록으로
      </Link>

      <section className="detail">
        <div className="detail-cover">
          <div className="detail-img">
            {coverImageUrl ? (
              <img src={coverImageUrl} alt={`${book.title} 표지`} />
            ) : (
              <div className="detail-img-empty">
                <span className="detail-img-empty-title">{book.title}</span>
                <span className="detail-img-empty-hint">아직 표지가 없어요</span>
              </div>
            )}
          </div>
          {coverImageUrl && (
            <button
              className="btn btn-primary cover-download-btn"
              type="button"
              onClick={async () => {
                try {
                  const downResult = await downloadCover(book.title, coverImageUrl);

                  if (downResult.success) {
                    toast.success(downResult.message);
                  } else {
                    toast.error(downResult.message);
                  }
                } catch {
                  toast.error('커버 다운로드 불가');
                }
              }}
              disabled={!coverImageUrl || deleting}
            >
              커버 이미지 다운로드
            </button>
          )}
        </div>

        <div className="detail-body">
          <header className="detail-header">
            <div className="detail-title-row">
              <h2 className="detail-title">{book.title}</h2>
              <button
                type="button"
                className={`like-btn${liked ? ' liked' : ''}`}
                onClick={handleLike}
                disabled={liking || authLoading}
                aria-pressed={liked}
                aria-label={liked ? '좋아요 취소' : '좋아요'}
              >
                <i
                  className={`${liked ? 'bi-bookmark-heart-fill' : 'bi-bookmark-heart'}`}
                  aria-hidden="true"
                />
              </button>
              <span className="like-count">{likeCount}</span>
            </div>
            <p className="detail-author">
              <span className="detail-label">지은이</span>
              {book.author}
            </p>
            <dl className="detail-meta">
              <div>
                <dt>등록일</dt>
                <dd>{formatDate(book.createdAt)}</dd>
              </div>
              {isEdited && (
                <div>
                  <dt>수정일</dt>
                  <dd>{formatDate(book.updatedAt)}</dd>
                </div>
              )}
            </dl>
          </header>

          <div className="detail-section">
            <h3 className="section-title">책 소개</h3>
            <p className="detail-content">{book.content}</p>
          </div>

          {book.editable && (
            <div className="btn-group">
              <Link to={`/books/${book.id}/edit`} className="btn btn-primary">
                수정하기
              </Link>

              <button
                className="btn btn-danger"
                type="button"
                onClick={handleDelete}
                disabled={deleting}
              >
                {deleting ? '삭제 중…' : '삭제'}
              </button>
            </div>
          )}
        </div>
      </section>

      {loginOpen && (
        <LoginModal
          onClose={() => setLoginOpen(false)}
          onLoginSuccess={() => setLoginOpen(false)}
        />
      )}
    </div>
  );
}
