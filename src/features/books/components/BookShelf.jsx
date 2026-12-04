import { useEffect } from 'react'
import { useSearchParams } from 'react-router-dom'
import BookCard from './BookCard.jsx'
import Pagination from '../../../shared/components/Pagination.jsx'
import useColumns from '../hooks/useColumns.js'

function chunk(items, size) {
  const result = []
  for (let index = 0; index < items.length; index += size) {
    result.push(items.slice(index, index + size))
  }
  return result
}

// 공통 도서 진열대: book 배열을 받아 선반 + 페이지네이션
// 페이지 번호는 ?page= 쿼리로 관리
export default function BookShelf({
  books,
  emptyMessage = '표시할 도서가 없어요',
}) {
  const [searchParams, setSearchParams] = useSearchParams()
  const page = Math.max(1, Number.parseInt(searchParams.get('page'), 10) || 1)

  const columns = useColumns()
  const pageSize = columns === 4 ? 8 : 6

  const totalPages = Math.ceil(books.length / pageSize)
  const currentPage = Math.min(page, Math.max(1, totalPages))
  const visibleBooks = books.slice(
    (currentPage - 1) * pageSize,
    currentPage * pageSize
  )

  useEffect(() => {
    if (page !== currentPage) {
      setSearchParams(
        currentPage === 1 ? {} : { page: String(currentPage) },
        { replace: true }
      )
    }
  }, [page, currentPage, setSearchParams])

  function handlePageChange(next) {
    setSearchParams(next === 1 ? {} : { page: String(next) })
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  const shelves = chunk(visibleBooks, columns)

  return (
    <>
      <div className="book-grid">
        {(shelves.length > 0 ? shelves : [[]]).map((shelfBooks, shelfIndex) => (
          <div
            className={`book-shelf${books.length === 0 ? ' book-shelf--empty' : ''}`}
            key={shelfIndex}
          >
            {shelfBooks.map((book) => (
              <BookCard key={book.id} book={book} />
            ))}
            {books.length === 0 && shelfIndex === 0 && (
              <p className="book-list-empty-result" role="status">
                {emptyMessage}
              </p>
            )}
          </div>
        ))}
      </div>

      {totalPages > 1 && (
        <Pagination
          page={currentPage}
          totalPages={totalPages}
          onChange={handlePageChange}
        />
      )}
    </>
  )
}
