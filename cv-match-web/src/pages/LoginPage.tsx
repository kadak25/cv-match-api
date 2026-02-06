import { useState } from "react";
import api from "../api";
import { Link, useNavigate } from "react-router-dom";

type LoginResponse = { token: string };

export default function LoginPage() {
  const nav = useNavigate();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const onLogin = async (e: React.FormEvent) => {
    e.preventDefault();
    setError("");
    setLoading(true);
    try {
      const res = await api.post<LoginResponse>("/auth/login", { email, password });
      localStorage.setItem("token", res.data.token);
      nav("/");
    } catch (err: any) {
      setError(err?.response?.data?.message || err?.message || "Login hatası");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container authWrap">
      <div className="card">
        <h2>Login</h2>
        <div className="muted">Token al → Dashboard’a gir</div>
        <div className="hr" />

        {error && <div className="error">{error}</div>}

        <form onSubmit={onLogin} style={{ marginTop: 12 }}>
          <div style={{ display: "flex", flexDirection: "column", gap: 10 }}>
            <input
              className="input"
              placeholder="Email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              autoComplete="email"
            />
            <input
              className="input"
              placeholder="Password"
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              autoComplete="current-password"
            />
            <button className="btn btnPrimary" disabled={loading || !email || !password}>
              {loading ? "Giriş..." : "Login"}
            </button>
          </div>
        </form>

        <div className="hr" />
        <div className="muted">
          Hesabın yok mu? <Link to="/register">Register</Link>
        </div>
      </div>
    </div>
  );
}
