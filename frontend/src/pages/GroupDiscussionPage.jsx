import React, { useEffect, useState } from 'react';
import { MessageSquare, Send, Sparkles, RotateCcw, History } from 'lucide-react';
import { api } from '../api/client';

const SAMPLE_TOPICS = [
  'Should AI code assistants be allowed in university coding exams?',
  'Remote work vs In-office collaboration for freshers starting their career',
  'Startups vs Established MNCs: Which offers better growth for software graduates?',
  'Data privacy vs Personalization in consumer AI apps',
];

export default function GroupDiscussionPage() {
  const [topic, setTopic] = useState(SAMPLE_TOPICS[0]);
  const [stance, setStance] = useState('BALANCED');
  const [sessionId, setSessionId] = useState(null);
  const [messages, setMessages] = useState([]);
  const [contribution, setContribution] = useState('');
  const [feedback, setFeedback] = useState(null);
  const [history, setHistory] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const loadHistory = () => {
    api
      .getGdHistory()
      .then((list) => setHistory(list || []))
      .catch(() => {});
  };

  useEffect(() => {
    loadHistory();
  }, []);

  const handleStart = async (e) => {
    e.preventDefault();
    if (topic.trim().length < 5) {
      setError('Please enter a GD topic of at least 5 characters.');
      return;
    }
    setLoading(true);
    setError('');
    setFeedback(null);
    try {
      const res = await api.startGd({ topic: topic.trim(), stance });
      setSessionId(res.sessionId);
      setMessages([{ sender: 'ai', text: res.discussion }]);
    } catch (err) {
      setError(`Unable to start Group Discussion: ${err.message}`);
    } finally {
      setLoading(false);
    }
  };

  const handleReply = async (e, finish = false) => {
    if (e) e.preventDefault();
    if (!contribution.trim() && !finish) return;

    const text = finish ? '[Conclude & Summarize GD]' : contribution.trim();
    setMessages((prev) => [...prev, { sender: 'user', text }]);
    setContribution('');
    setLoading(true);
    setError('');
    try {
      const res = await api.replyGd({
        sessionId,
        contribution: text,
        finish,
      });
      if (res.discussion) {
        setMessages((prev) => [...prev, { sender: 'ai', text: res.discussion }]);
      }
      if (res.feedback) {
        setFeedback({ text: res.feedback, score: res.overallScore });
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
    setFeedback(null);
    setContribution('');
    setError('');
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Group Discussion Simulator</h1>
          <p className="page-subtitle">
            Practice campus placement GD rounds against AI peer candidates (Aarav &amp; Meera) and receive Moderator scoring on communication, clarity, and leadership.
          </p>
        </div>
        {sessionId && (
          <button className="btn btn-secondary" onClick={reset}>
            <RotateCcw size={15} /> New GD Topic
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
          <form className="card" onSubmit={handleStart}>
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.6rem', marginBottom: '0.8rem' }}>
              <MessageSquare size={20} color="#c084fc" />
              <h3 style={{ fontWeight: 700 }}>Setup GD Room</h3>
            </div>
            <div className="form-group">
              <label className="form-label">Quick Topic Presets</label>
              <div style={{ display: 'flex', flexDirection: 'column', gap: '0.4rem' }}>
                {SAMPLE_TOPICS.map((t) => (
                  <button
                    key={t}
                    type="button"
                    className={`btn ${topic === t ? 'btn-primary' : 'btn-secondary'}`}
                    style={{ justifyContent: 'flex-start', textAlign: 'left', fontSize: '0.82rem' }}
                    onClick={() => setTopic(t)}
                  >
                    {t}
                  </button>
                ))}
              </div>
            </div>
            <div className="form-group">
              <label className="form-label">GD Topic (or enter custom topic)</label>
              <input value={topic} onChange={(e) => setTopic(e.target.value)} required />
            </div>
            <div className="form-group">
              <label className="form-label">Your Intended Stance</label>
              <select value={stance} onChange={(e) => setStance(e.target.value)}>
                <option value="BALANCED">Balanced / Analytical</option>
                <option value="SUPPORTING">For the Motion</option>
                <option value="OPPOSING">Counterpoint / Risk-Focused</option>
              </select>
            </div>
            <button type="submit" className="btn btn-primary" disabled={loading}>
              <Sparkles size={16} /> {loading ? 'Joining GD Room...' : 'Start Group Discussion'}
            </button>
          </form>

          <div className="card">
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontWeight: 700, marginBottom: '0.85rem' }}>
              <History size={18} color="#34d399" /> Past GD Evaluations ({history.length})
            </div>
            {history.length === 0 ? (
              <p style={{ color: 'var(--text-muted)', fontSize: '0.88rem' }}>
                Join a GD simulation to practice structured opening points, counterarguments, and summarization.
              </p>
            ) : (
              <div style={{ display: 'flex', flexDirection: 'column', gap: '0.55rem', maxHeight: 340, overflowY: 'auto' }}>
                {history.map((h) => (
                  <div key={h.id} style={{ padding: '0.7rem', borderRadius: 'var(--radius-sm)', background: 'var(--bg-input)', border: '1px solid var(--border)' }}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: '0.5rem' }}>
                      <strong style={{ fontSize: '0.86rem' }}>{h.topic}</strong>
                      <span className="badge badge-success">{h.overallScore ? `${h.overallScore}/100` : h.status}</span>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      ) : (
        <div className="card">
          <div style={{ marginBottom: '0.85rem', display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: '0.5rem' }}>
            <strong>Topic: {topic}</strong>
            <span className="badge badge-accent">Stance: {stance}</span>
          </div>

          <div className="chat-box" style={{ marginBottom: '0.9rem' }}>
            {messages.map((m, i) => (
              <div key={i} className={`chat-msg ${m.sender}`}>
                {m.text}
              </div>
            ))}
          </div>

          {!feedback ? (
            <form onSubmit={(e) => handleReply(e, false)}>
              <div className="form-group">
                <textarea
                  rows={3}
                  style={{ width: '100%' }}
                  placeholder="Present your point concisely with real-world examples or summarize peer viewpoints..."
                  value={contribution}
                  onChange={(e) => setContribution(e.target.value)}
                />
              </div>
              <div style={{ display: 'flex', gap: '0.65rem', flexWrap: 'wrap' }}>
                <button type="submit" className="btn btn-primary" disabled={loading || !contribution.trim()}>
                  <Send size={15} /> {loading ? 'Peers Responding...' : 'Speak in GD'}
                </button>
                <button type="button" className="btn btn-success" disabled={loading} onClick={() => handleReply(null, true)}>
                  Conclude &amp; Get Moderator Feedback
                </button>
              </div>
            </form>
          ) : (
            <div style={{ padding: '1rem', borderRadius: 'var(--radius-sm)', background: 'var(--bg-input)', border: '1px solid rgba(16,185,129,0.4)' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.5rem' }}>
                <strong>GD Moderator Evaluation</strong>
                <span className="badge badge-success">Score: {feedback.score}/100 (+25 pts)</span>
              </div>
              <p style={{ whiteSpace: 'pre-wrap', fontSize: '0.88rem', color: 'var(--text-muted)' }}>{feedback.text}</p>
            </div>
          )}
        </div>
      )}
    </div>
  );
}
