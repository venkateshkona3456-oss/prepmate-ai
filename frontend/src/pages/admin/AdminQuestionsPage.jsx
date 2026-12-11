import React, { useEffect, useState } from 'react';
import { Plus, Pencil, Trash2, X } from 'lucide-react';
import { api } from '../../api/client';

const EMPTY_APT = {
  category: 'QUANTITATIVE',
  topic: '',
  difficulty: 'MEDIUM',
  questionText: '',
  optionA: '',
  optionB: '',
  optionC: '',
  optionD: '',
  correctOption: 'A',
  explanation: '',
};

const EMPTY_CODE = {
  title: '',
  language: 'JAVA',
  difficulty: 'MEDIUM',
  topic: '',
  description: '',
  sampleInput: '',
  sampleOutput: '',
  starterCode: '',
  solutionHint: '',
};

export default function AdminQuestionsPage() {
  const [tab, setTab] = useState('APTITUDE');
  const [aptList, setAptList] = useState([]);
  const [codeList, setCodeList] = useState([]);
  const [aptForm, setAptForm] = useState(EMPTY_APT);
  const [codeForm, setCodeForm] = useState(EMPTY_CODE);
  const [editingAptId, setEditingAptId] = useState(null);
  const [editingCodeId, setEditingCodeId] = useState(null);
  const [error, setError] = useState('');

  const loadAll = () => {
    api.adminGetAptitude().then((d) => setAptList(d || [])).catch((e) => setError(e.message));
    api.adminGetCoding().then((d) => setCodeList(d || [])).catch((e) => setError(e.message));
  };

  useEffect(() => {
    loadAll();
  }, []);

  const saveAptitude = async (e) => {
    e.preventDefault();
    setError('');
    try {
      if (editingAptId) {
        await api.adminUpdateAptitude(editingAptId, aptForm);
      } else {
        await api.adminCreateAptitude(aptForm);
      }
      setAptForm(EMPTY_APT);
      setEditingAptId(null);
      loadAll();
    } catch (err) {
      setError(err.message);
    }
  };

  const deleteAptitude = async (id) => {
    try {
      await api.adminDeleteAptitude(id);
      loadAll();
    } catch (err) {
      setError(err.message);
    }
  };

  const saveCoding = async (e) => {
    e.preventDefault();
    setError('');
    try {
      if (editingCodeId) {
        await api.adminUpdateCoding(editingCodeId, codeForm);
      } else {
        await api.adminCreateCoding(codeForm);
      }
      setCodeForm(EMPTY_CODE);
      setEditingCodeId(null);
      loadAll();
    } catch (err) {
      setError(err.message);
    }
  };

  const deleteCoding = async (id) => {
    try {
      await api.adminDeleteCoding(id);
      loadAll();
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Aptitude & Coding Question Bank</h1>
          <p className="page-subtitle">
            Add, update, or remove questions for student practice modules.
          </p>
        </div>
      </div>

      <div className="tabs">
        <button className={`tab-btn ${tab === 'APTITUDE' ? 'active' : ''}`} onClick={() => setTab('APTITUDE')}>
          Aptitude Questions ({aptList.length})
        </button>
        <button className={`tab-btn ${tab === 'CODING' ? 'active' : ''}`} onClick={() => setTab('CODING')}>
          Coding Problems ({codeList.length})
        </button>
      </div>

      {error && (
        <div className="card" style={{ marginBottom: '1rem', borderColor: 'rgba(239,68,68,0.4)' }}>
          <span style={{ color: '#fca5a5', fontSize: '0.88rem' }}>{error}</span>
        </div>
      )}

      {tab === 'APTITUDE' ? (
        <div className="grid grid-2">
          <form className="card" onSubmit={saveAptitude}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
              <h3 style={{ fontWeight: 700 }}>{editingAptId ? 'Edit Aptitude Question' : 'Add Aptitude Question'}</h3>
              {editingAptId && (
                <button
                  type="button"
                  className="btn btn-secondary"
                  style={{ padding: '0.35rem 0.65rem', fontSize: '0.8rem' }}
                  onClick={() => {
                    setEditingAptId(null);
                    setAptForm(EMPTY_APT);
                  }}
                >
                  <X size={14} /> Cancel
                </button>
              )}
            </div>

            <div className="grid grid-3" style={{ gap: '0.65rem' }}>
              <div className="form-group">
                <label className="form-label">Category</label>
                <select value={aptForm.category} onChange={(e) => setAptForm({ ...aptForm, category: e.target.value })}>
                  <option value="QUANTITATIVE">QUANTITATIVE</option>
                  <option value="LOGICAL">LOGICAL</option>
                  <option value="VERBAL">VERBAL</option>
                </select>
              </div>
              <div className="form-group">
                <label className="form-label">Difficulty</label>
                <select value={aptForm.difficulty} onChange={(e) => setAptForm({ ...aptForm, difficulty: e.target.value })}>
                  <option value="EASY">EASY</option>
                  <option value="MEDIUM">MEDIUM</option>
                  <option value="HARD">HARD</option>
                </select>
              </div>
              <div className="form-group">
                <label className="form-label">Correct Option</label>
                <select value={aptForm.correctOption} onChange={(e) => setAptForm({ ...aptForm, correctOption: e.target.value })}>
                  <option value="A">A</option>
                  <option value="B">B</option>
                  <option value="C">C</option>
                  <option value="D">D</option>
                </select>
              </div>
            </div>

            <div className="form-group">
              <label className="form-label">Topic</label>
              <input value={aptForm.topic} onChange={(e) => setAptForm({ ...aptForm, topic: e.target.value })} placeholder="e.g., Time & Work" required />
            </div>

            <div className="form-group">
              <label className="form-label">Question Text</label>
              <textarea rows={3} value={aptForm.questionText} onChange={(e) => setAptForm({ ...aptForm, questionText: e.target.value })} required />
            </div>

            <div className="grid grid-2" style={{ gap: '0.65rem' }}>
              <div className="form-group">
                <label className="form-label">Option A</label>
                <input value={aptForm.optionA} onChange={(e) => setAptForm({ ...aptForm, optionA: e.target.value })} required />
              </div>
              <div className="form-group">
                <label className="form-label">Option B</label>
                <input value={aptForm.optionB} onChange={(e) => setAptForm({ ...aptForm, optionB: e.target.value })} required />
              </div>
              <div className="form-group">
                <label className="form-label">Option C</label>
                <input value={aptForm.optionC} onChange={(e) => setAptForm({ ...aptForm, optionC: e.target.value })} required />
              </div>
              <div className="form-group">
                <label className="form-label">Option D</label>
                <input value={aptForm.optionD} onChange={(e) => setAptForm({ ...aptForm, optionD: e.target.value })} required />
              </div>
            </div>

            <div className="form-group">
              <label className="form-label">Explanation</label>
              <textarea rows={2} value={aptForm.explanation} onChange={(e) => setAptForm({ ...aptForm, explanation: e.target.value })} required />
            </div>

            <button type="submit" className="btn btn-primary">
              <Plus size={16} /> {editingAptId ? 'Update Question' : 'Add Question'}
            </button>
          </form>

          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
            {aptList.map((q) => (
              <div className="card" key={q.id}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: '0.5rem' }}>
                  <div style={{ display: 'flex', gap: '0.4rem', flexWrap: 'wrap' }}>
                    <span className="badge badge-primary">{q.category}</span>
                    <span className="badge badge-accent">{q.topic}</span>
                    <span className="badge badge-warning">Ans: {q.correctOption}</span>
                  </div>
                  <div style={{ display: 'flex', gap: '0.4rem' }}>
                    <button
                      className="btn btn-secondary"
                      style={{ padding: '0.35rem 0.6rem' }}
                      onClick={() => {
                        setEditingAptId(q.id);
                        setAptForm({ ...q });
                      }}
                    >
                      <Pencil size={13} />
                    </button>
                    <button className="btn btn-danger" style={{ padding: '0.35rem 0.6rem' }} onClick={() => deleteAptitude(q.id)}>
                      <Trash2 size={13} />
                    </button>
                  </div>
                </div>
                <p style={{ marginTop: '0.55rem', fontSize: '0.88rem', fontWeight: 500 }}>{q.questionText}</p>
              </div>
            ))}
          </div>
        </div>
      ) : (
        <div className="grid grid-2">
          <form className="card" onSubmit={saveCoding}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
              <h3 style={{ fontWeight: 700 }}>{editingCodeId ? 'Edit Coding Problem' : 'Add Coding Problem'}</h3>
              {editingCodeId && (
                <button
                  type="button"
                  className="btn btn-secondary"
                  style={{ padding: '0.35rem 0.65rem', fontSize: '0.8rem' }}
                  onClick={() => {
                    setEditingCodeId(null);
                    setCodeForm(EMPTY_CODE);
                  }}
                >
                  <X size={14} /> Cancel
                </button>
              )}
            </div>

            <div className="form-group">
              <label className="form-label">Problem Title</label>
              <input value={codeForm.title} onChange={(e) => setCodeForm({ ...codeForm, title: e.target.value })} required />
            </div>

            <div className="grid grid-3" style={{ gap: '0.65rem' }}>
              <div className="form-group">
                <label className="form-label">Language</label>
                <select value={codeForm.language} onChange={(e) => setCodeForm({ ...codeForm, language: e.target.value })}>
                  <option value="JAVA">JAVA</option>
                  <option value="PYTHON">PYTHON</option>
                  <option value="SQL">SQL</option>
                </select>
              </div>
              <div className="form-group">
                <label className="form-label">Difficulty</label>
                <select value={codeForm.difficulty} onChange={(e) => setCodeForm({ ...codeForm, difficulty: e.target.value })}>
                  <option value="EASY">EASY</option>
                  <option value="MEDIUM">MEDIUM</option>
                  <option value="HARD">HARD</option>
                </select>
              </div>
              <div className="form-group">
                <label className="form-label">Topic</label>
                <input value={codeForm.topic} onChange={(e) => setCodeForm({ ...codeForm, topic: e.target.value })} placeholder="Arrays / Joins" required />
              </div>
            </div>

            <div className="form-group">
              <label className="form-label">Description</label>
              <textarea rows={3} value={codeForm.description} onChange={(e) => setCodeForm({ ...codeForm, description: e.target.value })} required />
            </div>

            <div className="grid grid-2" style={{ gap: '0.65rem' }}>
              <div className="form-group">
                <label className="form-label">Sample Input</label>
                <input value={codeForm.sampleInput} onChange={(e) => setCodeForm({ ...codeForm, sampleInput: e.target.value })} />
              </div>
              <div className="form-group">
                <label className="form-label">Sample Output</label>
                <input value={codeForm.sampleOutput} onChange={(e) => setCodeForm({ ...codeForm, sampleOutput: e.target.value })} />
              </div>
            </div>

            <div className="form-group">
              <label className="form-label">Starter Code</label>
              <textarea
                rows={4}
                style={{ fontFamily: 'var(--font-mono)', fontSize: '0.82rem' }}
                value={codeForm.starterCode}
                onChange={(e) => setCodeForm({ ...codeForm, starterCode: e.target.value })}
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">Solution Hint</label>
              <input value={codeForm.solutionHint} onChange={(e) => setCodeForm({ ...codeForm, solutionHint: e.target.value })} />
            </div>

            <button type="submit" className="btn btn-primary">
              <Plus size={16} /> {editingCodeId ? 'Update Problem' : 'Add Problem'}
            </button>
          </form>

          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
            {codeList.map((p) => (
              <div className="card" key={p.id}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: '0.5rem' }}>
                  <div>
                    <div style={{ fontWeight: 700 }}>{p.title}</div>
                    <div style={{ display: 'flex', gap: '0.4rem', marginTop: '0.35rem', flexWrap: 'wrap' }}>
                      <span className="badge badge-accent">{p.language}</span>
                      <span className="badge badge-warning">{p.difficulty}</span>
                      <span className="badge badge-primary">{p.topic}</span>
                    </div>
                  </div>
                  <div style={{ display: 'flex', gap: '0.4rem' }}>
                    <button
                      className="btn btn-secondary"
                      style={{ padding: '0.35rem 0.6rem' }}
                      onClick={() => {
                        setEditingCodeId(p.id);
                        setCodeForm({ ...p });
                      }}
                    >
                      <Pencil size={13} />
                    </button>
                    <button className="btn btn-danger" style={{ padding: '0.35rem 0.6rem' }} onClick={() => deleteCoding(p.id)}>
                      <Trash2 size={13} />
                    </button>
                  </div>
                </div>
                <p style={{ marginTop: '0.55rem', fontSize: '0.85rem', color: 'var(--text-muted)' }}>{p.description}</p>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
