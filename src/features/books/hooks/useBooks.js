import { useEffect, useState } from 'react';
import { getBooks } from '../api/books.js';

// 도서 목록을 불러오는 훅
// - 언마운트되면 응답은 무시(cancelled)
export default function useBooks() {
  const [books, setBooks] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    let cancelled = false;

    async function loadBooks() {
      try {
        const data = await getBooks();
        if (cancelled) return;
        setBooks(Array.isArray(data) ? data : []);
        setError(null);
      } catch (err) {
        if (!cancelled) setError(err.message);
      } finally {
        if (!cancelled) setLoading(false);
      }
    }

    loadBooks();

    return () => {
      cancelled = true;
    };
  }, []);

  return { books, loading, error };
}
