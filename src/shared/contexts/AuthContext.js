import { createContext, useContext } from 'react';

export const AuthContext = createContext(null);

// 사용 예:
//   const { user, isLoggedIn, login, logout } = useAuth()
//   user: { id, name, email } | null
export function useAuth() {
  const auth = useContext(AuthContext);
  if (!auth) throw new Error('useAuth는 AuthProvider 안에서만 사용할 수 있습니다');
  return auth;
}
