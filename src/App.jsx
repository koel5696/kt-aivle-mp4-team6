import { Routes, Route } from 'react-router-dom'
import Header from './shared/layout/Header.jsx'
import BookList from './features/books/pages/BookList.jsx'
import BookDetail from './features/books/pages/BookDetail.jsx'
import BookCreate from './features/books/pages/BookCreate.jsx'
import BookEdit from './features/books/pages/BookEdit.jsx'
import Footer from './shared/layout/Footer.jsx'
import ToastProvider from './shared/components/ToastProvider.jsx'
import NotFound from './shared/pages/NotFound.jsx'
import Signup from './features/auth/pages/Signup.jsx'
import Mypage from './features/mypage/pages/Mypage.jsx'

// 라우터 설정 — 화면 구성은 README "화면 구성" 참고
export default function App() {
  return (
    <ToastProvider>
      <Header />
      <main className="container">
        <Routes>
          <Route path="/" element={<BookList />} />
          <Route path="/books/new" element={<BookCreate />} />
          <Route path="/books/:id" element={<BookDetail />} />
          <Route path="/books/:id/edit" element={<BookEdit />} />
          <Route path="/signup" element={<Signup />} />
          <Route path="/mypage" element={<Mypage />} />
          <Route path="*" element={<NotFound />} />
        </Routes>
      </main>
      <Footer />
    </ToastProvider>
  )
}
