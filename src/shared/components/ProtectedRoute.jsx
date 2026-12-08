import { Outlet } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext.js';
import Forbidden from '../pages/Forbidden.jsx';

// 로그인X 오류
export default function ProtectedRoute() {
  const { user, loading } = useAuth();

  if (loading) {
    return <div>로그인 상태를 확인하고 있어요...</div>;
  }

  if (!user) {
    return <Forbidden reason="unauthenticated" />;
  }

  return <Outlet />;
}

// 로그인O 오류
export function GuestRoute() {
  const { user, loading } = useAuth();

  if (loading) {
    return <div>로그인 상태를 확인하고 있어요...</div>;
  }

  if (user) {
    return <Forbidden reason="alreadyAuthenticated" />;
  }

  return <Outlet />;
}

// 관리자 여부
export function AdminRoute() {
  const { user, loading } = useAuth();

  if (loading) {
    return <div>로그인 상태를 확인하고 있어요...</div>;
  }

  if (!user) {
    return <Forbidden reason="unauthenticated" />;
  }

  if (user.role !== 'ADMIN') {
    return <Forbidden reason="forbidden" />;
  }

  return <Outlet />;
}
