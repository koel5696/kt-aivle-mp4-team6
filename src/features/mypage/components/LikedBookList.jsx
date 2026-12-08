import { useEffect, useState } from 'react';
import BookShelf from '../../books/components/BookShelf.jsx';
import { likedBooks } from '../api/mypage.js';

export default function LikedBookList() {
  const [books, setBooks] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let ignore = false;
    likedBooks().then((data) => {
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
  return <BookShelf books={books} emptyMessage="좋아요한 도서가 없어요" />;
}
