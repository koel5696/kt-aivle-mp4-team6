import { useCallback, useMemo, useState } from 'react';
import { AuthContext } from '../contexts/AuthContext.js';

// TODO: 로그인 API 연결 시 새로고침 후에도 유지되도록 초기값(토큰/세션 확인)을 채우기
export default function AuthProvider({ children }) {
  const [user, setUser] = useState(null);

  const login = useCallback((nextUser) => setUser(nextUser), []);
  const logout = useCallback(() => setUser(null), []);

  const value = useMemo(
    () => ({ user, isLoggedIn: user !== null, login, logout }),
    [user, login, logout],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
