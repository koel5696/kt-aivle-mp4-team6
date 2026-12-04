import { useEffect, useState } from 'react'
import { useToast } from '../../../shared/contexts/ToastContext.js'
import '../styles/LoginModal.css'

const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

export default function LoginModal({ onClose }) {
  const toast = useToast()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState(null)
  const [submitting, setSubmitting] = useState(false)

  // ESC로 닫기 + 모달이 열린 동안 배경 스크롤 방지
  useEffect(() => {
    function handleKeyDown(event) {
      if (event.key === 'Escape') onClose()
    }
    document.addEventListener('keydown', handleKeyDown)
    const prevOverflow = document.body.style.overflow
    document.body.style.overflow = 'hidden'
    return () => {
      document.removeEventListener('keydown', handleKeyDown)
      document.body.style.overflow = prevOverflow
    }
  }, [onClose])

  async function handleSubmit(event) {
    event.preventDefault()
    if (!email.trim() || !password) {
      setError('이메일과 비밀번호를 입력하세요.')
      return
    }
    if (!EMAIL_PATTERN.test(email.trim())) {
      setError('올바른 이메일 형식이 아니에요.')
      return
    }

    setSubmitting(true)
    setError(null)
    try {
      // TODO: 로그인 API 호출 예정
      toast.success('로그인되었어요')
      onLoginSuccess?.()
      onClose()
    } catch (err) {
      setError(`로그인에 실패했어요 (${err.message})`)
      setSubmitting(false)
    }
  }

  return (
    <div className="modal-backdrop" onClick={onClose}>
      <div
        className="modal"
        role="dialog"
        aria-modal="true"
        aria-labelledby="login-title"
        onClick={(e) => e.stopPropagation()}
      >
        <button type="button" className="modal-close" onClick={onClose} aria-label="닫기">
          ×
        </button>
        <h2 id="login-title">로그인</h2>

        <form className="form" onSubmit={handleSubmit} noValidate>
          <label>
            이메일
            <input
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="example@email.com"
              autoComplete="email"
              autoFocus
            />
          </label>

          <label>
            비밀번호
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="비밀번호를 입력해주세요."
              autoComplete="current-password"
            />
          </label>

          {error && <p className="error">{error}</p>}

          <div className="btn-group">
            <button type="button" className="btn" onClick={onClose}>취소</button>
            <button className="btn btn-primary" type="submit" disabled={submitting}>
              {submitting ? '로그인 중…' : '로그인'}
            </button>
          </div>
        </form>
      </div>
    </div>
  )
}
