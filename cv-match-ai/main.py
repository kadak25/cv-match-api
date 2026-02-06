from fastapi import FastAPI
from pydantic import BaseModel
from sentence_transformers import SentenceTransformer
import numpy as np
import re
from typing import List

app = FastAPI()


model = SentenceTransformer("sentence-transformers/all-MiniLM-L6-v2")

# --------------------
# DTOs
# --------------------
class EmbedRequest(BaseModel):
    text: str

class SuggestRequest(BaseModel):
    cvText: str
    jobText: str
    missingSkills: List[str] = []

class SuggestResponse(BaseModel):
    suggestions: List[str]

# --------------------
# Helpers
# --------------------
_WORD = re.compile(r"[a-z0-9+#/.-]+")

def normalize(s: str) -> str:
    if not s:
        return ""
    s = s.lower()
    s = re.sub(r"[^a-z0-9+/#\s\-.]", " ", s)
    s = re.sub(r"\s+", " ", s).strip()
    return s

def top_keywords(text: str, k: int = 12) -> List[str]:
    # basit keyword çıkarma (AI değil, yardımcı)
    t = normalize(text)
    words = _WORD.findall(t)
    stop = set(["and","or","the","a","an","to","of","in","for","with","on","at","as","is","are","be","this","that"])
    words = [w for w in words if len(w) >= 3 and w not in stop]
    freq = {}
    for w in words:
        freq[w] = freq.get(w, 0) + 1
    return [w for w,_ in sorted(freq.items(), key=lambda x: x[1], reverse=True)[:k]]

def cosine(a: np.ndarray, b: np.ndarray) -> float:
    denom = (np.linalg.norm(a) * np.linalg.norm(b))
    if denom == 0:
        return 0.0
    return float(np.dot(a, b) / denom)

# --------------------
# Routes
# --------------------
@app.get("/health")
def health():
    return {"ok": True}

@app.post("/embed")
def embed(req: EmbedRequest):
    vec = model.encode(req.text).tolist()
    return {"embedding": vec}

@app.post("/suggest", response_model=SuggestResponse)
def suggest(req: SuggestRequest):
    cv = req.cvText or ""
    job = req.jobText or ""
    missing = req.missingSkills or []

    suggestions: List[str] = []

    # 1) Missing skills’e göre aksiyon öner
    if missing:
        # kısa, CV’ye yazılabilir öneriler
        for s in missing[:8]:
            s_norm = normalize(s)
            if "spring" in s_norm and "boot" in s_norm:
                suggestions.append("Add a Spring Boot REST API project bullet (auth, CRUD, deployment).")
            elif s_norm == "spring":
                suggestions.append("Mention Spring (Core/DI) usage in at least one project and add concrete outcomes.")
            elif "jwt" in s_norm:
                suggestions.append("Add a bullet showing JWT-based auth (Spring Security, roles, refresh token if any).")
            elif "postgres" in s_norm:
                suggestions.append("Add PostgreSQL examples: schema design, indexing, migrations (Flyway), and queries.")
            elif "react" in s_norm:
                suggestions.append("Add a React dashboard feature: routing, state management, API integration, error handling.")
            elif "docker" in s_norm:
                suggestions.append("Add Dockerization: Dockerfile + docker-compose for app + DB.")
            elif "ci/cd" in s_norm or "cicd" in s_norm:
                suggestions.append("Add CI/CD: GitHub Actions pipeline (test, build, deploy).")
            elif "kafka" in s_norm:
                suggestions.append("Add Kafka example: producer/consumer, retry/dead-letter strategy, monitoring.")
            elif "testing" in s_norm or "test" in s_norm:
                suggestions.append("Add tests: JUnit + MockMvc + integration tests; mention coverage or scenarios.")
            else:
                suggestions.append(f"Add a project bullet demonstrating '{s}' with a measurable impact/result.")

    # 2) Job description’dan keyword çıkar, “job odaklı” öneri ekle
    kws = top_keywords(job, k=10)
    if kws:
        suggestions.append(
            "Tailor your summary to the job keywords: " + ", ".join(kws[:8]) + "."
        )

    # 3) CV vs Job semantic similarity
    try:
        cv_vec = model.encode(cv)
        job_vec = model.encode(job)
        sim = cosine(np.array(cv_vec), np.array(job_vec))
        if sim < 0.35:
            suggestions.append("Your CV and job description look semantically distant—rewrite the summary to match the role.")
    except Exception:
        pass

    # boş kalmasın
    if not suggestions:
        suggestions = [
            "Your CV matches well. Add 2-3 quantified achievements (impact, scale, performance).",
            "Make tech stack explicit in each project (Spring Boot, Security, PostgreSQL, React, Docker, etc.)."
        ]

    # duplicate temizle
    seen = set()
    uniq = []
    for s in suggestions:
        if s not in seen:
            seen.add(s)
            uniq.append(s)

    return SuggestResponse(suggestions=uniq)
