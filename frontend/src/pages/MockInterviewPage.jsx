import React, { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { Mic, Send, Sparkles, RotateCcw, History } from 'lucide-react';
import { api } from '../api/client';

export default function MockInterviewPage() {
  const [searchParams] = useSearchParams();
  const initialCompany = searchParams.get('company') || 'TCS';

  const [company, setCompany] = useState(initialCompany);
  const [interviewType, setInterviewType] = useState('Technical + HR');
  const [roleTitle, setRoleTitle] = useState('Software Engineer');
  const [sessionId, setSessionId] = useState(null);
  const [messages, setMessages] = useState([]);
  const [answer, setAnswer] = useState('');
  const [loading, setLoading] = useState(false);
  const [evaluation, setEvaluation] = useState(null);
  const [history, setHistory] = useState([]);
  const [error, setError] = useState('');

  const loadHistory = () => {
    api
      .getInterviewHistory()
      .then((list) => setHistory(list || []))
      .catch(() => {});
  };

  useEffect(() => {
    loadHistory();
  }, []);

  const startInterview = async () => {
    if (!roleTitle.trim()) {
      setError('Please enter a target role.');
      return;
    }
    setLoading(true);
    setEvaluation(null);
    setError('');
    try {
      const res = await api.startMockInterview({ company, interviewType, roleTitle: roleTitle.trim() });
      setSessionId(res.sessionId);
      setMessages([{ sender: 'ai', text: res.question }]);
    } catch (err) {
      setError(`Unable to start interview: ${err.message}`);
    } finally {
      setLoading(false);
    }
  };

  const sendReply = async (e, finish = false) => {
    if (e) e.preventDefault();
    if (!answer.trim() && !finish) return;

    const userText = finish ? '[End Interview & Evaluate]' : answer.trim();
    setMessages((prev) => [...prev, { sender: 'user', text: userText }]);
    setAnswer('');
    setLoading(true);
    setError('');

    try {
      const res = await api.replyMockInterview({
        sessionId,
        answer: userText,
        finish,
      });
      if (res.reply) {
        setMessages((prev) => [...prev, { sender: 'ai', text: res.reply }]);
      }
      if (res.evaluation) {
        setEvaluation({ text: res.evaluation, score: res.overallScore });
        loadHistory();
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const reset = () => {
    setSessionId(null);
    setMessages([]);
    setEvaluation(null);
    setAnswer('');
    setError('');
    loadHistory();
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">AI Mock Interview</h1>
          <p className="page-subtitle">
            Simulate realistic Technical & HR interviews tailored to TCS, Infosys, Accenture, or custom roles.
          </p>
        </div>
        {sessionId && (
          <button className="btn btn-secondary" onClick={reset}>
            <RotateCcw size={15} /> New Session
          </button>
        )}
      </div>

      {error && (
        <div className="card" style={{ marginBottom: '1rem', borderColor: 'rgba(239,68,68,0.4)' }}>
          <span style={{ color: '#fca5a5', fontSize: '0.88rem' }}>{error}</span>
        </div>
      )}

      {!sessionId ? (
        <div className="grid grid-2">
          <div className="card">
            <h3 style={{ fontWeight: 700, marginBottom: '1rem' }}>Configure Your Mock Interview</h3>
            <div className="form-group">
              <label className="form-label">Target Company</label>
              <select value={company} onChange={(e) => setCompany(e.target.value)}>
                <option value="TCS">TCS (Ninja / Digital / Prime)</option>
                <option value="Infosys">Infosys (SE / DSE / SP)</option>
                <option value="Accenture">Accenture (ASE / AASE)</option>
                <option value="General Tech">General Product / Service Company</option>
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">Interview Round</label>
              <select value={interviewType} onChange={(e) => setInterviewType(e.target.value)}>
                <option value="Technical + HR">Technical + HR</option>
                <option value="Technical (DSA, OOPS, DBMS, SQL)">Technical (DSA, OOPS, DBMS, SQL)</option>
                <option value="HR & Behavioral">HR & Behavioral</option>
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">Target Role</label>
              <input value={roleTitle} onChange={(e) => setRoleTitle(e.target.value)} />
            </div>
            <button className="btn btn-primary" onClick={startInterview} disabled={loading}>
              <Mic size={16} /> {loading ? 'Starting Gemini Interviewer...' : 'Start Mock Interview'}
            </button>
          </div>

          <div className="card">
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontWeight: 700, marginBottom: '1rem' }}>
              <History size={18} color="#818cf8" /> Past Mock Interviews
            </div>
            {history.length === 0 ? (
              <p style={{ color: 'var(--text-muted)', fontSize: '0.88rem' }}>
                No past sessions yet. Start your first mock interview on the left!
              </p>
            ) : (
              <div style={{ display: 'flex', flexDirection: 'column', gap: '0.6rem' }}>
                {history.slice(0, 6).map((item) => (
                  <div
                    key={item.id}
                    style={{
                      display: 'flex',
                      justifyContent: 'space-between',
                      alignItems: 'center',
                      padding: '0.65rem 0.85rem',
                      borderRadius: 'var(--radius-sm)',
                      background: 'var(--bg-input)',
                      border: '1px solid var(--border)',
                      fontSize: '0.86rem',
                    }}
                  >
                    <div>
                      <strong>{item.company}</strong> • {item.interviewType}
                    </div>
                    <span className="badge badge-primary">
                      {item.overallScore > 0 ? `${item.overallScore}/100` : 'In Progress'}
                    </span>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          <div className="chat-box">
            {messages.map((m, idx) => (
              <div key={idx} className={`chat-msg ${m.sender}`}>
                {m.text}
              </div>
            ))}
            {loading && <div className="chat-msg ai">Thinking...</div>}
          </div>

          {!evaluation ? (
            <form onSubmit={(e) => sendReply(e, false)} style={{ display: 'flex', gap: '0.65rem', flexWrap: 'wrap' }}>
              <input
                style={{ flex: 1, minWidth: 240 }}
                placeholder="Type your interview answer..."
                value={answer}
                onChange={(e) => setAnswer(e.target.value)}
                disabled={loading}
              />
              <button type="submit" className="btn btn-primary" disabled={loading || !answer.trim()}>
                <Send size={15} /> Send Answer
              </button>
              <button
                type="button"
                className="btn btn-success"
                onClick={() => sendReply(null, true)}
                disabled={loading}
              >
                Finish & Get Score
              </button>
            </form>
          ) : (
            <div className="card" style={{ borderColor: 'rgba(16,185,129,0.45)' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.65rem' }}>
                <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontWeight: 700 }}>
                  <Sparkles size={18} color="#10b981" /> Interview Evaluation Report
                </div>
                <span className="badge badge-success">Score: {evaluation.score}/100</span>
              </div>
              <pre style={{ whiteSpace: 'pre-wrap', fontFamily: 'var(--font-sans)', color: 'var(--text-muted)', fontSize: '0.9rem' }}>
                {evaluation.text}
              </pre>
            </div>
          )}
        </div>
      )}
    </div>
  );
}
