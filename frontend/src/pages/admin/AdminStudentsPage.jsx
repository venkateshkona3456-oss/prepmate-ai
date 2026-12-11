import React, { useEffect, useState } from 'react';
import { Users, Eye, ShieldAlert, CheckCircle2, Award, Flame } from 'lucide-react';
import { api } from '../../api/client';

export default function AdminStudentsPage() {
  const [students, setStudents] = useState([]);
  const [search, setSearch] = useState('');
  const [selectedDetail, setSelectedDetail] = useState(null);
  const [error, setError] = useState('');

  const loadStudents = () => {
    api
      .adminGetStudents()
      .then((list) => setStudents(list || []))
      .catch((err) => setError(err.message));
  };

  useEffect(() => {
    loadStudents();
  }, []);

  const viewDetail = async (id) => {
    setError('');
    try {
      const detail = await api.adminGetStudentDetail(id);
      setSelectedDetail(detail);
    } catch (err) {
      setError(err.message);
    }
  };

  const toggleActive = async (student) => {
    setError('');
    try {
      await api.adminUpdateStudent(student.id, { active: !student.active });
      loadStudents();
      if (selectedDetail?.student?.id === student.id) {
        viewDetail(student.id);
      }
    } catch (err) {
      setError(err.message);
    }
  };

  const filtered = students.filter(
    (s) =>
      s.fullName?.toLowerCase().includes(search.toLowerCase()) ||
      s.email?.toLowerCase().includes(search.toLowerCase()) ||
      s.college?.toLowerCase().includes(search.toLowerCase())
  );

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Manage Students & Progress Reports</h1>
          <p className="page-subtitle">
            Monitor student streaks, readiness scores, task completion, and individual activity logs.
          </p>
        </div>
        <input
          style={{ minWidth: 260 }}
          placeholder="Search by name, email, or college..."
          value={search}
          onChange={(e) => setSearch(e.target.value)}
        />
      </div>

      {error && (
        <div className="card" style={{ marginBottom: '1rem', borderColor: 'rgba(239,68,68,0.4)' }}>
          <span style={{ color: '#fca5a5', fontSize: '0.88rem' }}>{error}</span>
        </div>
      )}

      <div className="grid grid-2">
        <div style={{ display: 'flex', flexDirection: 'column', gap: '0.8rem' }}>
          {filtered.length === 0 ? (
            <div className="card">No students found.</div>
          ) : (
            filtered.map((s) => (
              <div className="card" key={s.id}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: '0.75rem', flexWrap: 'wrap' }}>
                  <div>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontWeight: 700 }}>
                      <Users size={16} color="#818cf8" /> {s.fullName}
                      {!s.active && <span className="badge badge-danger">Deactivated</span>}
                    </div>
                    <div style={{ fontSize: '0.82rem', color: 'var(--text-dim)', marginTop: '0.15rem' }}>
                      {s.email} • {s.college || 'College N/A'} ({s.branch || 'CSE'})
                    </div>
                  </div>
                  <div style={{ display: 'flex', gap: '0.4rem' }}>
                    <button className="btn btn-secondary" style={{ padding: '0.38rem 0.65rem', fontSize: '0.8rem' }} onClick={() => viewDetail(s.id)}>
                      <Eye size={14} /> Report
                    </button>
                    <button
                      className={`btn ${s.active ? 'btn-danger' : 'btn-success'}`}
                      style={{ padding: '0.38rem 0.65rem', fontSize: '0.8rem' }}
                      onClick={() => toggleActive(s)}
                    >
                      {s.active ? <ShieldAlert size={14} /> : <CheckCircle2 size={14} />}
                      {s.active ? 'Disable' : 'Activate'}
                    </button>
                  </div>
                </div>

                <div style={{ display: 'flex', gap: '0.45rem', flexWrap: 'wrap', marginTop: '0.75rem' }}>
                  <span className="badge badge-success">Readiness: {s.readinessScore}%</span>
                  <span className="badge badge-warning">
                    <Flame size={12} /> {s.streakDays}d Streak
                  </span>
                  <span className="badge badge-accent">{s.points} pts</span>
                  <span className="badge badge-primary">
                    Tasks: {s.adminTasksCompleted}/{s.adminTasksTotal}
                  </span>
                  <span className="badge badge-primary">Apt Avg: {s.avgAptitudeScore}%</span>
                  <span className="badge badge-primary">Code: {s.codingCount}</span>
                </div>
              </div>
            ))
          )}
        </div>

        <div className="card" style={{ alignSelf: 'start' }}>
          {!selectedDetail ? (
            <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem' }}>
              Select <strong>Report</strong> on any student to inspect their detailed Aptitude attempts,
              Coding submissions, Mock Interviews, Resume ATS reports, and earned Badges.
            </p>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
              <div>
                <h3 style={{ fontSize: '1.15rem', fontWeight: 700 }}>{selectedDetail.student.fullName}</h3>
                <p style={{ color: 'var(--text-muted)', fontSize: '0.85rem' }}>
                  {selectedDetail.student.email} • Target: {selectedDetail.student.targetRole}
                </p>
              </div>

              <div className="grid grid-3" style={{ gap: '0.6rem' }}>
                <div style={{ background: 'var(--bg-input)', padding: '0.7rem', borderRadius: 'var(--radius-sm)' }}>
                  <div className="stat-label">Readiness</div>
                  <div style={{ fontWeight: 800, fontSize: '1.2rem' }}>{selectedDetail.student.readinessScore}%</div>
                </div>
                <div style={{ background: 'var(--bg-input)', padding: '0.7rem', borderRadius: 'var(--radius-sm)' }}>
                  <div className="stat-label">Points</div>
                  <div style={{ fontWeight: 800, fontSize: '1.2rem' }}>{selectedDetail.student.points ?? 0}</div>
                </div>
                <div style={{ background: 'var(--bg-input)', padding: '0.7rem', borderRadius: 'var(--radius-sm)' }}>
                  <div className="stat-label">Admin Tasks</div>
                  <div style={{ fontWeight: 800, fontSize: '1.2rem' }}>
                    {selectedDetail.adminTasksCompleted}/{selectedDetail.adminTasksTotal}
                  </div>
                </div>
              </div>

              <div>
                <h4 style={{ fontSize: '0.9rem', fontWeight: 700, marginBottom: '0.45rem', display: 'flex', alignItems: 'center', gap: '0.4rem' }}>
                  <Award size={15} color="#fbbf24" /> Earned Badges ({selectedDetail.achievements?.length || 0})
                </h4>
                {selectedDetail.achievements?.length ? (
                  <div style={{ display: 'flex', gap: '0.4rem', flexWrap: 'wrap' }}>
                    {selectedDetail.achievements.map((b) => (
                      <span className="badge badge-warning" key={b.id || b.badgeCode}>
                        {b.badgeTitle}
                      </span>
                    ))}
                  </div>
                ) : (
                  <p style={{ color: 'var(--text-dim)', fontSize: '0.83rem' }}>No badges earned yet.</p>
                )}
              </div>

              <div>
                <h4 style={{ fontSize: '0.9rem', fontWeight: 700, marginBottom: '0.4rem' }}>
                  Aptitude Attempts ({selectedDetail.aptitudeAttempts?.length || 0})
                </h4>
                {selectedDetail.aptitudeAttempts?.slice(0, 4).map((a) => (
                  <div key={a.id} style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.84rem', padding: '0.35rem 0', borderBottom: '1px solid var(--border)' }}>
                    <span>{a.category} ({a.correctAnswers}/{a.totalQuestions})</span>
                    <strong>{Math.round(a.scorePercent)}%</strong>
                  </div>
                ))}
              </div>

              <div>
                <h4 style={{ fontSize: '0.9rem', fontWeight: 700, marginBottom: '0.4rem' }}>
                  Coding Submissions ({selectedDetail.codingSubmissions?.length || 0})
                </h4>
                {selectedDetail.codingSubmissions?.slice(0, 4).map((c) => (
                  <div key={c.id} style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.84rem', padding: '0.35rem 0', borderBottom: '1px solid var(--border)' }}>
                    <span>{c.language} • Problem #{c.problemId}</span>
                    <strong>{c.score}/100</strong>
                  </div>
                ))}
              </div>

              <div>
                <h4 style={{ fontSize: '0.9rem', fontWeight: 700, marginBottom: '0.4rem' }}>
                  Mock Interviews ({selectedDetail.mockInterviews?.length || 0}) & Resumes ({selectedDetail.resumeAnalyses?.length || 0})
                </h4>
                <p style={{ color: 'var(--text-muted)', fontSize: '0.84rem' }}>
                  Latest ATS Score: {selectedDetail.resumeAnalyses?.[0]?.atsScore ?? 'N/A'}
                </p>
              </div>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
