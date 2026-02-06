export type AuthResponse = {
  token: string;
  email: string;
};

export type CvItem = {
  cvId: string;
  filename: string;
  createdAt: string;
};

export type CvTextResponse = {
  cvId: string;
  filename: string;
  extractedTextPreview: string;
};

export type AnalysisRunRequest = {
  cvId: string;
  jobDescription: string;
};

export type AnalysisRunResponse = {
  analysisId: string;
  cvId: string;
  matchScore: number;
  missingSkills: string[];
  suggestions: string[];
  createdAt: string;
};

export type AnalysisLatestItem = {
  analysisId: string;
  cvId: string;
  matchScorePercent: number;
  createdAt: string;
  jobPreview: string;
  missingSkills: string[];
};

export type DashboardResponse = {
  latestCvs: CvItem[];
  latestAnalyses: AnalysisLatestItem[];
};
