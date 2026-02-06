import { useState } from "react";
import api from "../api";
import { Link, useNavigate } from "react-router-dom";

type RegisterResponse = { token: string };

export default function RegisterPage() {
  const nav = useNavigate();
  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const onRegister = async (e: React.FormEvent) => {
    e.preventDefault();
    setError("");
    setLoading(true);
    try {
      const res = await api.post<RegisterResponse>("/auth/register", {
        name,
        email,
        password,
      });
      // register sonrası direkt token veriyorsan:
      localStorage.setItem("token", res.data.token);
      nav("/");
    } catch (err: any) {
      setError(err?.response?.data?.message || err?.message || "Register hatası");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="container authWrap">
      <div className="card">
        <h2>Register</h2>
        <div className="muted">Yeni hesap oluştur → Dashboard</div>
        <div className="hr" />

        {error && <div className="error">{error}</div>}

        <form onSubmit={onRegister} style={{ marginTop: 12 }}>
          <div style={{ display: "flex", flexDirection: "column", gap: 10 }}>
            <input
              className="input"
              placeholder="Name"
              value={name}
              onChange={(e) => setName(e.target.value)}
              autoComplete="name"
            />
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
              autoComplete="new-password"
            />
            <button className="btn btnPrimary" disabled={loading || !name || !email || !password}>
              {loading ? "Oluşturuluyor..." : "Create Account"}
            </button>
          </div>
        </form>

        <div className="hr" />
        <div className="muted">
          Zaten hesabın var mı? <Link to="/login">Login</Link>
        </div>
      </div>
    </div>
  );
}
