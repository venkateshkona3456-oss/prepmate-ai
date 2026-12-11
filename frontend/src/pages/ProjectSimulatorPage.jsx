import React, { useEffect, useState } from 'react';
import { FolderGit2, Send, Sparkles, RotateCcw, History } from 'lucide-react';
import { api } from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function ProjectSimulatorPage() {
  const { user } = useAuth();
  const [projectTitle, setProjectTitle] = useState('');
  const [techStack, setTechStack] = useState('');
  const [projectDescription, setProjectDescription] = useState('');
  const [targetRole, setTargetRole] = useState(user?.targetRole || 'Software Engineer');
  const [sessionId, setSessionId] = useState(null);
  const [messages, setMessages] = useState([]);
  const [answer, setAnswer] = useState('');
  const [evaluation, setEvaluation] = useState(null);
  const [history, setHistory] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const loadHistory = () => {
    api
      .getProjectDefenseHistory()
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
    setEvaluation(null);
    try {
      const res = await api.startProjectDefense({
        projectTitle: projectTitle.trim(),
        techStack: techStack.trim(),
        projectDescription: projectDescription.trim(),
        targetRole: targetRole.trim() || 'Software Engineer',
      });
      setSessionId(res.sessionId);
      setMessages([{ sender: 'ai', text: res.question }]);
    } catch (err) {
      setError(`Unable to start Project Defense: ${err.message}`);
    } finally {
      setLoading(false);
    }
  };

  const handleReply = async (e, finish = false) => {
    if (e) e.preventDefault();
    if (!answer.trim() && !finish) return;

    const userText = finish ? '[End Defense & Evaluate]' : answer.trim();
    setMessages((prev) => [...prev, { sender: 'user', text: userText }]);
    setAnswer('');
    setLoading(true);
    setError('');
    try {
      const res = await api.replyProjectDefense({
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
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Project Explanation Simulator</h1>
          <p className="page-subtitle">
            Enter a resume project and practice defending its architecture, database schema, API tradeoffs, and edge cases against AI interviewer cross-questions.
          </p>
        </div>
        {sessionId && (
          <button className="btn btn-secondary" onClick={reset}>
            <RotateCcw size={15} /> Defend Another Project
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
              <FolderGit2 size={20} color="#22d3ee" />
              <h3 style={{ fontWeight: 700 }}>Project Details</h3>
            </div>
            <div className="form-group">
              <label className="form-label">Project Title</label>
              <input value={projectTitle} onChange={(e) => setProjectTitle(e.target.value)} required placeholder="e.g., Campus Placement Portal / Real-Time Chat App" />
            </div>
            <div className="form-group">
              <label className="form-label">Tech Stack</label>
              <input value={techStack} onChange={(e) => setTechStack(e.target.value)} required placeholder="e.g., React, Spring Boot, MySQL, JWT, Redis" />
            </div>
            <div className="form-group">
              <label className="form-label">Target Role</label>
              <input value={targetRole} onChange={(e) => setTargetRole(e.target.value)} />
            </div>
            <div className="form-group">
              <label className="form-label">How It Works &amp; Key Features</label>
              <textarea
                rows={4}
                style={{ width: '100%' }}
                value={projectDescription}
                onChange={(e) => setProjectDescription(e.target.value)}
                required
                placeholder="Describe what problem it solves, database tables, API design, and challenges you solved..."
              />
            </div>
            <button type="submit" className="btn btn-primary" disabled={loading}>
              <Sparkles size={16} /> {loading ? 'Generating Questions...' : 'Start Project Defense'}
            </button>
          </form>

          <div className="card">
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontWeight: 700, marginBottom: '0.85rem' }}>
              <History size={18} color="#818cf8" /> Past Project Defenses ({history.length})
            </div>
            {history.length === 0 ? (
              <p style={{ color: 'var(--text-muted)', fontSize: '0.88rem' }}>
                Start a Project Defense session to prepare for technical deep-dive rounds and save evaluations.
              </p>
            ) : (
              <div style={{ display: 'flex', flexDirection: 'column', gap: '0.6rem', maxHeight: 340, overflowY: 'auto' }}>
                {history.map((item) => (
                  <div key={item.id} style={{ padding: '0.75rem', borderRadius: 'var(--radius-sm)', background: 'var(--bg-input)', border: '1px solid var(--border)' }}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: '0.5rem' }}>
                      <strong>{item.projectTitle}</strong>
                      <span className="badge badge-success">{item.overallScore ? `${item.overallScore}/100` : item.status}</span>
                    </div>
                    <div style={{ fontSize: '0.78rem', color: 'var(--text-dim)', marginTop: '0.25rem' }}>{item.techStack}</div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      ) : (
        <div className="card">
          <div style={{ marginBottom: '0.85rem', display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: '0.5rem' }}>
            <div>
              <strong>{projectTitle}</strong> <span style={{ color: 'var(--text-dim)', fontSize: '0.84rem' }}>({techStack})</span>
            </div>
            <span className="badge badge-primary">Technical Deep-Dive</span>
          </div>

          <div className="chat-box" style={{ marginBottom: '0.9rem' }}>
            {messages.map((m, i) => (
              <div key={i} className={`chat-msg ${m.sender}`}>
                {m.text}
              </div>
            ))}
          </div>

          {!evaluation ? (
            <form onSubmit={(e) => handleReply(e, false)}>
              <div className="form-group">
                <textarea
                  rows={3}
                  style={{ width: '100%' }}
                  placeholder="Explain your architecture decision or answer the interviewer's follow-up..."
                  value={answer}
                  onChange={(e) => setAnswer(e.target.value)}
                />
              </div>
              <div style={{ display: 'flex', gap: '0.65rem', flexWrap: 'wrap' }}>
                <button type="submit" className="btn btn-primary" disabled={loading || !answer.trim()}>
                  <Send size={15} /> {loading ? 'Thinking...' : 'Send Explanation'}
                </button>
                <button type="button" className="btn btn-success" disabled={loading} onClick={() => handleReply(null, true)}>
                  Finish &amp; Get AI Evaluation
                </button>
              </div>
            </form>
          ) : (
            <div style={{ padding: '1rem', borderRadius: 'var(--radius-sm)', background: 'var(--bg-input)', border: '1px solid rgba(16,185,129,0.4)' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.5rem' }}>
                <strong>Project Defense Evaluation</strong>
                <span className="badge badge-success">Score: {evaluation.score}/100 (+25 pts)</span>
              </div>
              <p style={{ whiteSpace: 'pre-wrap', fontSize: '0.88rem', color: 'var(--text-muted)' }}>{evaluation.text}</p>
            </div>
          )}
        </div>
      )}
    </div>
  );
}
