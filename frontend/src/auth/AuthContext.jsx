import { createContext, useContext, useEffect, useState, useCallback } from 'react';
import { authApi } from '../api/authApi';
import { tokenStore } from '../api/axios';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  // Hydrate the session on first load if a token is present.
  useEffect(() => {
    let active = true;
    (async () => {
      if (tokenStore.getAccess()) {
        try {
          const me = await authApi.me();
          if (active) setUser(me);
        } catch {
          tokenStore.clear();
        }
      }
      if (active) setLoading(false);
    })();
    return () => {
      active = false;
    };
  }, []);

  const login = useCallback(async (credentials) => {
    const auth = await authApi.login(credentials);
    tokenStore.setTokens(auth.accessToken, auth.refreshToken);
    setUser(auth.user);
    return auth;
  }, []);

  const register = useCallback(async (body) => {
    const auth = await authApi.register(body);
    tokenStore.setTokens(auth.accessToken, auth.refreshToken);
    setUser(auth.user);
    return auth;
  }, []);

  const logout = useCallback(() => {
    tokenStore.clear();
    setUser(null);
  }, []);

  const hasRole = useCallback(
    (...roles) => !!user?.roles?.some((r) => roles.includes(r)),
    [user]
  );

  const value = {
    user,
    loading,
    isAuthenticated: !!user,
    login,
    register,
    logout,
    hasRole,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within an AuthProvider');
  return ctx;
}
