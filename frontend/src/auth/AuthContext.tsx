import { createContext, useContext } from 'react';

interface AuthContextValue {
  canWrite: boolean;
}

const AuthContext = createContext<AuthContextValue>({ canWrite: false });

export function AuthProvider({ canWrite, children }: { canWrite: boolean; children: React.ReactNode }) {
  return <AuthContext.Provider value={{ canWrite }}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  return useContext(AuthContext);
}
