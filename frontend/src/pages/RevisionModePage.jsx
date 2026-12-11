import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { RotateCcw, Bookmark, AlertCircle, CheckCircle2, Eye, EyeOff, ArrowRight } from 'lucide-react';
import { api } from '../api/client';

export default function RevisionModePage() {
  const [data, setData] = useState(null);
  const [activeTab, setActiveTab] = useState('SAVED'); // SAVED | TARGETS | WEAK | FLASHCARD
  const [flashIdx, setFlashIdx] = useState(0);
  const [revealed, setRevealed] = useState(false);
  const [revealedMap, setRevealedMap] = useState({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = () => {
    setLoading(true);
    setError('');
    api
      .getRevisionOverview()
      .then((res) => setData(res))
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    load();
  }, []);

  const handleMarkDone = async (questionId) => {
    try {
      await api.markRevisionDone(questionId);
      load();
    } catch (err) {
      setError(err.message);
    }
  };

  const deck = [
    ...(data?.savedQuestions || []),
    ...(data?.targetUnpracticed || []),
  ];
  const currentCard = deck.length > 0 ? deck[flashIdx % deck.length] : null;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Interview Revision Mode</h1>
          <p className="page-subtitle">
            Quickly revise your saved company questions, unpracticed target-company prompts, and weak aptitude/coding topics before interviews.
          </p>
        </div>
        {deck.length > 0 && (
          <button
            className="btn btn-primary"
            onClick={() => {
              setActiveTab('FLASHCARD');
              setFlashIdx(0);
              setRevealed(false);
            }}
          >
            <RotateCcw size={15} /> Start Flashcard Revision ({deck.length})
          </button>
        )}
      </div>

      {error && (
        <div className="card" style={{ marginBottom: '1rem', borderColor: 'rgba(239,68,68,0.4)' }}>
          <span style={{ color: '#fca5a5', fontSize: '0.88rem' }}>{error}</span>
        </div>
      )}

      {loading ? (
        <div className="card">Loading your revision deck...</div>
      ) : (
        <>
          <div className="grid grid-3" style={{ marginBottom: '1.15rem' }}>
            <div className="card stat-card">
              <div>
                <div className="stat-label">Saved Questions</div>
                <div className="stat-value">{data?.savedCount ?? 0}</div>
              </div>
              <div className="stat-icon" style={{ background: 'var(--warning-soft)', color: '#fbbf24' }}>
                <Bookmark size={20} />
              </div>
            </div>
            <div className="card stat-card">
              <div>
                <div className="stat-label">Target Company Pending</div>
                <div className="stat-value">{data?.targetUnpracticed?.length ?? 0}</div>
              </div>
              <div className="stat-icon" style={{ background: 'var(--primary-soft)', color: '#818cf8' }}>
                <RotateCcw size={20} />
              </div>
            </div>
            <div className="card stat-card">
              <div>
                <div className="stat-label">Weak Areas Detected</div>
                <div className="stat-value">{data?.weakTopicsCount ?? 0}</div>
              </div>
              <div className="stat-icon" style={{ background: 'var(--danger-soft)', color: '#f87171' }}>
                <AlertCircle size={20} />
              </div>
            </div>
          </div>

          <div className="tabs">
            <button className={`tab-btn ${activeTab === 'SAVED' ? 'active' : ''}`} onClick={() => setActiveTab('SAVED')}>
              Saved Questions ({data?.savedQuestions?.length ?? 0})
            </button>
            <button className={`tab-btn ${activeTab === 'TARGETS' ? 'active' : ''}`} onClick={() => setActiveTab('TARGETS')}>
              Target Company Gaps ({data?.targetUnpracticed?.length ?? 0})
            </button>
            <button className={`tab-btn ${activeTab === 'WEAK' ? 'active' : ''}`} onClick={() => setActiveTab('WEAK')}>
              Weak Topics ({data?.weakTopicsCount ?? 0})
            </button>
            <button className={`tab-btn ${activeTab === 'FLASHCARD' ? 'active' : ''}`} onClick={() => setActiveTab('FLASHCARD')}>
              Quick Flashcard Deck ({deck.length})
            </button>
          </div>

          {activeTab === 'FLASHCARD' && (
            currentCard ? (
              <div className="card">
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.75rem', flexWrap: 'wrap', gap: '0.5rem' }}>
                  <div style={{ display: 'flex', gap: '0.4rem' }}>
                    <span className="badge badge-primary">{currentCard.companyName}</span>
                    <span className="badge badge-accent">{currentCard.questionType}</span>
                    <span className="badge badge-warning">Card {(flashIdx % deck.length) + 1} / {deck.length}</span>
                  </div>
                  <button className="btn btn-secondary" onClick={() => setRevealed(!revealed)}>
                    {revealed ? <EyeOff size={14} /> : <Eye size={14} />} {revealed ? 'Hide Answer' : 'Reveal Answer'}
                  </button>
                </div>

                <p style={{ fontSize: '1.05rem', fontWeight: 700, marginBottom: '0.85rem' }}>{currentCard.questionText}</p>

                {revealed && (
                  <div style={{ padding: '0.9rem', borderRadius: 'var(--radius-sm)', background: 'var(--bg-input)', border: '1px solid var(--border)', marginBottom: '0.9rem' }}>
                    <p style={{ marginBottom: '0.4rem' }}>
                      <strong style={{ color: '#6ee7b7' }}>Answer:</strong> {currentCard.answerText}
                    </p>
                    {currentCard.explanation && (
                      <p style={{ color: 'var(--text-muted)', fontSize: '0.88rem' }}>
                        <strong style={{ color: '#a5b4fc' }}>Explanation:</strong> {currentCard.explanation}
                      </p>
                    )}
                  </div>
                )}

                <div style={{ display: 'flex', gap: '0.65rem', flexWrap: 'wrap' }}>
                  <button className="btn btn-success" onClick={() => { handleMarkDone(currentCard.id); setRevealed(false); setFlashIdx((i) => i + 1); }}>
                    <CheckCircle2 size={15} /> Got It &amp; Next (+10 pts)
                  </button>
                  <button className="btn btn-secondary" onClick={() => { setRevealed(false); setFlashIdx((i) => i + 1); }}>
                    Skip / Next Card <ArrowRight size={14} />
                  </button>
                </div>
              </div>
            ) : (
              <div className="card">
                No saved or target-company questions in your revision deck yet. Bookmark questions in <Link to="/companies" style={{ color: '#818cf8' }}>Company Prep</Link> to practice here.
              </div>
            )
          )}

          {(activeTab === 'SAVED' || activeTab === 'TARGETS') && (() => {
            const list = activeTab === 'SAVED' ? (data?.savedQuestions || []) : (data?.targetUnpracticed || []);
            if (list.length === 0) {
              return (
                <div className="card">
                  {activeTab === 'SAVED'
                    ? 'No saved questions yet. Open Company Prep and bookmark questions for fast revision.'
                    : 'No pending questions for target companies. Star target companies in Company Prep to populate this list.'}
                </div>
              );
            }
            return (
              <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
                {list.map((q) => (
                  <div className="card" key={`${activeTab}-${q.id}`}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: '0.5rem', marginBottom: '0.45rem' }}>
                      <div style={{ display: 'flex', gap: '0.4rem', flexWrap: 'wrap' }}>
                        <span className="badge badge-primary">{q.companyName}</span>
                        <span className="badge badge-accent">{q.questionType}</span>
                        <span className={`badge ${q.practiced ? 'badge-success' : 'badge-warning'}`}>
                          {q.practiced ? 'Revised' : 'Needs Review'}
                        </span>
                      </div>
                      <div style={{ display: 'flex', gap: '0.4rem' }}>
                        <button className="btn btn-secondary" style={{ padding: '0.3rem 0.6rem', fontSize: '0.78rem' }} onClick={() => setRevealedMap((p) => ({ ...p, [q.id]: !p[q.id] }))}>
                          {revealedMap[q.id] ? 'Hide' : 'Reveal'}
                        </button>
                        {!q.practiced && (
                          <button className="btn btn-success" style={{ padding: '0.3rem 0.6rem', fontSize: '0.78rem' }} onClick={() => handleMarkDone(q.id)}>
                            <CheckCircle2 size={13} /> Mark Revised
                          </button>
                        )}
                      </div>
                    </div>
                    <p style={{ fontWeight: 600 }}>{q.questionText}</p>
                    {revealedMap[q.id] && (
                      <p style={{ fontSize: '0.86rem', color: 'var(--text-muted)', marginTop: '0.5rem' }}>
                        <strong style={{ color: '#6ee7b7' }}>Answer:</strong> {q.answerText}
                      </p>
                    )}
                  </div>
                ))}
              </div>
            );
          })()}

          {activeTab === 'WEAK' && (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.9rem' }}>
              {(data?.weakAptitudeTopics?.length === 0 && data?.weakCodingTopics?.length === 0) ? (
                <div className="card">
                  No weak topics (&lt; 75% score) detected yet! Complete Aptitude Tests or Coding Challenges to automatically highlight topics needing revision.
                </div>
              ) : (
                <>
                  {data?.weakAptitudeTopics?.map((wt) => (
                    <div className="card" key={wt.category}>
                      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.65rem' }}>
                        <strong>Weak Aptitude Category: {wt.category} (Avg {wt.averageScore}%)</strong>
                        <Link to="/adaptive-aptitude" className="btn btn-primary" style={{ padding: '0.3rem 0.7rem', fontSize: '0.8rem' }}>
                          Drill Adaptive Test
                        </Link>
                      </div>
                      <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
                        {wt.questions?.map((aq) => (
                          <div key={aq.id} style={{ padding: '0.65rem', borderRadius: 'var(--radius-sm)', background: 'var(--bg-input)', border: '1px solid var(--border)' }}>
                            <div style={{ fontWeight: 600, fontSize: '0.86rem' }}>{aq.questionText}</div>
                            <div style={{ fontSize: '0.82rem', color: '#6ee7b7', marginTop: '0.25rem' }}>
                              Answer ({aq.correctOption}): {aq.explanation}
                            </div>
                          </div>
                        ))}
                      </div>
                    </div>
                  ))}
                  {data?.weakCodingTopics?.map((wc) => (
                    <div className="card" key={wc.problemId}>
                      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.4rem' }}>
                        <strong>{wc.title} ({wc.language} • {wc.topic})</strong>
                        <span className="badge badge-danger">Last Score: {wc.lastScore}/100</span>
                      </div>
                      <p style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>
                        <strong>Hint:</strong> {wc.solutionHint}
                      </p>
                    </div>
                  ))}
                </>
              )}
            </div>
          )}
        </>
      )}
    </div>
  );
}
