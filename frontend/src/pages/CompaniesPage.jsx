import React, { useCallback, useEffect, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import {
  Building2,
  ExternalLink,
  Star,
  Bookmark,
  CheckCircle2,
  Circle,
  Search,
  Mic,
  ArrowLeft,
  Calendar,
  Eye,
  EyeOff,
  Plus,
  Trash2,
  ChevronLeft,
  ChevronRight,
  Lightbulb,
  BookOpen,
  Briefcase,
  ShieldCheck,
} from 'lucide-react';
import { api } from '../api/client';

const CATEGORY_TABS = [
  { key: 'ALL', label: 'All Companies' },
  { key: 'PRODUCT_BASED', label: 'Product-Based Top 100' },
  { key: 'SERVICE_BASED', label: 'Service-Based Top 100' },
  { key: 'STARTUPS', label: 'Startups Top 100' },
  { key: 'TARGETS', label: 'My Target Companies' },
  { key: 'SAVED', label: 'Saved Questions' },
];

const QUESTION_TYPES = [
  { key: 'ALL', label: 'All Sections' },
  { key: 'PREVIOUS_INTERVIEW', label: '1. Previous Interview' },
  { key: 'TECHNICAL', label: '2. Technical' },
  { key: 'CODING', label: '3. Coding (Java/Python/SQL)' },
  { key: 'APTITUDE', label: '4. Aptitude' },
  { key: 'HR', label: '5. HR Interview' },
];

const CODING_LANGS = [
  { key: 'javaSolution', label: 'Java' },
  { key: 'pythonSolution', label: 'Python' },
  { key: 'sqlSolution', label: 'SQL' },
];

function SourceBadge({ sourceType }) {
  if (sourceType === 'COMMUNITY_REPORTED') {
    return <span className="badge badge-warning">Community-Reported</span>;
  }
  if (sourceType === 'STUDY_PRACTICE') {
    return <span className="badge badge-primary">Study Practice Bank</span>;
  }
  if (sourceType === 'VERIFIED') {
    return <span className="badge badge-success">Verified</span>;
  }
  return <span className="badge badge-success">Admin-Verified</span>;
}

function FormattedMultiline({ text, fallback }) {
  const content = (text || fallback || '').trim();
  if (!content) return null;
  const lines = content.split(/\r?\n/).map((l) => l.trim()).filter(Boolean);
  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '0.4rem', fontSize: '0.86rem', color: 'var(--text-muted)' }}>
      {lines.map((line, idx) => (
        <div key={idx} style={{ padding: '0.45rem 0.65rem', borderRadius: 'var(--radius-sm)', background: 'var(--bg-input)', border: '1px solid var(--border)' }}>
          {line}
        </div>
      ))}
    </div>
  );
}

function CodingSolutionsTabs({ question, activeLang, onSelectLang }) {
  const available = CODING_LANGS.filter((l) => Boolean(question[l.key]));
  if (available.length === 0) return null;
  const currentKey = available.some((l) => l.key === activeLang) ? activeLang : available[0].key;
  const currentCode = question[currentKey] || '';
  return (
    <div style={{ marginTop: '0.65rem' }}>
      <div style={{ display: 'flex', gap: '0.4rem', marginBottom: '0.45rem', flexWrap: 'wrap', alignItems: 'center' }}>
        <strong style={{ fontSize: '0.82rem', color: '#93c5fd', marginRight: '0.35rem' }}>Multi-Language Solutions:</strong>
        {available.map((lang) => (
          <button
            key={lang.key}
            type="button"
            className={`tab-btn ${currentKey === lang.key ? 'active' : ''}`}
            style={{ padding: '0.25rem 0.65rem', fontSize: '0.78rem' }}
            onClick={() => onSelectLang(lang.key)}
          >
            {lang.label}
          </button>
        ))}
      </div>
      <pre
        style={{
          margin: 0,
          padding: '0.75rem',
          borderRadius: 'var(--radius-sm)',
          background: '#0b1020',
          border: '1px solid var(--border)',
          color: '#e2e8f0',
          fontSize: '0.8rem',
          overflowX: 'auto',
          whiteSpace: 'pre-wrap',
          lineHeight: 1.5,
        }}
      >
        <code>{currentCode}</code>
      </pre>
    </div>
  );
}

function CompanyLogo({ company }) {
  const [imgError, setImgError] = useState(false);
  const initials = (company.companyName || 'CO').slice(0, 2).toUpperCase();

  if (!company.logoUrl || imgError) {
    return (
      <div
        className="stat-icon"
        style={{
          background: 'linear-gradient(135deg, var(--primary-soft), var(--accent-soft))',
          color: '#c7d2fe',
          fontWeight: 800,
          fontSize: '0.88rem',
        }}
      >
        {initials}
      </div>
    );
  }

  return (
    <img
      src={company.logoUrl}
      alt={company.companyName}
      onError={() => setImgError(true)}
      style={{
        width: 42,
        height: 42,
        borderRadius: 10,
        objectFit: 'contain',
        background: '#fff',
        padding: 4,
        flexShrink: 0,
      }}
    />
  );
}

function formatCategoryLabel(cat) {
  if (cat === 'PRODUCT_BASED') return 'Product-Based';
  if (cat === 'STARTUPS') return 'Startup';
  return 'Service-Based';
}

export default function CompaniesPage() {
  const [searchParams] = useSearchParams();
  const [activeTab, setActiveTab] = useState('ALL');
  const [search, setSearch] = useState('');
  const [difficulty, setDifficulty] = useState('ALL');
  const [page, setPage] = useState(0);
  const [catalog, setCatalog] = useState(null);
  const [savedQuestions, setSavedQuestions] = useState([]);
  const [selectedDetail, setSelectedDetail] = useState(null);
  const [questionFilter, setQuestionFilter] = useState('ALL');
  const [revealedIds, setRevealedIds] = useState({});
  const [codingLangByQ, setCodingLangByQ] = useState({});
  const [newTaskTitle, setNewTaskTitle] = useState('');
  const [newTaskFrequency, setNewTaskFrequency] = useState('DAILY');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const loadCatalog = useCallback(() => {
    setLoading(true);
    setError('');
    if (activeTab === 'SAVED') {
      api
        .getSavedQuestions()
        .then((list) => setSavedQuestions(list || []))
        .catch((err) => setError(err.message))
        .finally(() => setLoading(false));
      return;
    }

    const targetsOnly = activeTab === 'TARGETS';
    const category = targetsOnly ? 'ALL' : activeTab;

    api
      .getCompanyCatalog({
        category,
        search,
        difficulty,
        targetsOnly,
        page,
        size: 24,
      })
      .then(setCatalog)
      .catch((err) => setError(err.message))
      .finally(() => setLoading(false));
  }, [activeTab, search, difficulty, page]);

  useEffect(() => {
    loadCatalog();
  }, [loadCatalog]);

  useEffect(() => {
    const openId = searchParams.get('open');
    if (openId) {
      openCompany(openId);
    }
  }, [searchParams]);

  const openCompany = async (id) => {
    setError('');
    setQuestionFilter('ALL');
    setRevealedIds({});
    try {
      const detail = await api.getCompanyDetail(id);
      setSelectedDetail(detail);
    } catch (err) {
      setError(err.message);
    }
  };

  const handleToggleTarget = async (companyId, e) => {
    if (e) e.stopPropagation();
    try {
      const res = await api.toggleTargetCompany(companyId);
      if (selectedDetail && selectedDetail.company.id === companyId) {
        setSelectedDetail((prev) => ({ ...prev, isTarget: res.isTarget }));
      }
      loadCatalog();
    } catch (err) {
      setError(err.message);
    }
  };

  const handleSaveQuestion = async (questionId) => {
    try {
      const res = await api.toggleSaveQuestion(questionId);
      if (selectedDetail) {
        setSelectedDetail((prev) => ({
          ...prev,
          questions: prev.questions.map((q) => (q.id === questionId ? { ...q, saved: res.saved } : q)),
        }));
      }
      if (activeTab === 'SAVED') {
        loadCatalog();
      }
    } catch (err) {
      setError(err.message);
    }
  };

  const handlePracticeQuestion = async (questionId) => {
    try {
      const res = await api.markCompanyQuestionPracticed(questionId);
      if (selectedDetail) {
        setSelectedDetail((prev) => {
          const nextQuestions = prev.questions.map((q) =>
            q.id === questionId ? { ...q, practiced: res.practiced } : q
          );
          const practicedCount = nextQuestions.filter((q) => q.practiced).length;
          return { ...prev, questions: nextQuestions, practicedCount };
        });
      }
    } catch (err) {
      setError(err.message);
    }
  };

  const handleAddCompanyTask = async (e) => {
    e.preventDefault();
    if (!selectedDetail || newTaskTitle.trim().length < 2) return;
    try {
      const created = await api.createCompanyTask(selectedDetail.company.id, newTaskTitle.trim(), newTaskFrequency);
      setSelectedDetail((prev) => ({ ...prev, tasks: [created, ...(prev.tasks || [])] }));
      setNewTaskTitle('');
    } catch (err) {
      setError(err.message);
    }
  };

  const handleToggleCompanyAdminTask = async (taskId) => {
    try {
      const res = await api.toggleAssignedTask(taskId);
      setSelectedDetail((prev) => ({
        ...prev,
        adminTasks: (prev.adminTasks || []).map((t) =>
          t.id === taskId ? { ...t, completed: res.completed } : t
        ),
      }));
    } catch (err) {
      setError(err.message);
    }
  };

  const handleToggleCompanyTask = async (taskId) => {
    try {
      const updated = await api.toggleCompanyTask(taskId);
      setSelectedDetail((prev) => ({
        ...prev,
        tasks: prev.tasks.map((t) => (t.id === taskId ? updated : t)),
      }));
    } catch (err) {
      setError(err.message);
    }
  };

  const handleDeleteCompanyTask = async (taskId) => {
    try {
      await api.deleteCompanyTask(taskId);
      setSelectedDetail((prev) => ({
        ...prev,
        tasks: prev.tasks.filter((t) => t.id !== taskId),
      }));
    } catch (err) {
      setError(err.message);
    }
  };

  // --- Company Detail View ---
  if (selectedDetail) {
    const c = selectedDetail.company;
    const allQuestions = selectedDetail.questions || [];
    const isPreviousInterview = (q) =>
      q.questionType === 'PREVIOUS_INTERVIEW' || Boolean(q.interviewDate);
    const filteredQuestions = allQuestions.filter((q) => {
      if (questionFilter === 'ALL') return true;
      if (questionFilter === 'PREVIOUS_INTERVIEW') return isPreviousInterview(q);
      return q.questionType === questionFilter;
    });
    const previousCount = allQuestions.filter(isPreviousInterview).length;
    const savedInCompanyCount = allQuestions.filter((q) => q.saved).length;
    const progressPct =
      selectedDetail.totalQuestions > 0
        ? Math.round((selectedDetail.practicedCount / selectedDetail.totalQuestions) * 100)
        : 0;

    return (
      <div>
        <div className="page-header">
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.85rem', flexWrap: 'wrap' }}>
            <button className="btn btn-secondary" onClick={() => setSelectedDetail(null)}>
              <ArrowLeft size={16} /> Back to 300 Companies
            </button>
            <CompanyLogo company={c} />
            <div>
              <h1 className="page-title">{c.companyName}</h1>
              <div style={{ display: 'flex', gap: '0.4rem', flexWrap: 'wrap', marginTop: '0.25rem' }}>
                <span className="badge badge-primary">{formatCategoryLabel(c.category)}</span>
                <span className="badge badge-warning">{c.difficultyLevel || 'MEDIUM'}</span>
                <span className="badge badge-accent">{c.interviewRounds || '3 Rounds'}</span>
              </div>
            </div>
          </div>

          <div style={{ display: 'flex', gap: '0.55rem', flexWrap: 'wrap' }}>
            <button
              className={`btn ${selectedDetail.isTarget ? 'btn-success' : 'btn-secondary'}`}
              onClick={() => handleToggleTarget(c.id)}
            >
              <Star size={15} fill={selectedDetail.isTarget ? 'currentColor' : 'none'} />
              {selectedDetail.isTarget ? 'Targeted' : 'Select Target'}
            </button>
            <Link to={`/interview?company=${encodeURIComponent(c.companyName)}`} className="btn btn-primary">
              <Mic size={15} /> AI Mock Interview
            </Link>
          </div>
        </div>

        {error && (
          <div className="card" style={{ marginBottom: '1rem', borderColor: 'rgba(239,68,68,0.4)' }}>
            <span style={{ color: '#fca5a5', fontSize: '0.88rem' }}>{error}</span>
          </div>
        )}

        {/* Overview, Verified Links & Question Completion Progress */}
        <div className="card" style={{ marginBottom: '1.15rem' }}>
          <p style={{ color: 'var(--text-muted)', marginBottom: '0.85rem' }}>{c.description}</p>
          <div style={{ display: 'flex', gap: '0.75rem', flexWrap: 'wrap', marginBottom: '1rem' }}>
            {c.officialWebsite && (
              <a href={c.officialWebsite} target="_blank" rel="noreferrer" className="btn btn-secondary">
                Official Website <ExternalLink size={14} />
              </a>
            )}
            {c.careersPageUrl && (
              <a href={c.careersPageUrl} target="_blank" rel="noreferrer" className="btn btn-primary">
                Official Careers Page <ExternalLink size={14} />
              </a>
            )}
          </div>
          <div>
            <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.84rem', marginBottom: '0.35rem', flexWrap: 'wrap', gap: '0.5rem' }}>
              <span>10. Question Completion &amp; Saved Tracker</span>
              <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap' }}>
                <span className="badge badge-success">
                  Completed: {selectedDetail.practicedCount}/{selectedDetail.totalQuestions} ({progressPct}%)
                </span>
                <span className="badge badge-warning">Saved: {savedInCompanyCount}</span>
                <span className="badge badge-primary">Previous Interview Logged: {previousCount}</span>
              </div>
            </div>
            <div className="progress-track">
              <div className="progress-fill" style={{ width: `${progressPct}%` }} />
            </div>
          </div>
        </div>

        {/* 6. Job Descriptions & Eligibility + Tips */}
        <div className="grid grid-2" style={{ marginBottom: '1.15rem' }}>
          <div className="card">
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.45rem', fontWeight: 700, marginBottom: '0.5rem' }}>
              <Briefcase size={16} color="#22d3ee" /> 6A. Fresher Job Roles &amp; Job Description
            </div>
            <p style={{ fontSize: '0.88rem', marginBottom: '0.45rem' }}>
              <strong>Fresher Roles:</strong> <span style={{ color: 'var(--text-muted)' }}>{c.fresherRoles}</span>
            </p>
            <p style={{ fontSize: '0.86rem', color: 'var(--text-muted)' }}>{c.jobDescription}</p>
          </div>

          <div className="card">
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.45rem', fontWeight: 700, marginBottom: '0.5rem' }}>
              <BookOpen size={16} color="#818cf8" /> 6B. Eligibility Criteria &amp; Required Skills
            </div>
            <p style={{ fontSize: '0.88rem', marginBottom: '0.45rem' }}>
              <strong>Required Skills:</strong> <span style={{ color: 'var(--text-muted)' }}>{c.requiredSkills || c.keyTopics}</span>
            </p>
            <p style={{ fontSize: '0.86rem', color: 'var(--text-muted)', marginBottom: '0.45rem' }}>
              <strong>Eligibility:</strong> {c.eligibilityCriteria}
            </p>
            <p style={{ fontSize: '0.84rem', color: '#fde68a' }}>
              <strong>Prep Tips:</strong> {c.tips}
            </p>
          </div>
        </div>

        {/* 7. Detailed Interview Rounds & 8. Company-Specific Preparation Roadmap */}
        <div className="grid grid-2" style={{ marginBottom: '1.15rem' }}>
          <div className="card">
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.45rem', fontWeight: 700, marginBottom: '0.55rem' }}>
              <ShieldCheck size={16} color="#34d399" /> 7. Interview Rounds &amp; Detailed Explanations
            </div>
            <p style={{ fontSize: '0.84rem', color: 'var(--text-dim)', marginBottom: '0.5rem' }}>
              <strong>Overview:</strong> {c.selectionProcess || c.examPattern}
            </p>
            <FormattedMultiline
              text={c.interviewRoundsDetailed}
              fallback={`${c.interviewRounds || 'Multi-stage hiring process'}\n${c.examPattern || ''}`}
            />
          </div>

          <div className="card">
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.45rem', fontWeight: 700, marginBottom: '0.55rem' }}>
              <Lightbulb size={16} color="#fbbf24" /> 8. {c.companyName} Preparation Roadmap
            </div>
            <FormattedMultiline
              text={c.preparationRoadmap}
              fallback={`Step 1: Master ${c.keyTopics || c.requiredSkills}\nStep 2: Solve company-style Coding, Aptitude & Technical questions\nStep 3: Complete Mock Interview & HR STAR stories`}
            />
          </div>
        </div>

        {/* 9. Daily and Weekly Preparation Tasks (Admin Assigned + Student Personal) */}
        <div className="card" style={{ marginBottom: '1.25rem' }}>
          <h3 style={{ fontSize: '1rem', fontWeight: 700, marginBottom: '0.65rem' }}>
            9. Daily &amp; Weekly {c.companyName} Preparation Tasks
          </h3>

          {selectedDetail.adminTasks?.length > 0 && (
            <div style={{ marginBottom: '1rem' }}>
              <div style={{ fontSize: '0.8rem', fontWeight: 600, color: '#93c5fd', marginBottom: '0.45rem' }}>
                Admin-Assigned {c.companyName} Plan
              </div>
              <div style={{ display: 'flex', flexDirection: 'column', gap: '0.45rem' }}>
                {selectedDetail.adminTasks.map((t) => (
                  <div
                    key={`admin-${t.id}`}
                    onClick={() => handleToggleCompanyAdminTask(t.id)}
                    style={{
                      display: 'flex',
                      justifyContent: 'space-between',
                      alignItems: 'center',
                      gap: '0.75rem',
                      padding: '0.6rem 0.85rem',
                      borderRadius: 'var(--radius-sm)',
                      background: 'var(--bg-input)',
                      border: '1px solid var(--border)',
                      cursor: 'pointer',
                    }}
                  >
                    <div style={{ display: 'flex', alignItems: 'center', gap: '0.65rem', flex: 1 }}>
                      {t.completed ? <CheckCircle2 size={18} color="#10b981" /> : <Circle size={18} color="#64748b" />}
                      <div>
                        <div style={{ textDecoration: t.completed ? 'line-through' : 'none', fontSize: '0.88rem', fontWeight: 600 }}>
                          {t.title}
                        </div>
                        {t.description && (
                          <div style={{ fontSize: '0.78rem', color: 'var(--text-dim)' }}>{t.description}</div>
                        )}
                      </div>
                    </div>
                    <div style={{ display: 'flex', gap: '0.35rem', alignItems: 'center', flexShrink: 0 }}>
                      <span className={`badge ${t.frequency === 'WEEKLY' ? 'badge-accent' : 'badge-primary'}`}>
                        {t.frequency || 'DAILY'}
                      </span>
                      <span className="badge badge-success">+{t.points || 20} pts</span>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}

          <div style={{ fontSize: '0.8rem', fontWeight: 600, color: 'var(--text-muted)', marginBottom: '0.45rem' }}>
            My Personal {c.companyName} Checklist
          </div>
          <form onSubmit={handleAddCompanyTask} style={{ display: 'flex', gap: '0.65rem', marginBottom: '0.85rem', flexWrap: 'wrap' }}>
            <input
              style={{ flex: 1, minWidth: 220 }}
              placeholder={`Add personal prep task for ${c.companyName}...`}
              value={newTaskTitle}
              onChange={(e) => setNewTaskTitle(e.target.value)}
              required
            />
            <select value={newTaskFrequency} onChange={(e) => setNewTaskFrequency(e.target.value)}>
              <option value="DAILY">DAILY</option>
              <option value="WEEKLY">WEEKLY</option>
            </select>
            <button type="submit" className="btn btn-primary">
              <Plus size={15} /> Add Task (+15 pts)
            </button>
          </form>

          {!selectedDetail.tasks?.length ? (
            <p style={{ color: 'var(--text-muted)', fontSize: '0.86rem' }}>
              No personal prep tasks added for {c.companyName} yet.
            </p>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
              {selectedDetail.tasks.map((t) => (
                <div
                  key={t.id}
                  style={{
                    display: 'flex',
                    justifyContent: 'space-between',
                    alignItems: 'center',
                    padding: '0.6rem 0.85rem',
                    borderRadius: 'var(--radius-sm)',
                    background: 'var(--bg-input)',
                    border: '1px solid var(--border)',
                  }}
                >
                  <div
                    onClick={() => handleToggleCompanyTask(t.id)}
                    style={{ display: 'flex', alignItems: 'center', gap: '0.65rem', cursor: 'pointer', flex: 1 }}
                  >
                    {t.completed ? <CheckCircle2 size={18} color="#10b981" /> : <Circle size={18} color="#64748b" />}
                    <span style={{ textDecoration: t.completed ? 'line-through' : 'none', fontSize: '0.88rem' }}>
                      {t.title}
                    </span>
                    <span className={`badge ${t.frequency === 'WEEKLY' ? 'badge-accent' : 'badge-primary'}`}>
                      {t.frequency || 'DAILY'}
                    </span>
                  </div>
                  <button
                    className="btn btn-danger"
                    style={{ padding: '0.3rem 0.55rem' }}
                    onClick={() => handleDeleteCompanyTask(t.id)}
                  >
                    <Trash2 size={14} />
                  </button>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* 1-5 & 10. Company Questions Bank with Multi-Language Coding Solutions */}
        <div className="card">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '0.75rem', marginBottom: '1rem' }}>
            <h3 style={{ fontSize: '1.05rem', fontWeight: 700 }}>
              1–5. Company Questions &amp; Multi-Language Solutions ({filteredQuestions.length})
            </h3>
            <div className="tabs" style={{ marginBottom: 0 }}>
              {QUESTION_TYPES.map((qt) => (
                <button
                  key={qt.key}
                  className={`tab-btn ${questionFilter === qt.key ? 'active' : ''}`}
                  onClick={() => setQuestionFilter(qt.key)}
                >
                  {qt.label}
                </button>
              ))}
            </div>
          </div>

          {filteredQuestions.length === 0 ? (
            <div style={{ padding: '0.9rem', borderRadius: 'var(--radius-sm)', background: 'var(--bg-input)', border: '1px solid var(--border)' }}>
              <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', margin: 0 }}>
                {questionFilter === 'PREVIOUS_INTERVIEW'
                  ? 'No verified or community-reported previous interview questions with recorded interview dates have been added for this company yet. PrepMate AI never fabricates previous interview dates — check back once Placement Admin logs dated drive questions, or practice Study Practice Bank questions under Technical, Coding, Aptitude, and HR tabs.'
                  : 'No questions added for this category yet. Ask your Placement Admin to add questions for this section.'}
              </p>
            </div>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.85rem' }}>
              {filteredQuestions.map((q) => {
                const isRevealed = Boolean(revealedIds[q.id]);
                const hasLangSolutions = Boolean(q.javaSolution || q.pythonSolution || q.sqlSolution);
                return (
                  <div
                    key={q.id}
                    style={{
                      padding: '1rem',
                      borderRadius: 'var(--radius-sm)',
                      background: 'var(--bg-input)',
                      border: '1px solid var(--border)',
                    }}
                  >
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: '0.65rem', flexWrap: 'wrap', marginBottom: '0.6rem' }}>
                      <div style={{ display: 'flex', gap: '0.4rem', flexWrap: 'wrap', alignItems: 'center' }}>
                        <span className="badge badge-primary">{q.questionType}</span>
                        <span className="badge badge-accent">{q.difficulty}</span>
                        <SourceBadge sourceType={q.sourceType} />
                        <span style={{ fontSize: '0.76rem', color: 'var(--text-dim)', display: 'inline-flex', alignItems: 'center', gap: '0.25rem' }}>
                          <Calendar size={12} />
                          {q.interviewDate ? `Interview Date: ${q.interviewDate}` : 'Study Practice (No fabricated date)'}
                        </span>
                      </div>

                      <div style={{ display: 'flex', gap: '0.45rem' }}>
                        <button
                          className="btn btn-secondary"
                          style={{ padding: '0.32rem 0.6rem', fontSize: '0.78rem', color: q.saved ? '#fbbf24' : 'var(--text)' }}
                          onClick={() => handleSaveQuestion(q.id)}
                        >
                          <Bookmark size={13} fill={q.saved ? 'currentColor' : 'none'} />
                          {q.saved ? 'Saved' : 'Save'}
                        </button>
                        <button
                          className={`btn ${q.practiced ? 'btn-success' : 'btn-secondary'}`}
                          style={{ padding: '0.32rem 0.6rem', fontSize: '0.78rem' }}
                          onClick={() => handlePracticeQuestion(q.id)}
                        >
                          <CheckCircle2 size={13} />
                          {q.practiced ? 'Completed' : 'Mark Completed'}
                        </button>
                      </div>
                    </div>

                    <p style={{ fontWeight: 600, marginBottom: '0.65rem' }}>{q.questionText}</p>
                    {q.sourceLabel && (
                      <div style={{ fontSize: '0.75rem', color: 'var(--text-dim)', marginBottom: '0.6rem' }}>
                        Source: {q.sourceLabel}
                      </div>
                    )}

                    <button
                      type="button"
                      className="btn btn-secondary"
                      style={{ padding: '0.35rem 0.7rem', fontSize: '0.8rem' }}
                      onClick={() => setRevealedIds((prev) => ({ ...prev, [q.id]: !prev[q.id] }))}
                    >
                      {isRevealed ? <EyeOff size={14} /> : <Eye size={14} />}
                      {isRevealed
                        ? 'Hide Answer & Solutions'
                        : hasLangSolutions
                          ? 'Reveal Answer & Java / Python / SQL Solutions'
                          : 'Reveal Answer & Explanation'}
                    </button>

                    {isRevealed && (
                      <div style={{ marginTop: '0.75rem', paddingTop: '0.75rem', borderTop: '1px solid var(--border)', fontSize: '0.88rem' }}>
                        <p style={{ marginBottom: '0.4rem' }}>
                          <strong style={{ color: '#6ee7b7' }}>Answer / Approach:</strong> {q.answerText}
                        </p>
                        {q.explanation && (
                          <p style={{ color: 'var(--text-muted)', marginBottom: '0.4rem' }}>
                            <strong style={{ color: '#a5b4fc' }}>Explanation:</strong> {q.explanation}
                          </p>
                        )}
                        <CodingSolutionsTabs
                          question={q}
                          activeLang={codingLangByQ[q.id] || 'javaSolution'}
                          onSelectLang={(langKey) => setCodingLangByQ((prev) => ({ ...prev, [q.id]: langKey }))}
                        />
                      </div>
                    )}
                  </div>
                );
              })}
            </div>
          )}
        </div>
      </div>
    );
  }

  // --- Main Catalog View ---
  const counts = catalog?.categoryCounts || {};
  const targetSet = new Set(catalog?.targetCompanyIds || []);

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Company-Wise Placement Preparation (Top 300)</h1>
          <p className="page-subtitle">
            Explore 100 Product-Based, 100 Service-Based, and 100 Startups with official careers links, skills, and interview prep.
          </p>
        </div>
        <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap' }}>
          <span className="badge badge-primary">Targets: {targetSet.size}</span>
          <span className="badge badge-success">Practiced: {catalog?.practicedQuestionsCount ?? 0}</span>
          <span className="badge badge-warning">Saved: {catalog?.savedQuestionsCount ?? 0}</span>
        </div>
      </div>

      <div className="tabs">
        {CATEGORY_TABS.map((tab) => {
          const count =
            tab.key === 'ALL' || tab.key === 'PRODUCT_BASED' || tab.key === 'SERVICE_BASED' || tab.key === 'STARTUPS'
              ? counts[tab.key]
              : tab.key === 'TARGETS'
                ? targetSet.size
                : catalog?.savedQuestionsCount;
          return (
            <button
              key={tab.key}
              className={`tab-btn ${activeTab === tab.key ? 'active' : ''}`}
              onClick={() => {
                setActiveTab(tab.key);
                setPage(0);
              }}
            >
              {tab.label} {count != null ? `(${count})` : ''}
            </button>
          );
        })}
      </div>

      {activeTab !== 'SAVED' && (
        <div className="card" style={{ marginBottom: '1.15rem', padding: '0.9rem' }}>
          <div style={{ display: 'flex', gap: '0.75rem', flexWrap: 'wrap', alignItems: 'center' }}>
            <div style={{ position: 'relative', flex: 1, minWidth: 220 }}>
              <Search size={15} style={{ position: 'absolute', left: 11, top: 12, color: 'var(--text-dim)' }} />
              <input
                style={{ width: '100%', paddingLeft: '2.1rem' }}
                placeholder="Search company name, role, or skill (e.g., Google, TCS, Razorpay, Java, SQL)..."
                value={search}
                onChange={(e) => {
                  setSearch(e.target.value);
                  setPage(0);
                }}
              />
            </div>
            <select
              value={difficulty}
              onChange={(e) => {
                setDifficulty(e.target.value);
                setPage(0);
              }}
            >
              <option value="ALL">All Difficulties</option>
              <option value="EASY">Easy</option>
              <option value="MEDIUM">Medium</option>
              <option value="HARD">Hard</option>
            </select>
          </div>
        </div>
      )}

      {error && (
        <div className="card" style={{ marginBottom: '1rem', borderColor: 'rgba(239,68,68,0.4)' }}>
          <span style={{ color: '#fca5a5', fontSize: '0.88rem' }}>{error}</span>
        </div>
      )}

      {loading ? (
        <div className="card">Loading companies...</div>
      ) : activeTab === 'SAVED' ? (
        savedQuestions.length === 0 ? (
          <div className="card">No saved questions yet. Open any company and click Save on questions you want to revise.</div>
        ) : (
          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.85rem' }}>
            {savedQuestions.map((q) => (
              <div className="card" key={q.id}>
                <div style={{ display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: '0.5rem', marginBottom: '0.5rem' }}>
                  <div style={{ display: 'flex', gap: '0.4rem', flexWrap: 'wrap' }}>
                    <span className="badge badge-primary">{q.companyName}</span>
                    <span className="badge badge-accent">{q.questionType}</span>
                    <SourceBadge sourceType={q.sourceType} />
                    {q.interviewDate && <span className="badge badge-warning">{q.interviewDate}</span>}
                  </div>
                  <button className="btn btn-secondary" style={{ padding: '0.3rem 0.6rem', fontSize: '0.78rem' }} onClick={() => handleSaveQuestion(q.id)}>
                    Remove
                  </button>
                </div>
                <p style={{ fontWeight: 600, marginBottom: '0.4rem' }}>{q.questionText}</p>
                <p style={{ fontSize: '0.86rem', color: 'var(--text-muted)' }}>
                  <strong style={{ color: '#6ee7b7' }}>Answer:</strong> {q.answerText}
                </p>
                <CodingSolutionsTabs
                  question={q}
                  activeLang={codingLangByQ[`saved-${q.id}`] || 'javaSolution'}
                  onSelectLang={(langKey) => setCodingLangByQ((prev) => ({ ...prev, [`saved-${q.id}`]: langKey }))}
                />
              </div>
            ))}
          </div>
        )
      ) : !catalog?.items?.length ? (
        <div className="card">No matching companies found. Try clearing your search or difficulty filter.</div>
      ) : (
        <>
          <div className="grid grid-3">
            {catalog.items.map((comp) => {
              const isTarget = targetSet.has(comp.id);
              return (
                <div
                  key={comp.id}
                  className="card card-hover"
                  style={{ cursor: 'pointer', display: 'flex', flexDirection: 'column', justifyContent: 'space-between', gap: '0.85rem' }}
                  onClick={() => openCompany(comp.id)}
                >
                  <div>
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: '0.6rem', marginBottom: '0.65rem' }}>
                      <div style={{ display: 'flex', alignItems: 'center', gap: '0.65rem' }}>
                        <CompanyLogo company={comp} />
                        <div>
                          <div style={{ fontWeight: 700, fontSize: '1rem' }}>{comp.companyName}</div>
                          <div style={{ display: 'flex', gap: '0.35rem', flexWrap: 'wrap', marginTop: '0.2rem' }}>
                            <span className="badge badge-primary">{formatCategoryLabel(comp.category)}</span>
                            <span className="badge badge-warning">{comp.difficultyLevel || 'MEDIUM'}</span>
                          </div>
                        </div>
                      </div>
                      <button
                        type="button"
                        className="btn btn-secondary"
                        style={{ padding: '0.35rem 0.5rem', color: isTarget ? '#fbbf24' : 'var(--text-muted)' }}
                        onClick={(e) => handleToggleTarget(comp.id, e)}
                        title={isTarget ? 'Remove from Target Companies' : 'Add to Target Companies'}
                      >
                        <Star size={15} fill={isTarget ? 'currentColor' : 'none'} />
                      </button>
                    </div>

                    <p style={{ fontSize: '0.85rem', color: 'var(--text-muted)', marginBottom: '0.5rem' }}>
                      {comp.description}
                    </p>
                    <p style={{ fontSize: '0.78rem', color: 'var(--text-dim)' }}>
                      <strong>Skills:</strong> {(comp.requiredSkills || comp.keyTopics || '').slice(0, 90)}
                      {(comp.requiredSkills || comp.keyTopics || '').length > 90 ? '...' : ''}
                    </p>
                  </div>

                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', borderTop: '1px solid var(--border)', paddingTop: '0.65rem', fontSize: '0.82rem' }}>
                    <span style={{ color: 'var(--text-dim)' }}>{comp.interviewRounds || '3 Rounds'}</span>
                    <span style={{ color: '#818cf8', fontWeight: 600 }}>Prepare →</span>
                  </div>
                </div>
              );
            })}
          </div>

          {catalog.totalPages > 1 && (
            <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', gap: '0.85rem', marginTop: '1.5rem' }}>
              <button
                className="btn btn-secondary"
                disabled={catalog.page <= 0}
                onClick={() => setPage((p) => Math.max(0, p - 1))}
              >
                <ChevronLeft size={16} /> Prev
              </button>
              <span style={{ fontSize: '0.88rem', color: 'var(--text-muted)' }}>
                Page {catalog.page + 1} of {catalog.totalPages} ({catalog.totalElements} companies)
              </span>
              <button
                className="btn btn-secondary"
                disabled={catalog.page + 1 >= catalog.totalPages}
                onClick={() => setPage((p) => p + 1)}
              >
                Next <ChevronRight size={16} />
              </button>
            </div>
          )}
        </>
      )}
    </div>
  );
}
