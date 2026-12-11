import React, { useEffect, useState } from 'react';
import { Play, Lightbulb, Sparkles, RotateCcw, History } from 'lucide-react';
import { api } from '../api/client';

const LANGUAGES = ['ALL', 'JAVA', 'PYTHON', 'SQL'];

export default function CodingPage() {
  const [language, setLanguage] = useState('ALL');
  const [problems, setProblems] = useState([]);
  const [selected, setSelected] = useState(null);
  const [code, setCode] = useState('');
  const [showHint, setShowHint] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [feedback, setFeedback] = useState(null);
  const [submissions, setSubmissions] = useState([]);
  const [error, setError] = useState('');

  const loadSubmissions = () => {
    api
      .getCodingSubmissions()
      .then((list) => setSubmissions(list || []))
      .catch(() => {});
  };

  useEffect(() => {
    setError('');
    api
      .getCodingProblems(language)
      .then((list) => {
        setProblems(list || []);
        if (list && list.length > 0) {
          setSelected(list[0]);
          setCode(list[0].starterCode || '');
          setFeedback(null);
          setShowHint(false);
        } else {
          setSelected(null);
        }
      })
      .catch((err) => {
        setError(err.message);
        setProblems([]);
      });
    loadSubmissions();
  }, [language]);

  const selectProblem = (p) => {
    setSelected(p);
    setCode(p.starterCode || '');
    setFeedback(null);
    setShowHint(false);
    setError('');
  };

  const handleSubmit = async () => {
    if (!selected) return;
    if (!code.trim() || code.trim().length < 5) {
      setError('Please write your solution code before submitting.');
      return;
    }
    setSubmitting(true);
    setFeedback(null);
    setError('');
    try {
      const res = await api.submitCode({
        problemId: selected.id,
        language: selected.language,
        submittedCode: code,
      });
      setFeedback(res);
      loadSubmissions();
    } catch (err) {
      setError(err.message);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Java, Python & SQL Coding Practice</h1>
          <p className="page-subtitle">
            Write solutions and get instant AI code review, complexity analysis, and placement tips.
          </p>
        </div>
      </div>

      <div className="tabs">
        {LANGUAGES.map((lang) => (
          <button
            key={lang}
            className={`tab-btn ${language === lang ? 'active' : ''}`}
            onClick={() => setLanguage(lang)}
          >
            {lang}
          </button>
        ))}
      </div>

      {error && (
        <div className="card" style={{ marginBottom: '1rem', borderColor: 'rgba(239,68,68,0.4)' }}>
          <span style={{ color: '#fca5a5', fontSize: '0.88rem' }}>{error}</span>
        </div>
      )}

      <div className="coding-layout">
        {/* Problem List */}
        <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem', alignSelf: 'start' }}>
          <div className="card" style={{ padding: '0.85rem' }}>
            <h3 style={{ fontSize: '0.92rem', fontWeight: 700, marginBottom: '0.75rem', padding: '0 0.35rem' }}>
              Problems ({problems.length})
            </h3>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.45rem' }}>
              {problems.map((p) => (
                <button
                  key={p.id}
                  type="button"
                  onClick={() => selectProblem(p)}
                  style={{
                    textAlign: 'left',
                    padding: '0.7rem 0.75rem',
                    borderRadius: 'var(--radius-sm)',
                    border:
                      selected?.id === p.id ? '1px solid var(--primary)' : '1px solid var(--border)',
                    background: selected?.id === p.id ? 'var(--primary-soft)' : 'var(--bg-input)',
                    color: 'var(--text)',
                  }}
                >
                  <div style={{ fontWeight: 600, fontSize: '0.88rem' }}>{p.title}</div>
                  <div style={{ display: 'flex', gap: '0.4rem', marginTop: '0.35rem' }}>
                    <span className="badge badge-accent">{p.language}</span>
                    <span className="badge badge-warning">{p.difficulty}</span>
                  </div>
                </button>
              ))}
            </div>
          </div>

          {submissions.length > 0 && (
            <div className="card" style={{ padding: '0.85rem' }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.45rem', fontSize: '0.88rem', fontWeight: 700, marginBottom: '0.65rem' }}>
                <History size={15} color="#22d3ee" /> Recent Submissions
              </div>
              <div style={{ display: 'flex', flexDirection: 'column', gap: '0.45rem' }}>
                {submissions.slice(0, 4).map((s) => (
                  <div
                    key={s.id}
                    style={{
                      display: 'flex',
                      justifyContent: 'space-between',
                      fontSize: '0.82rem',
                      padding: '0.45rem 0.6rem',
                      borderRadius: 'var(--radius-sm)',
                      background: 'var(--bg-input)',
                    }}
                  >
                    <span>{s.language} • #{s.problemId}</span>
                    <span className="badge badge-success">{s.score}/100</span>
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>

        {/* Workspace */}
        {selected ? (
          <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
            <div className="card">
              <div style={{ display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: '0.5rem', marginBottom: '0.65rem' }}>
                <h2 style={{ fontSize: '1.2rem', fontWeight: 700 }}>{selected.title}</h2>
                <div style={{ display: 'flex', gap: '0.45rem' }}>
                  <span className="badge badge-primary">{selected.language}</span>
                  <span className="badge badge-accent">{selected.topic}</span>
                </div>
              </div>
              <p style={{ color: 'var(--text-muted)', fontSize: '0.92rem', marginBottom: '0.9rem' }}>
                {selected.description}
              </p>

              <div className="grid grid-2" style={{ gap: '0.75rem' }}>
                <div style={{ background: 'var(--bg-input)', padding: '0.75rem', borderRadius: 'var(--radius-sm)', border: '1px solid var(--border)' }}>
                  <div style={{ fontSize: '0.75rem', color: 'var(--text-dim)', fontWeight: 700 }}>SAMPLE INPUT</div>
                  <code style={{ fontFamily: 'var(--font-mono)', fontSize: '0.82rem' }}>{selected.sampleInput}</code>
                </div>
                <div style={{ background: 'var(--bg-input)', padding: '0.75rem', borderRadius: 'var(--radius-sm)', border: '1px solid var(--border)' }}>
                  <div style={{ fontSize: '0.75rem', color: 'var(--text-dim)', fontWeight: 700 }}>SAMPLE OUTPUT</div>
                  <code style={{ fontFamily: 'var(--font-mono)', fontSize: '0.82rem' }}>{selected.sampleOutput}</code>
                </div>
              </div>

              {showHint && (
                <div
                  style={{
                    marginTop: '0.85rem',
                    padding: '0.75rem',
                    borderRadius: 'var(--radius-sm)',
                    background: 'var(--warning-soft)',
                    color: '#fde68a',
                    fontSize: '0.86rem',
                  }}
                >
                  <strong>Hint:</strong> {selected.solutionHint}
                </div>
              )}
            </div>

            <div className="card">
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '0.5rem', marginBottom: '0.75rem' }}>
                <span style={{ fontWeight: 600, fontSize: '0.9rem' }}>Code Editor ({selected.language})</span>
                <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap' }}>
                  <button
                    className="btn btn-secondary"
                    type="button"
                    onClick={() => setCode(selected.starterCode || '')}
                  >
                    <RotateCcw size={15} /> Reset
                  </button>
                  <button className="btn btn-secondary" type="button" onClick={() => setShowHint(!showHint)}>
                    <Lightbulb size={15} /> {showHint ? 'Hide Hint' : 'Show Hint'}
                  </button>
                  <button className="btn btn-primary" type="button" onClick={handleSubmit} disabled={submitting}>
                    <Play size={15} /> {submitting ? 'Evaluating...' : 'Submit & AI Review'}
                  </button>
                </div>
              </div>

              <textarea
                className="code-editor"
                value={code}
                onChange={(e) => setCode(e.target.value)}
                spellCheck={false}
              />
            </div>

            {feedback && (
              <div className="card" style={{ borderColor: 'rgba(99,102,241,0.45)' }}>
                <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '0.65rem' }}>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontWeight: 700 }}>
                    <Sparkles size={18} color="#818cf8" /> AI Code Evaluation
                  </div>
                  <span className="badge badge-success">Score: {feedback.score}/100</span>
                </div>
                <pre style={{ whiteSpace: 'pre-wrap', fontFamily: 'var(--font-sans)', fontSize: '0.9rem', color: 'var(--text-muted)' }}>
                  {feedback.aiFeedback}
                </pre>
              </div>
            )}
          </div>
        ) : (
          <div className="card">Select a problem from the left or start the backend server.</div>
        )}
      </div>
    </div>
  );
}
