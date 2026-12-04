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
  const [appliedQuery, setAppliedQuery] = useState('')
  const [appliedCoverFilter, setAppliedCoverFilter] = useState('all')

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
          appliedCoverFilter === 'all' ||
          (appliedCoverFilter === 'with-cover' && hasCover) ||
          (appliedCoverFilter === 'without-cover' && !hasCover)

        return matchesSearch && matchesCover
      })
      .sort((a, b) => getTimestamp(b) - getTimestamp(a))
  }, [books, appliedQuery, appliedCoverFilter])

  function handleSearch(event) {
    event.preventDefault()
    const value = event.currentTarget.elements.namedItem('book-query').value

    setQuery(value)
    setAppliedQuery(value.trim())
    setAppliedCoverFilter(selectedCoverFilter)
    setSearchParams({}, { replace: true })
  }

  return {
    query,
    setQuery,
    selectedCoverFilter,
    setSelectedCoverFilter,
    isFiltered: Boolean(appliedQuery) || appliedCoverFilter !== 'all',
    filteredBooks,
    handleSearch,
  }
}
