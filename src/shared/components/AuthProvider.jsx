import { useCallback, useEffect, useMemo, useState } from 'react';
import { AuthContext } from '../contexts/AuthContext.js';
import { getUser, logout } from '../../features/mypage/api/mypage.js';

export default function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  const fetchUser = useCallback(async () => {
    try {
      const data = await getUser();
      setUser(data);
      return data;
    } catch {
      setUser(null);
      return null;
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchUser();
  }, [fetchUser]);

  const loginState = useCallback(async () => {
    return await fetchUser();
  }, [fetchUser]);

  const logoutState = useCallback(async () => {
    await logout();
    setUser(null);
    return true;
  }, []);

  const value = useMemo(
    () => ({
      user,
      isLoggedIn: user !== null,
      loading,
      loginState,
      logoutState,
      fetchUser,
    }),
    [user, loading, loginState, logoutState, fetchUser],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}
