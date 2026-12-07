import { useEffect, useState } from 'react';
import BookShelf from '../../books/components/BookShelf.jsx';
import { fetchLikedBooks } from '../api/mypage.js';
import useBooks from '../../books/hooks/useBooks.js';

// TODO: 임시로 전체 도서 목록 테스트
// 이후 좋아요한 도서 목록으로 변경
export default function LikedBookList() {
  // const [books, setBooks] = useState([])
  // const [loading, setLoading] = useState(true)
  const { books, loading } = useBooks();

  // useEffect(() => {
  //   let ignore = false
  //   fetchLikedBooks().then((data) => {
  //     if (ignore) return
  //     setBooks(data)
  //     setLoading(false)
  //   })
  //   return () => {
  //     ignore = true
  //   }
  // }, [])

  if (loading)
    return (
      <p className="mypage-status" role="status">
        불러오는 중...
      </p>
    );
  return <BookShelf books={books} emptyMessage="좋아요한 도서가 없어요" />;
}
