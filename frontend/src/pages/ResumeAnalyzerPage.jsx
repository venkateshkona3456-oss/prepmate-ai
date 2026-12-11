import React, { useEffect, useState } from 'react';
import { FileSearch, Sparkles, Upload, History } from 'lucide-react';
import { api } from '../api/client';

export default function ResumeAnalyzerPage() {
  const [targetRole, setTargetRole] = useState('Software Engineer');
  const [resumeText, setResumeText] = useState('');
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState(null);
  const [history, setHistory] = useState([]);
  const [error, setError] = useState('');

  const loadHistory = () => {
    api
      .getResumeHistory()
      .then((list) => setHistory(list || []))
      .catch(() => {});
  };

  useEffect(() => {
    loadHistory();
  }, []);

  const handleFileUpload = (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    const reader = new FileReader();
    reader.onload = (ev) => {
      setResumeText(String(ev.target?.result || ''));
    };
    reader.readAsText(file);
  };

  const handleAnalyze = async (e) => {
    e.preventDefault();
    if (resumeText.trim().length < 30) {
      setError('Please enter at least 30 characters of your resume text for accurate analysis.');
      return;
    }
    setLoading(true);
    setError('');
    try {
      const res = await api.analyzeResume({ targetRole: targetRole.trim(), resumeText: resumeText.trim() });
      setResult(res);
      loadHistory();
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">AI Resume Analyzer</h1>
          <p className="page-subtitle">
            Evaluate your resume against ATS standards and get targeted improvements via Google Gemini.
          </p>
        </div>
      </div>

      <div className="grid grid-2">
        <form className="card" onSubmit={handleAnalyze}>
          <div className="form-group">
            <label className="form-label">Target Role</label>
            <input
              value={targetRole}
              onChange={(e) => setTargetRole(e.target.value)}
              placeholder="e.g., Java Backend Developer, Software Engineer"
              required
            />
          </div>

          <div className="form-group">
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <label className="form-label">Resume Content (Paste text or upload .txt/.md)</label>
              <label
                className="btn btn-secondary"
                style={{ padding: '0.3rem 0.65rem', fontSize: '0.78rem', cursor: 'pointer' }}
              >
                <Upload size={13} /> Load File
                <input type="file" accept=".txt,.md" hidden onChange={handleFileUpload} />
              </label>
            </div>
            <textarea
              rows={12}
              value={resumeText}
              onChange={(e) => setResumeText(e.target.value)}
              placeholder="Paste your resume summary, education, skills, projects, and internships here..."
              required
            />
          </div>

          {error && <p style={{ color: '#fca5a5', fontSize: '0.86rem', marginBottom: '0.75rem' }}>{error}</p>}

          <button type="submit" className="btn btn-primary" disabled={loading}>
            <FileSearch size={16} /> {loading ? 'Analyzing with Gemini AI...' : 'Analyze Resume'}
          </button>
        </form>

        <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          <div className="card">
            <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '1rem' }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontWeight: 700 }}>
                <Sparkles size={18} color="#818cf8" /> ATS & Skill Gap Report
              </div>
              {result && <span className="badge badge-success">ATS Score: {result.atsScore}/100</span>}
            </div>

            {!result ? (
              <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem' }}>
                Submit your resume on the left to receive an ATS score, key strengths, missing keywords,
                and actionable rewrite suggestions.
              </p>
            ) : (
              <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
                <div className="progress-track">
                  <div className="progress-fill" style={{ width: `${result.atsScore}%` }} />
                </div>
                <div>
                  <h4 style={{ fontSize: '0.9rem', color: '#6ee7b7', marginBottom: '0.3rem' }}>Strengths</h4>
                  <pre style={{ whiteSpace: 'pre-wrap', fontFamily: 'var(--font-sans)', fontSize: '0.88rem', color: 'var(--text-muted)' }}>
                    {result.strengths}
                  </pre>
                </div>
                <div>
                  <h4 style={{ fontSize: '0.9rem', color: '#fcd34d', marginBottom: '0.3rem' }}>Missing Skills / Keywords</h4>
                  <pre style={{ whiteSpace: 'pre-wrap', fontFamily: 'var(--font-sans)', fontSize: '0.88rem', color: 'var(--text-muted)' }}>
                    {result.missingSkills}
                  </pre>
                </div>
                <div>
                  <h4 style={{ fontSize: '0.9rem', color: '#a5b4fc', marginBottom: '0.3rem' }}>Recommendations</h4>
                  <pre style={{ whiteSpace: 'pre-wrap', fontFamily: 'var(--font-sans)', fontSize: '0.88rem', color: 'var(--text-muted)' }}>
                    {result.recommendations}
                  </pre>
                </div>
              </div>
            )}
          </div>

          {history.length > 0 && (
            <div className="card">
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontWeight: 700, marginBottom: '0.75rem' }}>
                <History size={17} color="#22d3ee" /> Previous ATS Checks
              </div>
              <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
                {history.slice(0, 4).map((item) => (
                  <div
                    key={item.id}
                    style={{
                      display: 'flex',
                      justifyContent: 'space-between',
                      padding: '0.55rem 0.75rem',
                      borderRadius: 'var(--radius-sm)',
                      background: 'var(--bg-input)',
                      fontSize: '0.85rem',
                    }}
                  >
                    <span>{item.targetRole}</span>
                    <span className="badge badge-primary">{item.atsScore}/100</span>
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
