import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { deleteBook } from '../api/books.js';
import { useToast } from '../../../shared/contexts/ToastContext.js';

// 도서 삭제(확인창 → 삭제 → 알림 → 목록 이동)
export default function useDeleteBook(book) {
  const navigate = useNavigate();
  const toast = useToast();
  const [deleting, setDeleting] = useState(false);

  async function handleDelete() {
    if (!book || !window.confirm(`「${book.title}」을(를) 삭제할까요?`)) return;
    setDeleting(true);
    try {
      await deleteBook(book.id);
      toast.success(`「${book.title}」을(를) 삭제했어요`);
      navigate('/');
    } catch (err) {
      toast.error(`도서 삭제에 실패했어요 (${err.message})`);
      setDeleting(false);
    }
  }

  return { deleting, handleDelete };
}
