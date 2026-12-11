import React, { useEffect, useState } from 'react';
import { Rocket, CheckCircle2, Code2, Mic, Award, RotateCcw, History } from 'lucide-react';
import { api } from '../api/client';
import { useAuth } from '../context/AuthContext';

const STAGES = ['APTITUDE', 'CODING', 'TECHNICAL', 'HR', 'COMPLETED'];

export default function DriveSimulatorPage() {
  const { user } = useAuth();
  const [companies, setCompanies] = useState([]);
  const [selectedCompanyName, setSelectedCompanyName] = useState('TCS');
  const [roleTitle, setRoleTitle] = useState(user?.targetRole || 'Software Engineer');
  const [drive, setDrive] = useState(null);
  const [aptQuestions, setAptQuestions] = useState([]);
  const [aptAnswers, setAptAnswers] = useState({});
  const [language, setLanguage] = useState('JAVA');
  const [code, setCode] = useState('import java.util.*;\n\nclass Solution {\n    public static void main(String[] args) {\n        // Write your solution here\n    }\n}');
  const [techQuestion, setTechQuestion] = useState('');
  const [techAnswer, setTechAnswer] = useState('');
  const [hrQuestion, setHrQuestion] = useState('');
  const [hrAnswer, setHrAnswer] = useState('');
  const [history, setHistory] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const loadInitial = () => {
    api
      .getCompanyCatalog({ page: 0, size: 50 })
      .then((cat) => setCompanies(cat?.items || []))
      .catch(() => {});
    api
      .getDriveHistory()
      .then((list) => setHistory(list || []))
      .catch(() => {});
  };

  useEffect(() => {
    loadInitial();
  }, []);

  const handleStartDrive = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      const matched = companies.find((c) => c.companyName === selectedCompanyName);
      const res = await api.startPlacementDrive({
        companyId: matched?.id || null,
        companyName: selectedCompanyName,
        roleTitle: roleTitle.trim() || 'Software Engineer',
      });
      setDrive(res.drive);
      setAptQuestions(res.aptitudeQuestions || []);
      setAptAnswers({});
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleSubmitAptitude = async () => {
    if (!drive || aptQuestions.length === 0) return;
    setLoading(true);
    setError('');
    try {
      let correct = 0;
      aptQuestions.forEach((q) => {
        if (aptAnswers[q.id] === q.correctOption) correct += 1;
      });
      const updated = await api.submitDriveAptitude({
        driveId: drive.id,
        totalQuestions: aptQuestions.length,
        correctAnswers: correct,
      });
      setDrive(updated);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleSubmitCoding = async (e) => {
    e.preventDefault();
    if (!drive || code.trim().length < 5) return;
    setLoading(true);
    setError('');
    try {
      const res = await api.submitDriveCoding({
        driveId: drive.id,
        language,
        code,
      });
      setDrive(res.drive);
      setTechQuestion(res.nextQuestion || '');
      setTechAnswer('');
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleSubmitTechnical = async (e) => {
    e.preventDefault();
    if (!drive || !techAnswer.trim()) return;
    setLoading(true);
    setError('');
    try {
      const res = await api.submitDriveTechnical({
        driveId: drive.id,
        answer: techAnswer.trim(),
      });
      setDrive(res.drive);
      setHrQuestion(res.nextQuestion || '');
      setHrAnswer('');
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleSubmitHr = async (e) => {
    e.preventDefault();
    if (!drive || !hrAnswer.trim()) return;
    setLoading(true);
    setError('');
    try {
      const completed = await api.submitDriveHr({
        driveId: drive.id,
        answer: hrAnswer.trim(),
      });
      setDrive(completed);
      loadInitial();
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const resetDrive = () => {
    setDrive(null);
    setAptQuestions([]);
    setAptAnswers({});
    setTechQuestion('');
    setHrQuestion('');
    setError('');
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Full Placement Drive Simulator</h1>
          <p className="page-subtitle">
            Experience a complete 4-round company selection drive: Round 1 Aptitude, Round 2 Coding, Round 3 Technical Interview, and Round 4 HR Offer Verdict.
          </p>
        </div>
        {drive && (
          <button className="btn btn-secondary" onClick={resetDrive}>
            <RotateCcw size={15} /> Start Another Drive
          </button>
        )}
      </div>

      {error && (
        <div className="card" style={{ marginBottom: '1rem', borderColor: 'rgba(239,68,68,0.4)' }}>
          <span style={{ color: '#fca5a5', fontSize: '0.88rem' }}>{error}</span>
        </div>
      )}

      {!drive ? (
        <div className="grid grid-2">
          <form className="card" onSubmit={handleStartDrive}>
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.6rem', marginBottom: '0.75rem' }}>
              <Rocket size={20} color="#818cf8" />
              <h3 style={{ fontWeight: 700 }}>Configure Placement Drive</h3>
            </div>
            <p style={{ fontSize: '0.86rem', color: 'var(--text-muted)', marginBottom: '1rem' }}>
              Choose a company and target role to simulate its end-to-end hiring pipeline from screening test to final offer evaluation.
            </p>

            <div className="form-group">
              <label className="form-label">Select Company</label>
              <select value={selectedCompanyName} onChange={(e) => setSelectedCompanyName(e.target.value)}>
                {companies.length > 0 ? (
                  companies.map((c) => (
                    <option key={c.id} value={c.companyName}>
                      {c.companyName} ({c.category.replace('_', ' ')})
                    </option>
                  ))
                ) : (
                  <>
                    <option value="TCS">TCS</option>
                    <option value="INFOSYS">INFOSYS</option>
                    <option value="GOOGLE">GOOGLE</option>
                    <option value="AMAZON">AMAZON</option>
                  </>
                )}
              </select>
            </div>

            <div className="form-group">
              <label className="form-label">Target Job Role</label>
              <input value={roleTitle} onChange={(e) => setRoleTitle(e.target.value)} required />
            </div>

            <button type="submit" className="btn btn-primary" disabled={loading}>
              <Rocket size={16} /> {loading ? 'Preparing Drive...' : 'Start Full Placement Drive'}
            </button>
          </form>

          <div className="card">
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontWeight: 700, marginBottom: '0.85rem' }}>
              <History size={18} color="#34d399" /> Past Simulated Drives ({history.length})
            </div>
            {history.length === 0 ? (
              <p style={{ color: 'var(--text-muted)', fontSize: '0.88rem' }}>
                Complete a placement drive simulation to view your round-by-round scores and final verdict.
              </p>
            ) : (
              <div style={{ display: 'flex', flexDirection: 'column', gap: '0.6rem', maxHeight: 300, overflowY: 'auto' }}>
                {history.map((d) => (
                  <div key={d.id} style={{ padding: '0.75rem', borderRadius: 'var(--radius-sm)', background: 'var(--bg-input)', border: '1px solid var(--border)' }}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: '0.5rem' }}>
                      <strong>{d.companyName} • {d.roleTitle}</strong>
                      <span className={`badge ${d.verdict === 'OFFER_READY' ? 'badge-success' : d.verdict === 'SHORTLISTED' ? 'badge-primary' : 'badge-warning'}`}>
                        {d.verdict || d.currentStage}
                      </span>
                    </div>
                    <div style={{ fontSize: '0.8rem', color: 'var(--text-muted)', marginTop: '0.3rem' }}>
                      Apt: {d.aptitudeScore ?? '-'}% | Code: {d.codingScore ?? '-'}% | Tech: {d.technicalScore ?? '-'}% | HR: {d.hrScore ?? '-'}% | Overall: <strong>{d.overallScore ?? '-'}%</strong>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      ) : (
        <div>
          {/* Stage Progress Bar */}
          <div className="card" style={{ marginBottom: '1.15rem' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '0.65rem' }}>
              <div>
                <strong>{drive.companyName}</strong> • {drive.roleTitle}
              </div>
              <div style={{ display: 'flex', gap: '0.4rem', flexWrap: 'wrap' }}>
                {STAGES.map((st, idx) => (
                  <span key={st} className={`badge ${drive.currentStage === st ? 'badge-primary' : STAGES.indexOf(drive.currentStage) > idx ? 'badge-success' : 'badge-accent'}`}>
                    {idx + 1}. {st}
                  </span>
                ))}
              </div>
            </div>
          </div>

          {drive.currentStage === 'APTITUDE' && (
            <div className="card">
              <h3 style={{ fontWeight: 700, marginBottom: '0.85rem' }}>
                Round 1: Online Aptitude Screening ({aptQuestions.length} Questions)
              </h3>
              <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem', marginBottom: '1rem' }}>
                {aptQuestions.map((q, i) => (
                  <div key={q.id} style={{ padding: '0.85rem', borderRadius: 'var(--radius-sm)', background: 'var(--bg-input)', border: '1px solid var(--border)' }}>
                    <div style={{ fontWeight: 600, marginBottom: '0.55rem' }}>
                      Q{i + 1}. {q.questionText}
                    </div>
                    <div className="grid grid-2" style={{ gap: '0.45rem' }}>
                      {['A', 'B', 'C', 'D'].map((opt) => (
                        <button
                          key={opt}
                          type="button"
                          className={`btn ${aptAnswers[q.id] === opt ? 'btn-primary' : 'btn-secondary'}`}
                          style={{ justifyContent: 'flex-start', textAlign: 'left', fontSize: '0.84rem' }}
                          onClick={() => setAptAnswers((prev) => ({ ...prev, [q.id]: opt }))}
                        >
                          <strong>{opt}.</strong> {q[`option${opt}`]}
                        </button>
                      ))}
                    </div>
                  </div>
                ))}
              </div>
              <button className="btn btn-primary" onClick={handleSubmitAptitude} disabled={loading}>
                <CheckCircle2 size={15} /> {loading ? 'Submitting Round 1...' : 'Submit Round 1 & Proceed to Coding'}
              </button>
            </div>
          )}

          {drive.currentStage === 'CODING' && (
            <form className="card" onSubmit={handleSubmitCoding}>
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '0.65rem' }}>
                <Code2 size={18} color="#22d3ee" />
                <h3 style={{ fontWeight: 700 }}>Round 2: Coding Assessment</h3>
                <span className="badge badge-success">Round 1 Score: {drive.aptitudeScore}%</span>
              </div>
              <p style={{ padding: '0.85rem', borderRadius: 'var(--radius-sm)', background: 'var(--bg-input)', border: '1px solid var(--border)', marginBottom: '0.85rem' }}>
                {drive.codingPrompt}
              </p>
              <div className="form-group" style={{ maxWidth: 220 }}>
                <label className="form-label">Language</label>
                <select value={language} onChange={(e) => setLanguage(e.target.value)}>
                  <option value="JAVA">JAVA</option>
                  <option value="PYTHON">PYTHON</option>
                  <option value="SQL">SQL</option>
                </select>
              </div>
              <div className="form-group">
                <label className="form-label">Your Solution</label>
                <textarea rows={9} style={{ width: '100%', fontFamily: 'var(--font-mono)' }} value={code} onChange={(e) => setCode(e.target.value)} required />
              </div>
              <button type="submit" className="btn btn-primary" disabled={loading}>
                {loading ? 'AI Reviewing Code...' : 'Submit Round 2 & Enter Technical Interview'}
              </button>
            </form>
          )}

          {drive.currentStage === 'TECHNICAL' && (
            <form className="card" onSubmit={handleSubmitTechnical}>
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '0.65rem', flexWrap: 'wrap' }}>
                <Mic size={18} color="#34d399" />
                <h3 style={{ fontWeight: 700 }}>Round 3: AI Technical Interview</h3>
                <span className="badge badge-success">Coding Score: {drive.codingScore}/100</span>
              </div>
              {drive.codingFeedback && (
                <div style={{ padding: '0.75rem', borderRadius: 'var(--radius-sm)', background: 'var(--bg-input)', border: '1px solid var(--border)', marginBottom: '0.85rem', fontSize: '0.84rem', color: 'var(--text-muted)' }}>
                  <strong>Round 2 Coding Feedback:</strong> {drive.codingFeedback}
                </div>
              )}
              <div className="chat-box" style={{ marginBottom: '0.85rem' }}>
                <div className="chat-msg ai">{techQuestion || drive.technicalTranscript}</div>
              </div>
              <div className="form-group">
                <label className="form-label">Your Technical Response</label>
                <textarea rows={4} style={{ width: '100%' }} value={techAnswer} onChange={(e) => setTechAnswer(e.target.value)} required placeholder="Explain your approach, concepts, and edge cases clearly..." />
              </div>
              <button type="submit" className="btn btn-primary" disabled={loading}>
                {loading ? 'Evaluating Technical Round...' : 'Submit Answer & Proceed to HR Round'}
              </button>
            </form>
          )}

          {drive.currentStage === 'HR' && (
            <form className="card" onSubmit={handleSubmitHr}>
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '0.65rem', flexWrap: 'wrap' }}>
                <Award size={18} color="#fbbf24" />
                <h3 style={{ fontWeight: 700 }}>Round 4: HR Behavioral Interview</h3>
                <span className="badge badge-success">Technical Score: {drive.technicalScore}/100</span>
              </div>
              {drive.technicalFeedback && (
                <div style={{ padding: '0.75rem', borderRadius: 'var(--radius-sm)', background: 'var(--bg-input)', border: '1px solid var(--border)', marginBottom: '0.85rem', fontSize: '0.84rem', color: 'var(--text-muted)' }}>
                  <strong>Round 3 Technical Feedback:</strong> {drive.technicalFeedback}
                </div>
              )}
              <div className="chat-box" style={{ marginBottom: '0.85rem' }}>
                <div className="chat-msg ai">{hrQuestion || drive.hrTranscript}</div>
              </div>
              <div className="form-group">
                <label className="form-label">Your HR Response</label>
                <textarea rows={4} style={{ width: '100%' }} value={hrAnswer} onChange={(e) => setHrAnswer(e.target.value)} required placeholder="Share your experience, motivation, and role fit..." />
              </div>
              <button type="submit" className="btn btn-primary" disabled={loading}>
                {loading ? 'Generating Final Verdict...' : 'Submit HR Round & View Final Offer Verdict'}
              </button>
            </form>
          )}

          {drive.currentStage === 'COMPLETED' && (
            <div className="card">
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '0.75rem', marginBottom: '1rem' }}>
                <div>
                  <h3 style={{ fontSize: '1.2rem', fontWeight: 800 }}>
                    Drive Complete: {drive.companyName} ({drive.verdict})
                  </h3>
                  <p style={{ color: 'var(--text-muted)', fontSize: '0.88rem' }}>
                    Overall Weighted Score: <strong>{drive.overallScore}%</strong> (+35 pts awarded)
                  </p>
                </div>
                <span className={`badge ${drive.verdict === 'OFFER_READY' ? 'badge-success' : drive.verdict === 'SHORTLISTED' ? 'badge-primary' : 'badge-warning'}`}>
                  {drive.verdict}
                </span>
              </div>

              <div className="grid grid-4" style={{ marginBottom: '1rem' }}>
                <div className="card" style={{ background: 'var(--bg-input)' }}>
                  <div className="stat-label">Round 1 Aptitude</div>
                  <div className="stat-value" style={{ fontSize: '1.3rem' }}>{drive.aptitudeScore}%</div>
                </div>
                <div className="card" style={{ background: 'var(--bg-input)' }}>
                  <div className="stat-label">Round 2 Coding</div>
                  <div className="stat-value" style={{ fontSize: '1.3rem' }}>{drive.codingScore}/100</div>
                </div>
                <div className="card" style={{ background: 'var(--bg-input)' }}>
                  <div className="stat-label">Round 3 Technical</div>
                  <div className="stat-value" style={{ fontSize: '1.3rem' }}>{drive.technicalScore}/100</div>
                </div>
                <div className="card" style={{ background: 'var(--bg-input)' }}>
                  <div className="stat-label">Round 4 HR</div>
                  <div className="stat-value" style={{ fontSize: '1.3rem' }}>{drive.hrScore}/100</div>
                </div>
              </div>

              <div style={{ display: 'flex', flexDirection: 'column', gap: '0.65rem', fontSize: '0.86rem', color: 'var(--text-muted)' }}>
                {drive.codingFeedback && <div><strong>Coding Review:</strong> {drive.codingFeedback}</div>}
                {drive.technicalFeedback && <div><strong>Technical Feedback:</strong> {drive.technicalFeedback}</div>}
                {drive.hrFeedback && <div><strong>HR Feedback:</strong> {drive.hrFeedback}</div>}
              </div>
            </div>
          )}
        </div>
      )}
    </div>
  );
}
