import { useState } from 'react';

export default function useBookForm(initialForm) {
  const [form, setForm] = useState(initialForm);
  const [error, setError] = useState(null);
  const [submitting, setSubmitting] = useState(false);

  function validate() {
    const next = {
      ...form,
      title: form.title.trim(),
      author: form.author.trim(),
      content: form.content.trim(),
    };
    if (!next.title || !next.author || !next.content) {
      setError('제목, 저자, 내용을 모두 입력하세요.');
      return null;
    }
    return next;
  }

  return {
    form,
    setForm,
    error,
    setError,
    submitting,
    setSubmitting,
    validate,
  };
}
