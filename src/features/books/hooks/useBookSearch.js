import { useMemo, useState } from 'react'
import { useSearchParams } from 'react-router-dom'

function getTimestamp(book) {
  const value = book.updatedAt || book.createdAt
  const time = value ? new Date(value).getTime() : NaN
  return Number.isNaN(time) ? 0 : time
}

// 도서 검색·표지 필터 (검색 버튼을 눌러야 적용) + 최신순 정렬
export default function useBookSearch(books) {
  const [, setSearchParams] = useSearchParams()

  const [query, setQuery] = useState('')
  const [selectedCoverFilter, setSelectedCoverFilter] = useState('all')

  const [sortOrder, setSortOrder] = useState('date')

  const [appliedQuery, setAppliedQuery] = useState('')

  function handleSearch(event) {
    event.preventDefault()
    const value = event.currentTarget.elements.namedItem('book-query').value

    setQuery(value)
    setAppliedQuery(value.trim())
    setSearchParams({}, { replace: true })
  }

  const filteredBooks = useMemo(() => {
    const keyword = appliedQuery.trim().toLocaleLowerCase()

    return books
      .filter((book) => {
        const title = String(book.title ?? '').toLocaleLowerCase()
        const author = String(book.author ?? '').toLocaleLowerCase()

        const matchesSearch =
          !keyword || title.includes(keyword) || author.includes(keyword)
        
        const hasCover = Boolean(book.coverImageUrl)
        const matchesCover =
          selectedCoverFilter === 'all' ||
          (selectedCoverFilter === 'with-cover' && hasCover) ||
          (selectedCoverFilter === 'without-cover' && !hasCover)

        return matchesSearch && matchesCover
      })
      .sort((a, b) => {
        switch (sortOrder) {
          case 'title':
            return String(a.title ?? '').localeCompare(
              String(b.title ?? ''),
              'ko',
            )

          case 'author':
            return String(a.author ?? '').localeCompare(
              String(b.author ?? ''),
              'ko',
            )

          case 'date':
          default:
            return getTimestamp(b) - getTimestamp(a)
        }
      })
  }, [books, appliedQuery, selectedCoverFilter, sortOrder])

  return {
    query,
    setQuery,
    selectedCoverFilter,
    setSelectedCoverFilter,
    sortOrder,
    setSortOrder,
    isFiltered: Boolean(appliedQuery) || selectedCoverFilter !== 'all',
    filteredBooks,
    handleSearch,
  }
}
