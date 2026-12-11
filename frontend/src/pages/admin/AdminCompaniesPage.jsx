import React, { useEffect, useState } from 'react';
import { Building2, Plus, Pencil, Trash2, X, Search, MessageSquarePlus, ListChecks } from 'lucide-react';
import { api } from '../../api/client';

const EMPTY_FORM = {
  companyName: '',
  category: 'PRODUCT_BASED',
  logoUrl: '',
  description: '',
  officialWebsite: '',
  careersPageUrl: '',
  trackName: '',
  fresherRoles: '',
  jobDescription: '',
  requiredSkills: '',
  eligibilityCriteria: '',
  selectionProcess: '',
  interviewRounds: '3 Rounds',
  interviewRoundsDetailed: '',
  preparationRoadmap: '',
  difficultyLevel: 'MEDIUM',
  examPattern: '',
  keyTopics: '',
  sampleQuestions: '',
  tips: '',
};

const EMPTY_QUESTION = {
  questionType: 'TECHNICAL',
  difficulty: 'MEDIUM',
  questionText: '',
  answerText: '',
  explanation: '',
  javaSolution: '',
  pythonSolution: '',
  sqlSolution: '',
  interviewDate: '',
  sourceType: 'ADMIN_ADDED',
  sourceLabel: '',
};

const EMPTY_TASK = {
  title: '',
  description: '',
  category: 'CODING',
  frequency: 'DAILY',
  estimatedMinutes: 30,
  points: 20,
  active: true,
};

export default function AdminCompaniesPage() {
  const [companies, setCompanies] = useState([]);
  const [categoryFilter, setCategoryFilter] = useState('ALL');
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);
  const [form, setForm] = useState(EMPTY_FORM);
  const [editingId, setEditingId] = useState(null);
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);

  // Question manager state
  const [activeCompanyForQ, setActiveCompanyForQ] = useState(null);
  const [questions, setQuestions] = useState([]);
  const [qForm, setQForm] = useState(EMPTY_QUESTION);
  const [editingQId, setEditingQId] = useState(null);

  // Company Tasks manager state
  const [activeCompanyForT, setActiveCompanyForT] = useState(null);
  const [companyTasks, setCompanyTasks] = useState([]);
  const [tForm, setTForm] = useState(EMPTY_TASK);
  const [editingTId, setEditingTId] = useState(null);

  const load = () => {
    api
      .adminGetCompanies(categoryFilter, search)
      .then((data) => setCompanies(data || []))
      .catch((err) => setError(err.message));
  };

  useEffect(() => {
    load();
  }, [categoryFilter, search]);

  const loadQuestions = (company) => {
    setActiveCompanyForT(null);
    setActiveCompanyForQ(company);
    setQForm(EMPTY_QUESTION);
    setEditingQId(null);
    api
      .adminGetCompanyQuestions(company.id)
      .then((list) => setQuestions(list || []))
      .catch((err) => setError(err.message));
  };

  const loadCompanyTasks = (company) => {
    setActiveCompanyForQ(null);
    setActiveCompanyForT(company);
    setTForm(EMPTY_TASK);
    setEditingTId(null);
    api
      .adminGetCompanyTasks(company.id)
      .then((list) => setCompanyTasks(list || []))
      .catch((err) => setError(err.message));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSaving(true);
    setError('');
    try {
      if (editingId) {
        await api.adminUpdateCompany(editingId, form);
      } else {
        await api.adminCreateCompany(form);
      }
      setForm(EMPTY_FORM);
      setEditingId(null);
      load();
    } catch (err) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  };

  const startEdit = (c) => {
    setEditingId(c.id);
    setForm({
      companyName: c.companyName || '',
      category: c.category || 'SERVICE_BASED',
      logoUrl: c.logoUrl || '',
      description: c.description || '',
      officialWebsite: c.officialWebsite || '',
      careersPageUrl: c.careersPageUrl || '',
      trackName: c.trackName || '',
      fresherRoles: c.fresherRoles || '',
      jobDescription: c.jobDescription || '',
      requiredSkills: c.requiredSkills || '',
      eligibilityCriteria: c.eligibilityCriteria || '',
      selectionProcess: c.selectionProcess || '',
      interviewRounds: c.interviewRounds || '3 Rounds',
      interviewRoundsDetailed: c.interviewRoundsDetailed || '',
      preparationRoadmap: c.preparationRoadmap || '',
      difficultyLevel: c.difficultyLevel || 'MEDIUM',
      examPattern: c.examPattern || '',
      keyTopics: c.keyTopics || '',
      sampleQuestions: c.sampleQuestions || '',
      tips: c.tips || '',
    });
  };

  const handleDelete = async (id) => {
    setError('');
    try {
      await api.adminDeleteCompany(id);
      if (editingId === id) {
        setEditingId(null);
        setForm(EMPTY_FORM);
      }
      if (activeCompanyForQ?.id === id) {
        setActiveCompanyForQ(null);
      }
      if (activeCompanyForT?.id === id) {
        setActiveCompanyForT(null);
      }
      load();
    } catch (err) {
      setError(err.message);
    }
  };

  const handleSaveQuestion = async (e) => {
    e.preventDefault();
    if (!activeCompanyForQ) return;
    setError('');
    try {
      const payload = {
        ...qForm,
        interviewDate: qForm.interviewDate ? qForm.interviewDate : null,
      };
      if (editingQId) {
        await api.adminUpdateCompanyQuestion(editingQId, payload);
      } else {
        await api.adminCreateCompanyQuestion(activeCompanyForQ.id, payload);
      }
      loadQuestions(activeCompanyForQ);
    } catch (err) {
      setError(err.message);
    }
  };

  const handleDeleteQuestion = async (qId) => {
    try {
      await api.adminDeleteCompanyQuestion(qId);
      loadQuestions(activeCompanyForQ);
    } catch (err) {
      setError(err.message);
    }
  };

  const handleSaveCompanyTask = async (e) => {
    e.preventDefault();
    if (!activeCompanyForT) return;
    setError('');
    try {
      const payload = {
        ...tForm,
        estimatedMinutes: Number(tForm.estimatedMinutes) || 30,
        points: Number(tForm.points) || 20,
        companyId: activeCompanyForT.id,
      };
      if (editingTId) {
        await api.adminUpdateTask(editingTId, payload);
      } else {
        await api.adminCreateTask(payload);
      }
      loadCompanyTasks(activeCompanyForT);
    } catch (err) {
      setError(err.message);
    }
  };

  const handleDeleteCompanyTask = async (tId) => {
    try {
      await api.adminDeleteTask(tId);
      loadCompanyTasks(activeCompanyForT);
    } catch (err) {
      setError(err.message);
    }
  };

  const pageSize = 15;
  const totalPages = Math.max(1, Math.ceil(companies.length / pageSize));
  const pagedCompanies = companies.slice(page * pageSize, (page + 1) * pageSize);

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Manage 300+ Companies &amp; Interview Questions</h1>
          <p className="page-subtitle">
            Manage Product-Based, Service-Based, and Startup companies, job descriptions, tips, and dated interview questions.
          </p>
        </div>
      </div>

      <div className="tabs">
        {['ALL', 'PRODUCT_BASED', 'SERVICE_BASED', 'STARTUPS'].map((cat) => (
          <button
            key={cat}
            className={`tab-btn ${categoryFilter === cat ? 'active' : ''}`}
            onClick={() => {
              setCategoryFilter(cat);
              setPage(0);
            }}
          >
            {cat.replace('_', ' ')}
          </button>
        ))}
      </div>

      {error && (
        <div className="card" style={{ marginBottom: '1rem', borderColor: 'rgba(239,68,68,0.4)' }}>
          <span style={{ color: '#fca5a5', fontSize: '0.88rem' }}>{error}</span>
        </div>
      )}

      <div className="grid grid-2">
        {/* Left: Add / Edit Company Form */}
        <form className="card" onSubmit={handleSubmit} style={{ alignSelf: 'start' }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
            <h3 style={{ fontWeight: 700 }}>{editingId ? 'Edit Company Details' : 'Add New Company'}</h3>
            {editingId && (
              <button
                type="button"
                className="btn btn-secondary"
                style={{ padding: '0.35rem 0.65rem', fontSize: '0.8rem' }}
                onClick={() => {
                  setEditingId(null);
                  setForm(EMPTY_FORM);
                }}
              >
                <X size={14} /> Cancel
              </button>
            )}
          </div>

          <div className="grid grid-2" style={{ gap: '0.65rem' }}>
            <div className="form-group">
              <label className="form-label">Company Name</label>
              <input value={form.companyName} onChange={(e) => setForm({ ...form, companyName: e.target.value })} required />
            </div>
            <div className="form-group">
              <label className="form-label">Category</label>
              <select value={form.category} onChange={(e) => setForm({ ...form, category: e.target.value })}>
                <option value="PRODUCT_BASED">PRODUCT_BASED</option>
                <option value="SERVICE_BASED">SERVICE_BASED</option>
                <option value="STARTUPS">STARTUPS</option>
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">Track Name</label>
              <input value={form.trackName} onChange={(e) => setForm({ ...form, trackName: e.target.value })} required />
            </div>
            <div className="form-group">
              <label className="form-label">Difficulty</label>
              <select value={form.difficultyLevel} onChange={(e) => setForm({ ...form, difficultyLevel: e.target.value })}>
                <option value="EASY">EASY</option>
                <option value="MEDIUM">MEDIUM</option>
                <option value="HARD">HARD</option>
              </select>
            </div>
            <div className="form-group">
              <label className="form-label">Official Website</label>
              <input value={form.officialWebsite} onChange={(e) => setForm({ ...form, officialWebsite: e.target.value })} placeholder="https://..." />
            </div>
            <div className="form-group">
              <label className="form-label">Careers Page URL</label>
              <input value={form.careersPageUrl} onChange={(e) => setForm({ ...form, careersPageUrl: e.target.value })} placeholder="https://.../careers" />
            </div>
          </div>

          <div className="grid grid-2" style={{ gap: '0.65rem' }}>
            <div className="form-group">
              <label className="form-label">Logo URL</label>
              <input value={form.logoUrl} onChange={(e) => setForm({ ...form, logoUrl: e.target.value })} placeholder="https://..." />
            </div>
            <div className="form-group">
              <label className="form-label">Interview Rounds</label>
              <input value={form.interviewRounds} onChange={(e) => setForm({ ...form, interviewRounds: e.target.value })} />
            </div>
          </div>

          <div className="form-group">
            <label className="form-label">Description</label>
            <textarea rows={2} value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
          </div>

          <div className="form-group">
            <label className="form-label">Fresher Roles</label>
            <input value={form.fresherRoles} onChange={(e) => setForm({ ...form, fresherRoles: e.target.value })} />
          </div>

          <div className="form-group">
            <label className="form-label">Job Description</label>
            <textarea rows={2} value={form.jobDescription} onChange={(e) => setForm({ ...form, jobDescription: e.target.value })} />
          </div>

          <div className="form-group">
            <label className="form-label">Required Skills</label>
            <input value={form.requiredSkills} onChange={(e) => setForm({ ...form, requiredSkills: e.target.value })} />
          </div>

          <div className="form-group">
            <label className="form-label">Eligibility Criteria</label>
            <input value={form.eligibilityCriteria} onChange={(e) => setForm({ ...form, eligibilityCriteria: e.target.value })} />
          </div>

          <div className="form-group">
            <label className="form-label">Selection Process Summary</label>
            <input value={form.selectionProcess} onChange={(e) => setForm({ ...form, selectionProcess: e.target.value })} />
          </div>

          <div className="form-group">
            <label className="form-label">Detailed Interview Rounds (One round per line)</label>
            <textarea rows={3} value={form.interviewRoundsDetailed} onChange={(e) => setForm({ ...form, interviewRoundsDetailed: e.target.value })} placeholder="Round 1: Online Assessment...&#10;Round 2: Technical Interview..." />
          </div>

          <div className="form-group">
            <label className="form-label">Company-Specific Preparation Roadmap</label>
            <textarea rows={3} value={form.preparationRoadmap} onChange={(e) => setForm({ ...form, preparationRoadmap: e.target.value })} placeholder="Week 1: Core foundations...&#10;Week 2: Company DSA..." />
          </div>

          <div className="form-group">
            <label className="form-label">Exam Pattern</label>
            <textarea rows={2} value={form.examPattern} onChange={(e) => setForm({ ...form, examPattern: e.target.value })} required />
          </div>

          <div className="form-group">
            <label className="form-label">Key Topics</label>
            <textarea rows={2} value={form.keyTopics} onChange={(e) => setForm({ ...form, keyTopics: e.target.value })} required />
          </div>

          <div className="form-group">
            <label className="form-label">Sample Questions Summary</label>
            <textarea rows={2} value={form.sampleQuestions} onChange={(e) => setForm({ ...form, sampleQuestions: e.target.value })} required />
          </div>

          <div className="form-group">
            <label className="form-label">Preparation Tips</label>
            <textarea rows={2} value={form.tips} onChange={(e) => setForm({ ...form, tips: e.target.value })} required />
          </div>

          <button type="submit" className="btn btn-primary" disabled={saving}>
            <Plus size={16} /> {saving ? 'Saving...' : editingId ? 'Update Company' : 'Add Company'}
          </button>
        </form>

        {/* Right: Searchable Company List + Question Manager */}
        <div style={{ display: 'flex', flexDirection: 'column', gap: '0.85rem' }}>
          <div className="card" style={{ padding: '0.75rem' }}>
            <div style={{ position: 'relative' }}>
              <Search size={15} style={{ position: 'absolute', left: 10, top: 12, color: 'var(--text-dim)' }} />
              <input
                style={{ width: '100%', paddingLeft: '2.1rem' }}
                placeholder={`Search ${companies.length} companies...`}
                value={search}
                onChange={(e) => {
                  setSearch(e.target.value);
                  setPage(0);
                }}
              />
            </div>
          </div>

          {activeCompanyForQ && (
            <div className="card" style={{ borderColor: 'rgba(99,102,241,0.5)' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.85rem' }}>
                <h3 style={{ fontWeight: 700 }}>
                  Questions for {activeCompanyForQ.companyName} ({questions.length})
                </h3>
                <button className="btn btn-secondary" style={{ padding: '0.3rem 0.6rem', fontSize: '0.8rem' }} onClick={() => setActiveCompanyForQ(null)}>
                  <X size={14} /> Close
                </button>
              </div>

              <form onSubmit={handleSaveQuestion} style={{ marginBottom: '1rem', paddingBottom: '1rem', borderBottom: '1px solid var(--border)' }}>
                <div className="grid grid-2" style={{ gap: '0.5rem' }}>
                  <div className="form-group">
                    <label className="form-label">Type</label>
                    <select value={qForm.questionType} onChange={(e) => setQForm({ ...qForm, questionType: e.target.value })}>
                      <option value="PREVIOUS_INTERVIEW">PREVIOUS_INTERVIEW</option>
                      <option value="TECHNICAL">TECHNICAL</option>
                      <option value="CODING">CODING</option>
                      <option value="APTITUDE">APTITUDE</option>
                      <option value="HR">HR</option>
                    </select>
                  </div>
                  <div className="form-group">
                    <label className="form-label">Difficulty</label>
                    <select value={qForm.difficulty} onChange={(e) => setQForm({ ...qForm, difficulty: e.target.value })}>
                      <option value="EASY">EASY</option>
                      <option value="MEDIUM">MEDIUM</option>
                      <option value="HARD">HARD</option>
                    </select>
                  </div>
                  <div className="form-group">
                    <label className="form-label">Source</label>
                    <select value={qForm.sourceType} onChange={(e) => setQForm({ ...qForm, sourceType: e.target.value })}>
                      <option value="ADMIN_ADDED">ADMIN_ADDED</option>
                      <option value="VERIFIED">VERIFIED</option>
                      <option value="COMMUNITY_REPORTED">COMMUNITY_REPORTED</option>
                      <option value="STUDY_PRACTICE">STUDY_PRACTICE</option>
                    </select>
                  </div>
                  <div className="form-group">
                    <label className="form-label">Interview Date (Real Drives Only)</label>
                    <input type="date" value={qForm.interviewDate} onChange={(e) => setQForm({ ...qForm, interviewDate: e.target.value })} />
                  </div>
                </div>
                <div className="form-group">
                  <label className="form-label">Source Note</label>
                  <input value={qForm.sourceLabel} onChange={(e) => setQForm({ ...qForm, sourceLabel: e.target.value })} placeholder="e.g., Verified Campus Drive 2026 / GeeksForGeeks Community" />
                </div>
                <div className="form-group">
                  <label className="form-label">Question</label>
                  <textarea rows={2} value={qForm.questionText} onChange={(e) => setQForm({ ...qForm, questionText: e.target.value })} required />
                </div>
                <div className="form-group">
                  <label className="form-label">Answer</label>
                  <textarea rows={2} value={qForm.answerText} onChange={(e) => setQForm({ ...qForm, answerText: e.target.value })} required />
                </div>
                <div className="form-group">
                  <label className="form-label">Explanation</label>
                  <textarea rows={2} value={qForm.explanation} onChange={(e) => setQForm({ ...qForm, explanation: e.target.value })} />
                </div>
                <div className="form-group">
                  <label className="form-label">Java Solution (Optional / Coding)</label>
                  <textarea rows={2} value={qForm.javaSolution} onChange={(e) => setQForm({ ...qForm, javaSolution: e.target.value })} placeholder="Java implementation..." />
                </div>
                <div className="form-group">
                  <label className="form-label">Python Solution (Optional / Coding)</label>
                  <textarea rows={2} value={qForm.pythonSolution} onChange={(e) => setQForm({ ...qForm, pythonSolution: e.target.value })} placeholder="Python implementation..." />
                </div>
                <div className="form-group">
                  <label className="form-label">SQL Solution (Optional / Coding)</label>
                  <textarea rows={2} value={qForm.sqlSolution} onChange={(e) => setQForm({ ...qForm, sqlSolution: e.target.value })} placeholder="SQL query solution..." />
                </div>
                <button type="submit" className="btn btn-primary">
                  <Plus size={15} /> {editingQId ? 'Update Question' : 'Add Interview Question'}
                </button>
              </form>

              <div style={{ display: 'flex', flexDirection: 'column', gap: '0.55rem' }}>
                {questions.map((q) => (
                  <div key={q.id} style={{ padding: '0.65rem', borderRadius: 'var(--radius-sm)', background: 'var(--bg-input)', border: '1px solid var(--border)' }}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', gap: '0.5rem' }}>
                      <div style={{ display: 'flex', gap: '0.35rem', flexWrap: 'wrap' }}>
                        <span className="badge badge-primary">{q.questionType}</span>
                        <span className="badge badge-warning">{q.sourceType}</span>
                        {q.interviewDate && <span className="badge badge-accent">{q.interviewDate}</span>}
                      </div>
                      <div style={{ display: 'flex', gap: '0.35rem' }}>
                        <button
                          type="button"
                          className="btn btn-secondary"
                          style={{ padding: '0.25rem 0.5rem' }}
                          onClick={() => {
                            setEditingQId(q.id);
                            setQForm({
                              questionType: q.questionType,
                              difficulty: q.difficulty || 'MEDIUM',
                              questionText: q.questionText,
                              answerText: q.answerText,
                              explanation: q.explanation || '',
                              javaSolution: q.javaSolution || '',
                              pythonSolution: q.pythonSolution || '',
                              sqlSolution: q.sqlSolution || '',
                              interviewDate: q.interviewDate || '',
                              sourceType: q.sourceType || 'ADMIN_ADDED',
                              sourceLabel: q.sourceLabel || '',
                            });
                          }}
                        >
                          <Pencil size={12} />
                        </button>
                        <button type="button" className="btn btn-danger" style={{ padding: '0.25rem 0.5rem' }} onClick={() => handleDeleteQuestion(q.id)}>
                          <Trash2 size={12} />
                        </button>
                      </div>
                    </div>
                    <p style={{ fontSize: '0.84rem', marginTop: '0.4rem' }}>{q.questionText}</p>
                  </div>
                ))}
              </div>
            </div>
          )}

          {activeCompanyForT && (
            <div className="card" style={{ borderColor: 'rgba(16,185,129,0.5)' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.85rem' }}>
                <h3 style={{ fontWeight: 700 }}>
                  Daily &amp; Weekly Tasks for {activeCompanyForT.companyName} ({companyTasks.length})
                </h3>
                <button className="btn btn-secondary" style={{ padding: '0.3rem 0.6rem', fontSize: '0.8rem' }} onClick={() => setActiveCompanyForT(null)}>
                  <X size={14} /> Close
                </button>
              </div>

              <form onSubmit={handleSaveCompanyTask} style={{ marginBottom: '1rem', paddingBottom: '1rem', borderBottom: '1px solid var(--border)' }}>
                <div className="form-group">
                  <label className="form-label">Task Title</label>
                  <input value={tForm.title} onChange={(e) => setTForm({ ...tForm, title: e.target.value })} required placeholder="e.g., Solve 2 DSA coding problems..." />
                </div>
                <div className="form-group">
                  <label className="form-label">Description</label>
                  <textarea rows={2} value={tForm.description} onChange={(e) => setTForm({ ...tForm, description: e.target.value })} />
                </div>
                <div className="grid grid-3" style={{ gap: '0.5rem' }}>
                  <div className="form-group">
                    <label className="form-label">Frequency</label>
                    <select value={tForm.frequency} onChange={(e) => setTForm({ ...tForm, frequency: e.target.value })}>
                      <option value="DAILY">DAILY</option>
                      <option value="WEEKLY">WEEKLY</option>
                    </select>
                  </div>
                  <div className="form-group">
                    <label className="form-label">Category</label>
                    <select value={tForm.category} onChange={(e) => setTForm({ ...tForm, category: e.target.value })}>
                      <option value="CODING">CODING</option>
                      <option value="TECHNICAL">TECHNICAL</option>
                      <option value="APTITUDE">APTITUDE</option>
                      <option value="MOCK_INTERVIEW">MOCK_INTERVIEW</option>
                    </select>
                  </div>
                  <div className="form-group">
                    <label className="form-label">Points</label>
                    <input type="number" min={5} max={200} value={tForm.points} onChange={(e) => setTForm({ ...tForm, points: e.target.value })} />
                  </div>
                </div>
                <button type="submit" className="btn btn-primary">
                  <Plus size={15} /> {editingTId ? 'Update Company Task' : 'Add Company Task'}
                </button>
              </form>

              <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
                {companyTasks.map((t) => (
                  <div key={t.id} style={{ padding: '0.65rem', borderRadius: 'var(--radius-sm)', background: 'var(--bg-input)', border: '1px solid var(--border)' }}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', gap: '0.5rem', alignItems: 'center' }}>
                      <div style={{ display: 'flex', gap: '0.35rem', flexWrap: 'wrap' }}>
                        <span className={`badge ${t.frequency === 'WEEKLY' ? 'badge-accent' : 'badge-primary'}`}>{t.frequency}</span>
                        <span className="badge badge-success">+{t.points} pts</span>
                        <span className="badge badge-warning">{t.completedCount}/{t.totalStudents} done</span>
                      </div>
                      <div style={{ display: 'flex', gap: '0.35rem' }}>
                        <button
                          type="button"
                          className="btn btn-secondary"
                          style={{ padding: '0.25rem 0.5rem' }}
                          onClick={() => {
                            setEditingTId(t.id);
                            setTForm({
                              title: t.title,
                              description: t.description || '',
                              category: t.category || 'CODING',
                              frequency: t.frequency || 'DAILY',
                              estimatedMinutes: t.estimatedMinutes || 30,
                              points: t.points || 20,
                              active: t.active !== false,
                            });
                          }}
                        >
                          <Pencil size={12} />
                        </button>
                        <button type="button" className="btn btn-danger" style={{ padding: '0.25rem 0.5rem' }} onClick={() => handleDeleteCompanyTask(t.id)}>
                          <Trash2 size={12} />
                        </button>
                      </div>
                    </div>
                    <p style={{ fontSize: '0.84rem', marginTop: '0.35rem', fontWeight: 600 }}>{t.title}</p>
                  </div>
                ))}
              </div>
            </div>
          )}

          {pagedCompanies.map((c) => (
            <div className="card" key={c.id}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: '0.75rem', flexWrap: 'wrap' }}>
                <div style={{ display: 'flex', alignItems: 'center', gap: '0.65rem' }}>
                  <div className="stat-icon" style={{ background: 'var(--primary-soft)', color: '#818cf8' }}>
                    <Building2 size={18} />
                  </div>
                  <div>
                    <div style={{ fontWeight: 700 }}>{c.companyName}</div>
                    <div style={{ display: 'flex', gap: '0.35rem', flexWrap: 'wrap', marginTop: '0.2rem' }}>
                      <span className="badge badge-accent">{c.category}</span>
                      <span className="badge badge-warning">{c.difficultyLevel || 'MEDIUM'}</span>
                    </div>
                  </div>
                </div>
                <div style={{ display: 'flex', gap: '0.4rem', flexWrap: 'wrap' }}>
                  <button className="btn btn-secondary" style={{ padding: '0.4rem 0.65rem', fontSize: '0.78rem' }} onClick={() => loadQuestions(c)}>
                    <MessageSquarePlus size={14} /> Questions
                  </button>
                  <button className="btn btn-secondary" style={{ padding: '0.4rem 0.65rem', fontSize: '0.78rem' }} onClick={() => loadCompanyTasks(c)}>
                    <ListChecks size={14} /> Tasks
                  </button>
                  <button className="btn btn-secondary" style={{ padding: '0.4rem 0.65rem' }} onClick={() => startEdit(c)}>
                    <Pencil size={14} />
                  </button>
                  <button className="btn btn-danger" style={{ padding: '0.4rem 0.65rem' }} onClick={() => handleDelete(c.id)}>
                    <Trash2 size={14} />
                  </button>
                </div>
              </div>
              <p style={{ color: 'var(--text-muted)', fontSize: '0.82rem', marginTop: '0.5rem' }}>
                {c.trackName} • {c.officialWebsite || 'No URL'}
              </p>
            </div>
          ))}

          {totalPages > 1 && (
            <div style={{ display: 'flex', justifyContent: 'center', gap: '0.75rem', alignItems: 'center' }}>
              <button className="btn btn-secondary" disabled={page <= 0} onClick={() => setPage((p) => p - 1)}>
                Prev
              </button>
              <span style={{ fontSize: '0.84rem', color: 'var(--text-muted)' }}>
                Page {page + 1} / {totalPages}
              </span>
              <button className="btn btn-secondary" disabled={page + 1 >= totalPages} onClick={() => setPage((p) => p + 1)}>
                Next
              </button>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
