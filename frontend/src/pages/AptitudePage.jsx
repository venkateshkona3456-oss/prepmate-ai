import React, { useCallback, useEffect, useState } from 'react';
import { Clock, CheckCircle2, XCircle, RotateCcw, Award, History } from 'lucide-react';
import { api } from '../api/client';

const CATEGORIES = ['ALL', 'QUANTITATIVE', 'LOGICAL', 'VERBAL'];

export default function AptitudePage() {
  const [category, setCategory] = useState('ALL');
  const [questions, setQuestions] = useState([]);
  const [answers, setAnswers] = useState({});
  const [submitted, setSubmitted] = useState(false);
  const [result, setResult] = useState(null);
  const [history, setHistory] = useState([]);
  const [secondsLeft, setSecondsLeft] = useState(600);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadHistory = useCallback(() => {
    api
      .getAptitudeHistory()
      .then((data) => setHistory(data || []))
      .catch(() => {});
  }, []);

  const loadQuestions = useCallback(async (cat) => {
    setLoading(true);
    setError('');
    try {
      const data = await api.getAptitudeQuestions(cat);
      setQuestions(data || []);
      setAnswers({});
      setSubmitted(false);
      setResult(null);
      setSecondsLeft(600);
    } catch (err) {
      setError(err.message);
      setQuestions([]);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadQuestions(category);
    loadHistory();
  }, [category, loadQuestions, loadHistory]);

  const handleSubmit = useCallback(async () => {
    if (questions.length === 0 || submitted) return;
    let correct = 0;
    questions.forEach((q) => {
      if (answers[q.id] === q.correctOption) correct += 1;
    });
    const scorePercent = Math.round((correct / questions.length) * 100);
    setSubmitted(true);
    setResult({ correct, total: questions.length, scorePercent });

    try {
      await api.submitAptitudeAttempt({
        category,
        totalQuestions: questions.length,
        correctAnswers: correct,
        scorePercent,
      });
      loadHistory();
    } catch (err) {
      setError(`Score calculated locally, but failed to save to server: ${err.message}`);
    }
  }, [answers, category, loadHistory, questions, submitted]);

  useEffect(() => {
    if (submitted || questions.length === 0) return;
    if (secondsLeft === 0) {
      handleSubmit();
      return;
    }
    const timer = setInterval(() => {
      setSecondsLeft((prev) => (prev > 0 ? prev - 1 : 0));
    }, 1000);
    return () => clearInterval(timer);
  }, [submitted, questions.length, secondsLeft, handleSubmit]);

  const formatTime = (sec) => {
    const m = Math.floor(sec / 60);
    const s = sec % 60;
    return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`;
  };

  const handleSelect = (qId, option) => {
    if (submitted) return;
    setAnswers((prev) => ({ ...prev, [qId]: option }));
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Aptitude Practice</h1>
          <p className="page-subtitle">
            Sharpen Quantitative, Logical Reasoning, and Verbal Ability for campus placement tests.
          </p>
        </div>
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
          <span className="badge badge-accent" style={{ padding: '0.45rem 0.85rem', fontSize: '0.85rem' }}>
            <Clock size={15} /> {formatTime(secondsLeft)}
          </span>
          <button className="btn btn-secondary" onClick={() => loadQuestions(category)}>
            <RotateCcw size={15} /> Reset
          </button>
        </div>
      </div>

      <div className="tabs">
        {CATEGORIES.map((cat) => (
          <button
            key={cat}
            className={`tab-btn ${category === cat ? 'active' : ''}`}
            onClick={() => setCategory(cat)}
          >
            {cat}
          </button>
        ))}
      </div>

      {error && (
        <div className="card" style={{ marginBottom: '1rem', borderColor: 'rgba(239,68,68,0.4)' }}>
          <span style={{ color: '#fca5a5', fontSize: '0.88rem' }}>{error}</span>
        </div>
      )}

      {result && (
        <div
          className="card"
          style={{
            marginBottom: '1.25rem',
            borderColor: result.scorePercent >= 60 ? 'rgba(16,185,129,0.4)' : 'rgba(245,158,11,0.4)',
          }}
        >
          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', flexWrap: 'wrap', gap: '1rem' }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
              <Award size={26} color={result.scorePercent >= 60 ? '#10b981' : '#f59e0b'} />
              <div>
                <h3 style={{ fontSize: '1.1rem', fontWeight: 700 }}>
                  Score: {result.correct} / {result.total} ({result.scorePercent}%)
                </h3>
                <p style={{ color: 'var(--text-muted)', fontSize: '0.86rem' }}>
                  Review the explanations below to strengthen weak topics.
                </p>
              </div>
            </div>
            <button className="btn btn-primary" onClick={() => loadQuestions(category)}>
              Practice Again
            </button>
          </div>
        </div>
      )}

      {loading ? (
        <div className="card">Loading aptitude questions...</div>
      ) : questions.length === 0 ? (
        <div className="card">
          No questions found. Make sure the Spring Boot backend and MySQL database are running.
        </div>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          {questions.map((q, idx) => {
            const selected = answers[q.id];
            const options = [
              { key: 'A', text: q.optionA },
              { key: 'B', text: q.optionB },
              { key: 'C', text: q.optionC },
              { key: 'D', text: q.optionD },
            ];
            return (
              <div className="card" key={q.id}>
                <div style={{ display: 'flex', justifyContent: 'space-between', gap: '0.75rem', marginBottom: '0.65rem' }}>
                  <span className="badge badge-primary">
                    Q{idx + 1} • {q.topic}
                  </span>
                  <span className="badge badge-warning">{q.difficulty}</span>
                </div>

                <p style={{ fontWeight: 600, marginBottom: '0.9rem' }}>{q.questionText}</p>

                <div className="grid grid-2" style={{ gap: '0.65rem' }}>
                  {options.map((opt) => {
                    const isSelected = selected === opt.key;
                    const isCorrect = submitted && q.correctOption === opt.key;
                    const isWrong = submitted && isSelected && q.correctOption !== opt.key;

                    let border = 'var(--border)';
                    let bg = 'var(--bg-input)';
                    if (isCorrect) {
                      border = '#10b981';
                      bg = 'var(--success-soft)';
                    } else if (isWrong) {
                      border = '#ef4444';
                      bg = 'var(--danger-soft)';
                    } else if (isSelected) {
                      border = 'var(--primary)';
                      bg = 'var(--primary-soft)';
                    }

                    return (
                      <button
                        key={opt.key}
                        type="button"
                        onClick={() => handleSelect(q.id, opt.key)}
                        style={{
                          textAlign: 'left',
                          padding: '0.75rem 0.9rem',
                          borderRadius: 'var(--radius-sm)',
                          border: `1px solid ${border}`,
                          background: bg,
                          color: 'var(--text)',
                          display: 'flex',
                          alignItems: 'center',
                          justifyContent: 'space-between',
                          gap: '0.5rem',
                        }}
                      >
                        <span>
                          <strong>{opt.key}.</strong> {opt.text}
                        </span>
                        {isCorrect && <CheckCircle2 size={16} color="#10b981" />}
                        {isWrong && <XCircle size={16} color="#ef4444" />}
                      </button>
                    );
                  })}
                </div>

                {submitted && (
                  <div
                    style={{
                      marginTop: '0.85rem',
                      padding: '0.75rem',
                      borderRadius: 'var(--radius-sm)',
                      background: 'rgba(255,255,255,0.03)',
                      fontSize: '0.86rem',
                      color: 'var(--text-muted)',
                    }}
                  >
                    <strong style={{ color: '#a5b4fc' }}>Explanation:</strong> {q.explanation}
                  </div>
                )}
              </div>
            );
          })}

          {!submitted && (
            <div style={{ display: 'flex', justifyContent: 'flex-end', marginTop: '0.5rem' }}>
              <button className="btn btn-primary" onClick={handleSubmit}>
                Submit Test ({Object.keys(answers).length}/{questions.length} answered)
              </button>
            </div>
          )}
        </div>
      )}

      {history.length > 0 && (
        <div className="card" style={{ marginTop: '1.5rem' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontWeight: 700, marginBottom: '0.85rem' }}>
            <History size={18} color="#818cf8" /> Recent Aptitude Attempts
          </div>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
            {history.slice(0, 5).map((h) => (
              <div
                key={h.id}
                style={{
                  display: 'flex',
                  justifyContent: 'space-between',
                  alignItems: 'center',
                  padding: '0.6rem 0.85rem',
                  borderRadius: 'var(--radius-sm)',
                  background: 'var(--bg-input)',
                  border: '1px solid var(--border)',
                  fontSize: '0.86rem',
                }}
              >
                <span>
                  <strong>{h.category}</strong> • {h.correctAnswers}/{h.totalQuestions} correct
                </span>
                <span className="badge badge-primary">{Math.round(h.scorePercent)}%</span>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
