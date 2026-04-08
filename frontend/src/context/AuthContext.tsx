import { createContext, useContext, useEffect, useMemo, useState } from "react";
import { authApi } from "../api/services";
import type { UserProfile } from "../types/api";

type AuthContextValue = {
  token: string | null;
  user: UserProfile | null;
  loading: boolean;
  login: (email: string, password: string) => Promise<void>;
  register: (payload: {
    fullName: string;
    email: string;
    password: string;
    phone?: string;
    memberType: "STUDENT" | "PROFESSIONAL";
  }) => Promise<void>;
  logout: () => void;
};

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [token, setToken] = useState<string | null>(
    localStorage.getItem("auth_token"),
  );
  const [user, setUser] = useState<UserProfile | null>(null);
  const [loading, setLoading] = useState(true);

  const loadMe = async () => {
    if (!localStorage.getItem("auth_token")) {
      setUser(null);
      setLoading(false);
      return;
    }

    try {
      const res = await authApi.me();
      setUser(res.data.data);
    } catch {
      localStorage.removeItem("auth_token");
      setToken(null);
      setUser(null);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    void loadMe();
  }, []);

  const login = async (email: string, password: string) => {
    const res = await authApi.login({ email, password });
    localStorage.setItem("auth_token", res.data.data.token);
    setToken(res.data.data.token);
    await loadMe();
  };

  const register = async (payload: {
    fullName: string;
    email: string;
    password: string;
    phone?: string;
    memberType: "STUDENT" | "PROFESSIONAL";
  }) => {
    const res = await authApi.register(payload);
    localStorage.setItem("auth_token", res.data.data.token);
    setToken(res.data.data.token);
    await loadMe();
  };

  const logout = () => {
    localStorage.removeItem("auth_token");
    setToken(null);
    setUser(null);
  };

  const value = useMemo(
    () => ({ token, user, loading, login, register, logout }),
    [token, user, loading],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error("useAuth must be used inside AuthProvider");
  }
  return ctx;
}
