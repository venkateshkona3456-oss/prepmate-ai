import React, { useEffect, useState } from 'react';
import { Gauge, CheckCircle2, XCircle, ArrowRight, RotateCcw, History } from 'lucide-react';
import { api } from '../api/client';

export default function AdaptiveAptitudePage() {
  const [category, setCategory] = useState('ALL');
  const [questionCount, setQuestionCount] = useState(5);
  const [session, setSession] = useState(null);
  const [question, setQuestion] = useState(null);
  const [selectedOption, setSelectedOption] = useState('');
  const [lastFeedback, setLastFeedback] = useState(null);
  const [history, setHistory] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const loadHistory = () => {
    api
      .getAdaptiveAptitudeHistory()
      .then((list) => setHistory(list || []))
      .catch(() => {});
  };

  useEffect(() => {
    loadHistory();
  }, []);

  const handleStart = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    setLastFeedback(null);
    setSelectedOption('');
    try {
      const res = await api.startAdaptiveAptitude({
        category,
        questionCount: Number(questionCount),
      });
      setSession(res.session);
      setQuestion(res.question);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleSubmitAnswer = async () => {
    if (!session || !question || !selectedOption) return;
    setLoading(true);
    setError('');
    try {
      const res = await api.answerAdaptiveAptitude({
        sessionId: session.id,
        questionId: question.id,
        selectedOption,
      });
      setSession(res.session);
      setLastFeedback(res);
      setSelectedOption('');
      if (res.completed) {
        setQuestion(null);
        loadHistory();
      } else {
        setQuestion(res.nextQuestion);
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const reset = () => {
    setSession(null);
    setQuestion(null);
    setLastFeedback(null);
    setSelectedOption('');
    setError('');
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Adaptive Aptitude Tests</h1>
          <p className="page-subtitle">
            Difficulty adapts live to your accuracy: answer correctly to unlock Harder problems, or step down to rebuild fundamentals.
          </p>
        </div>
        {session && (
          <button className="btn btn-secondary" onClick={reset}>
            <RotateCcw size={15} /> New Adaptive Test
          </button>
        )}
      </div>

      {error && (
        <div className="card" style={{ marginBottom: '1rem', borderColor: 'rgba(239,68,68,0.4)' }}>
          <span style={{ color: '#fca5a5', fontSize: '0.88rem' }}>{error}</span>
        </div>
      )}

      {!session ? (
        <div className="grid grid-2">
          <form className="card" onSubmit={handleStart}>
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.6rem', marginBottom: '0.8rem' }}>
              <Gauge size={20} color="#fbbf24" />
              <h3 style={{ fontWeight: 700 }}>Configure Adaptive Test</h3>
            </div>
            <p style={{ fontSize: '0.86rem', color: 'var(--text-muted)', marginBottom: '1rem' }}>
              Your starting difficulty is personalized automatically from your past Aptitude scores. Each answer immediately adapts the next question.
            </p>
            <div className="form-group">
              <label className="form-label">Focus Category</label>
              <select value={category} onChange={(e) => setCategory(e.target.value)}>
                <option value="ALL">All Categories (Quant, Logical &amp; Verbal)</option>
                <option value="QUANTITATIVE">Quantitative Aptitude</option>
                <option value="LOGICAL">Logical Reasoning</option>
                <option value="VERBAL">Verbal Ability</option>
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">Number of Questions</label>
              <select value={questionCount} onChange={(e) => setQuestionCount(Number(e.target.value))}>
                <option value={3}>3 Questions (Quick Check)</option>
                <option value={5}>5 Questions (Standard Adaptive)</option>
                <option value={8}>8 Questions (Deep Practice)</option>
              </select>
            </div>
            <button type="submit" className="btn btn-primary" disabled={loading}>
              <Gauge size={16} /> {loading ? 'Starting...' : 'Start Adaptive Aptitude Test'}
            </button>
          </form>

          <div className="card">
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontWeight: 700, marginBottom: '0.85rem' }}>
              <History size={18} color="#818cf8" /> Adaptive Test History ({history.length})
            </div>
            {history.length === 0 ? (
              <p style={{ color: 'var(--text-muted)', fontSize: '0.88rem' }}>
                No adaptive aptitude tests taken yet. Start a session to calibrate your level!
              </p>
            ) : (
              <div style={{ display: 'flex', flexDirection: 'column', gap: '0.55rem', maxHeight: 300, overflowY: 'auto' }}>
                {history.map((h) => (
                  <div key={h.id} style={{ padding: '0.7rem', borderRadius: 'var(--radius-sm)', background: 'var(--bg-input)', border: '1px solid var(--border)', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                    <div>
                      <strong style={{ fontSize: '0.88rem' }}>{h.focusCategory}</strong>
                      <div style={{ fontSize: '0.78rem', color: 'var(--text-dim)' }}>
                        {h.correctCount}/{h.answeredCount} correct • Ended at {h.currentDifficulty}
                      </div>
                    </div>
                    <span className="badge badge-success">{Math.round(h.scorePercent || 0)}%</span>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      ) : (
        <div>
          <div className="card" style={{ marginBottom: '1rem' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '0.5rem' }}>
              <div>
                <strong>Adaptive Session ({session.focusCategory})</strong>
                <span style={{ color: 'var(--text-muted)', fontSize: '0.86rem', marginLeft: '0.6rem' }}>
                  Question {Math.min(session.answeredCount + (session.status === 'COMPLETED' ? 0 : 1), session.targetQuestions)} of {session.targetQuestions}
                </span>
              </div>
              <div style={{ display: 'flex', gap: '0.45rem' }}>
                <span className="badge badge-warning">Difficulty: {session.currentDifficulty}</span>
                <span className="badge badge-success">Score: {session.correctCount}/{session.answeredCount}</span>
              </div>
            </div>
          </div>

          {lastFeedback && (
            <div className="card" style={{ marginBottom: '1rem', borderColor: lastFeedback.correct ? 'rgba(16,185,129,0.45)' : 'rgba(239,68,68,0.45)' }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '0.4rem' }}>
                {lastFeedback.correct ? <CheckCircle2 size={18} color="#34d399" /> : <XCircle size={18} color="#f87171" />}
                <strong>{lastFeedback.correct ? 'Correct Answer!' : `Incorrect (Correct Option: ${lastFeedback.correctOption})`}</strong>
                <span className="badge badge-accent">
                  {lastFeedback.previousDifficulty} → {lastFeedback.nextDifficulty}
                </span>
              </div>
              <p style={{ fontSize: '0.86rem', color: 'var(--text-muted)' }}>{lastFeedback.explanation}</p>
            </div>
          )}

          {session.status === 'COMPLETED' ? (
            <div className="card">
              <h3 style={{ fontSize: '1.15rem', fontWeight: 800, marginBottom: '0.5rem' }}>Adaptive Test Completed!</h3>
              <p style={{ color: 'var(--text-muted)', marginBottom: '1rem' }}>
                You answered <strong>{session.correctCount}</strong> out of <strong>{session.answeredCount}</strong> questions correctly (<strong>{Math.round(session.scorePercent || 0)}%</strong>). Your Readiness Score and Aptitude History have been updated.
              </p>
              <button className="btn btn-primary" onClick={reset}>
                <RotateCcw size={15} /> Start Another Adaptive Test
              </button>
            </div>
          ) : question ? (
            <div className="card">
              <div style={{ display: 'flex', gap: '0.4rem', marginBottom: '0.65rem' }}>
                <span className="badge badge-primary">{question.category}</span>
                <span className="badge badge-accent">{question.topic}</span>
                <span className="badge badge-warning">{question.difficulty}</span>
              </div>
              <p style={{ fontWeight: 600, fontSize: '1rem', marginBottom: '0.9rem' }}>{question.questionText}</p>
              <div className="grid grid-2" style={{ gap: '0.6rem', marginBottom: '1rem' }}>
                {['A', 'B', 'C', 'D'].map((opt) => (
                  <button
                    key={opt}
                    type="button"
                    className={`btn ${selectedOption === opt ? 'btn-primary' : 'btn-secondary'}`}
                    style={{ justifyContent: 'flex-start', textAlign: 'left' }}
                    onClick={() => setSelectedOption(opt)}
                  >
                    <strong>{opt}.</strong> {question[`option${opt}`]}
                  </button>
                ))}
              </div>
              <button className="btn btn-primary" disabled={!selectedOption || loading} onClick={handleSubmitAnswer}>
                {loading ? 'Checking...' : 'Submit & Adapt Next Question'} <ArrowRight size={15} />
              </button>
            </div>
          ) : null}
        </div>
      )}
    </div>
  );
}
