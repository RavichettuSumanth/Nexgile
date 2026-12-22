import { createContext, useCallback, useContext, useMemo, useState } from 'react';
import { post, get, TOKEN_KEY } from '../services/api';
import { clearLookupCache } from '../hooks/useLookup';

const AuthContext = createContext(null);
const USER_KEY = 'fiq_user';

function stored() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY));
  } catch {
    return null;
  }
}

export function AuthProvider({ children }) {
  // auth = { token, user, modules }
  const [auth, setAuth] = useState(() => (localStorage.getItem(TOKEN_KEY) ? stored() : null));

  const save = useCallback((data) => {
    localStorage.setItem(TOKEN_KEY, data.token);
    const value = { user: data.user, modules: data.modules };
    localStorage.setItem(USER_KEY, JSON.stringify(value));
    setAuth(value);
    return value;
  }, []);

  const login = useCallback(async (username, password) => save(await post('/auth/login', { username, password })), [save]);
  const register = useCallback(async (form) => save(await post('/auth/register', form)), [save]);
  const refresh = useCallback(async () => save(await get('/auth/me')), [save]);
  const logout = useCallback(() => {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    clearLookupCache();
    setAuth(null);
  }, []);

  const value = useMemo(() => ({ auth, user: auth?.user, login, register, logout, refresh }), [auth, login, register, logout, refresh]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export const useAuth = () => useContext(AuthContext);
