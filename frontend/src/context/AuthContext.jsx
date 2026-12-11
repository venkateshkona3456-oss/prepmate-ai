import React, { createContext, useContext, useEffect, useState } from 'react';
import { api } from '../api/client';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const saved = localStorage.getItem('prepmate_user');
    return saved ? JSON.parse(saved) : null;
  });
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    const handleUnauthorized = () => {
      localStorage.removeItem('prepmate_token');
      localStorage.removeItem('prepmate_user');
      setUser(null);
    };
    window.addEventListener('prepmate:unauthorized', handleUnauthorized);

    const token = localStorage.getItem('prepmate_token');
    if (!token || token === 'DEMO_TOKEN' || token === 'DEMO_ADMIN_TOKEN') {
      if (token || localStorage.getItem('prepmate_user')) {
        handleUnauthorized();
      }
      return () => window.removeEventListener('prepmate:unauthorized', handleUnauthorized);
    }
    if (token) {
      if (!user) setLoading(true);
      api
        .me()
        .then((u) => {
          setUser(u);
          localStorage.setItem('prepmate_user', JSON.stringify(u));
        })
        .catch(() => {
          handleUnauthorized();
        })
        .finally(() => setLoading(false));
    }

    return () => window.removeEventListener('prepmate:unauthorized', handleUnauthorized);
  }, []);

  const login = async (email, password) => {
    const res = await api.login({ email, password });
    localStorage.setItem('prepmate_token', res.token);
    localStorage.setItem('prepmate_user', JSON.stringify(res.user));
    setUser(res.user);
    return res.user;
  };

  const register = async (payload) => {
    const res = await api.register(payload);
    localStorage.setItem('prepmate_token', res.token);
    localStorage.setItem('prepmate_user', JSON.stringify(res.user));
    setUser(res.user);
    return res.user;
  };

  const logout = () => {
    localStorage.removeItem('prepmate_token');
    localStorage.removeItem('prepmate_user');
    setUser(null);
  };

  const isAdmin = user?.role?.toUpperCase() === 'ADMIN';

  return (
    <AuthContext.Provider value={{ user, isAdmin, loading, login, register, logout, setUser }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}
