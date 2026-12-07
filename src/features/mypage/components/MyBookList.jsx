import { useEffect, useState } from 'react';
import BookShelf from '../../books/components/BookShelf.jsx';
import { fetchMyBooks } from '../api/mypage.js';

export default function MyBookList() {
  const [books, setBooks] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let ignore = false;
    fetchMyBooks().then((data) => {
      if (ignore) return;
      setBooks(data);
      setLoading(false);
    });
    return () => {
      ignore = true;
    };
  }, []);

  if (loading)
    return (
      <p className="mypage-status" role="status">
        불러오는 중...
      </p>
    );
  return <BookShelf books={books} emptyMessage="아직 등록한 도서가 없어요" />;
}
