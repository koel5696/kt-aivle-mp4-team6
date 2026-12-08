import { useEffect, useState } from 'react';
import { addLike, removeLike } from '../api/likes.js';
import { useAuth } from '../../../shared/contexts/AuthContext.js';
import { useToast } from '../../../shared/contexts/ToastContext.js';

export default function useBookLike(book) {
  const { user, loading: authLoading } = useAuth();
  const toast = useToast();

  const [liked, setLiked] = useState(false);
  const [likeCount, setLikeCount] = useState(0);
  const [liking, setLiking] = useState(false);
  const [loginOpen, setLoginOpen] = useState(false);

  useEffect(() => {
    if (book) {
      setLiked(book.liked ?? false);
      setLikeCount(book.likeCount ?? 0);
    }
  }, [book?.id, book?.liked, book?.likeCount]);

  const handleLike = async () => {
    if (authLoading || liking || !book) return;

    if (!user) {
      setLoginOpen(true);
      return;
    }

    try {
      setLiking(true);

      if (liked) {
        await removeLike(book.id);
        setLiked(false);
        setLikeCount((prev) => Math.max(0, prev - 1));
        toast.success('좋아요를 취소했어요.');
      } else {
        await addLike(book.id);
        setLiked(true);
        setLikeCount((prev) => prev + 1);
        toast.success('좋아요를 눌렀어요.');
      }
    } catch (error) {
      toast.error(error.message || '좋아요 처리에 실패했어요.');
    } finally {
      setLiking(false);
    }
  };

  return {
    liked,
    likeCount,
    liking,
    authLoading,
    loginOpen,
    setLoginOpen,
    handleLike,
  };
}
