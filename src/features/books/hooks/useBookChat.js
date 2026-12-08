import { useState } from 'react';
import { requestBookChat } from '../api/bookChat.js';

const INITIAL_MESSAGE = {
  role: 'assistant',
  text: '안녕하세요! \n작가의 산책 도서 추천 챗봇이에요.\n어떤 책을 찾고 계신가요? 📚',
  recommendations: [],
};

export default function useBookChat(books = []) {
  const [isOpen, setIsOpen] = useState(false);
  const [apiKey, setApiKey] = useState('');
  const [input, setInput] = useState('');
  const [loading, setLoading] = useState(false);
  const [messages, setMessages] = useState([INITIAL_MESSAGE]);

  const handleSubmit = async (event) => {
    event.preventDefault();

    const question = input.trim();
    if (!question || loading) return;

    const userMessage = { role: 'user', text: question };
    setInput('');

    if (!books.length) {
      setMessages((prev) => [
        ...prev,
        userMessage,
        {
          role: 'assistant',
          text: '아직 등록된 도서가 없어요. 먼저 도서를 등록해 주세요!',
          recommendations: [],
        },
      ]);
      return;
    }

    const conversation = [...messages.filter((m) => m.role !== 'error'), userMessage].map(
      ({ role, text }) => ({ role, text }),
    );

    setMessages((prev) => [...prev, userMessage]);
    setLoading(true);

    try {
      const result = await requestBookChat({
        books,
        apiKey,
        messages: conversation,
      });

      const recommendations = books.filter((book) =>
        result.recommendations.includes(String(book.id)),
      );

      setMessages((prev) => [
        ...prev,
        {
          role: 'assistant',
          text: result.message,
          recommendations,
        },
      ]);
    } catch (error) {
      setMessages((prev) => [
        ...prev,
        {
          role: 'error',
          text: error.message,
          recommendations: [],
        },
      ]);
    } finally {
      setLoading(false);
    }
  };

  return {
    isOpen,
    setIsOpen,
    apiKey,
    setApiKey,
    input,
    setInput,
    loading,
    messages,
    toggleChat: () => setIsOpen((prev) => !prev),
    closeChat: () => setIsOpen(false),
    handleSubmit,
  };
}
