import React, { createContext, useContext, useEffect, useState } from 'react';
import { api } from '../api/api';


const C = createContext();

export const useAuth = () => useContext(C);

export function AuthProvider({
  children
}) {
  
  const [user, set] = useState(null);
  useEffect(() => {
    api('usuarios/sesion').then(set).catch(() => {});
  }, []);
  return <C.Provider value={{
    user,
    login: async x => set(await api('usuarios/login', 'POST', x)),
    logout: async () => {
      await api('usuarios/logout', 'POST');
      set(null);
    }
  }}>{children}</C.Provider>;
}
