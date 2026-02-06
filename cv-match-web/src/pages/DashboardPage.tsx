import { useEffect, useState } from "react";
import api from "../api";

type CvSummary = {
  cvId: string;
  filename: string;
  createdAt: string;
};

type AnalysisSummary = {
  analysisId: string;
  cvId: string;
  matchScorePercent: number;
  createdAt: string;
  jobPreview: string;
  missingSkills: string[];
};

type AnalyzeResponse = {
  analysisId: string;
  cvId: string;
  matchScore: number; // percent
  missingSkills: string[];
  suggestions: string[];
  createdAt: string;
};

export default function DashboardPage() {
  const [cvs, setCvs] = useState<CvSummary[]>([]);
  const [selectedCvId, setSelectedCvId] = useState<string>("");
  const [jobDescription, setJobDescription] = useState<string>("");
  const [latest, setLatest] = useState<AnalysisSummary[]>([]);
  const [error, setError] = useState<string>("");
  const [loading, setLoading] = useState<boolean>(false);
  const [lastResult, setLastResult] = useState<AnalyzeResponse | null>(null);

  const loadAll = async () => {
    setError("");
    try {
      const cvRes = await api.get<CvSummary[]>("/cv/latest");
      setCvs(cvRes.data);
      if (cvRes.data?.length && !selectedCvId) setSelectedCvId(cvRes.data[0].cvId);

      const latestRes = await api.get<AnalysisSummary[]>("/analysis/latest");
      setLatest(latestRes.data);
    } catch (e: any) {
      setError(e?.response?.data?.message || e?.message || "Bir hata oluştu");
    }
  };

  useEffect(() => {
    loadAll();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const onUpload = async (file: File | null) => {
    if (!file) return;
    setError("");
    setLoading(true);
    try {
      const form = new FormData();
      form.append("file", file);

      await api.post("/cv/upload", form, {
        headers: { "Content-Type": "multipart/form-data" },
      });

      // yeni CV gelince listeden ilkini seç
      await loadAll();
      setLastResult(null);
    } catch (e: any) {
      setError(e?.response?.data?.message || e?.message || "Upload hatası");
    } finally {
      setLoading(false);
    }
  };

  const runMatching = async () => {
    setError("");
    setLastResult(null);
    setLoading(true);

    try {
      if (!selectedCvId) throw new Error("CV seç");
      if (!jobDescription.trim()) throw new Error("İş açıklaması gir");

      const res = await api.post<AnalyzeResponse>("/analysis/run", {
        cvId: selectedCvId,
        jobDescription: jobDescription.trim(),
      });

      setLastResult(res.data);

      const latestRes = await api.get<AnalysisSummary[]>("/analysis/latest");
      setLatest(latestRes.data);
    } catch (e: any) {
      setError(e?.response?.data?.message || e?.message || "Analiz hatası");
    } finally {
      setLoading(false);
    }
  };

  const onLogout = () => {
    localStorage.removeItem("token");
    window.location.href = "/login";
  };

  const canRun = !!selectedCvId && !!jobDescription.trim() && !loading;

  return (
    <div className="container">
      <div className="topbar">
        <div className="brand">
          <h1>AI CV & Job Matching</h1>
          <span>CV Upload • Matching • Suggestions</span>
        </div>
        <div className="btnRow">
          <button className="btn" onClick={loadAll} disabled={loading}>Refresh</button>
          <button className="btn btnDanger" onClick={onLogout}>Logout</button>
        </div>
      </div>

      {error && <div className="error">{error}</div>}

      <div className="grid">
        {/* LEFT */}
        <div className="sidebarCol">
          <div className="card">
            <h2>1) CV Upload</h2>
            <div className="muted">PDF/DOC/DOCX yükle</div>
            <div className="hr" />
            <input
              className="input"
              type="file"
              accept=".pdf,.doc,.docx"
              onChange={(e) => onUpload(e.target.files?.[0] || null)}
              disabled={loading}
            />
            <div className="muted" style={{ marginTop: 8 }}>
              Yükledikten sonra CV listede görünür.
            </div>
          </div>

          <div className="card" style={{ marginTop: 16 }}>
            <h2>Your CVs</h2>
            <div className="hr" />
            <select
              className="select"
              value={selectedCvId}
              onChange={(e) => setSelectedCvId(e.target.value)}
              disabled={loading}
            >
              <option value="">-- CV seç --</option>
              {cvs.map((c) => (
                <option key={c.cvId} value={c.cvId}>
                  {c.filename}
                </option>
              ))}
            </select>

            <div className="muted" style={{ marginTop: 10 }}>
              Toplam: <span className="badge">{cvs.length}</span>
            </div>
          </div>
        </div>

        {/* RIGHT */}
        <div className="mainCol">
          <div className="card">
            <h2>2) Analyze</h2>
            <div className="muted">Job description gir → Run Matching</div>
            <div className="hr" />
            <textarea
              className="textarea"
              placeholder="İş açıklaması girin (Job description)..."
              value={jobDescription}
              onChange={(e) => setJobDescription(e.target.value)}
              disabled={loading}
            />
            <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginTop: 10 }}>
              <span className="muted">
                {selectedCvId ? "CV seçildi" : "CV seç"} • {jobDescription.trim().length} karakter
              </span>
              <button className="btn btnPrimary" onClick={runMatching} disabled={!canRun}>
                {loading ? "Çalışıyor..." : "Run Matching"}
              </button>
            </div>
          </div>

          {lastResult && (
            <div className="card" style={{ marginTop: 16 }}>
              <h2>Result</h2>
              <div className="hr" />
              <div className="kv">
                <span><b>Score:</b> {lastResult.matchScore}%</span>
                <span><b>Created:</b> {new Date(lastResult.createdAt).toLocaleString()}</span>
              </div>
              <div style={{ marginTop: 10 }}>
                <div className="muted">Missing</div>
                <div className="kv" style={{ marginTop: 6 }}>
                  {lastResult.missingSkills?.length
                    ? lastResult.missingSkills.map((s) => <span key={s} className="badge">{s}</span>)
                    : <span className="badge">-</span>}
                </div>
              </div>

              <div style={{ marginTop: 14 }}>
                <div className="muted">Suggestions</div>
                <div className="hr" />
                {lastResult.suggestions?.length ? (
                  <ul style={{ margin: 0, paddingLeft: 18 }}>
                    {lastResult.suggestions.map((s, i) => (
                      <li key={i} style={{ marginBottom: 6 }}>{s}</li>
                    ))}
                  </ul>
                ) : (
                  <div className="muted">-</div>
                )}
              </div>
            </div>
          )}

          <div className="card" style={{ marginTop: 16 }}>
            <h2>Latest Analyses</h2>
            <div className="muted">Son 10 kayıt</div>
            <div className="hr" />

            {!latest.length ? (
              <div className="muted">Henüz analiz yok.</div>
            ) : (
              <div className="list">
                {latest.map((a) => (
                  <div key={a.analysisId} className="item">
                    <div className="kv">
                      <span><b>Score:</b> {a.matchScorePercent}%</span>
                      <span><b>Time:</b> {new Date(a.createdAt).toLocaleString()}</span>
                    </div>
                    <div style={{ marginTop: 8 }} className="muted">
                      {a.jobPreview || ""}
                    </div>
                    <div style={{ marginTop: 10 }}>
                      <div className="muted">Missing</div>
                      <div className="kv" style={{ marginTop: 6 }}>
                        {a.missingSkills?.length
                          ? a.missingSkills.map((s) => <span key={s} className="badge">{s}</span>)
                          : <span className="badge">-</span>}
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
