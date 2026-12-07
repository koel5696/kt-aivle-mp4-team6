import { useNavigate } from 'react-router-dom';
import { createBook } from '../api/books.js';
import useBookForm from '../hooks/useBookForm.js';
import BookForm from '../components/BookForm.jsx';
import { useToast } from '../../../shared/contexts/ToastContext.js';
import '../styles/BookForm.css';

export default function BookCreate() {
  const navigate = useNavigate();
  const toast = useToast();
  const { form, setForm, error, setError, submitting, setSubmitting, validate } = useBookForm({
    title: '',
    author: '',
    content: '',
    coverImageUrl: '',
  });

  async function handleSubmit(event) {
    event.preventDefault();
    const next = validate();
    if (!next) return;

    setSubmitting(true);
    setError(null);

    try {
      await createBook(next);
      toast.success(`「${next.title}」을(를) 등록했어요`);
      navigate('/');
    } catch (err) {
      toast.error(`도서 등록에 실패했어요 (${err.message})`);
      setSubmitting(false);
    }
  }

  return (
    <BookForm
      heading={'도서 등록'}
      form={form}
      setForm={setForm}
      error={error}
      submitting={submitting}
      onSubmit={handleSubmit}
    />
  );
}
