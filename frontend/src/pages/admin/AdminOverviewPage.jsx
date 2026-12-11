import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Users,
  Building2,
  Brain,
  Code2,
  CheckSquare,
  Bell,
  TrendingUp,
  Flame,
  ArrowRight,
} from 'lucide-react';
import { api } from '../../api/client';

export default function AdminOverviewPage() {
  const [overview, setOverview] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    api
      .adminGetOverview()
      .then(setOverview)
      .catch((err) => setError(err.message));
  }, []);

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Admin Command Center</h1>
          <p className="page-subtitle">
            Monitor student readiness, task completion rates, streaks, and manage placement content.
          </p>
        </div>
        <div style={{ display: 'flex', gap: '0.6rem', flexWrap: 'wrap' }}>
          <Link to="/admin/tasks" className="btn btn-primary">
            Assign Tasks & Notices <ArrowRight size={16} />
          </Link>
        </div>
      </div>

      {error && (
        <div className="card" style={{ marginBottom: '1rem', borderColor: 'rgba(239,68,68,0.4)' }}>
          <span style={{ color: '#fca5a5', fontSize: '0.88rem' }}>{error}</span>
        </div>
      )}

      <div className="grid grid-4" style={{ marginBottom: '1.5rem' }}>
        <div className="card stat-card">
          <div>
            <div className="stat-label">Total Students</div>
            <div className="stat-value">{overview?.totalStudents ?? 0}</div>
            <div style={{ fontSize: '0.78rem', color: 'var(--text-dim)' }}>
              {overview?.activeStudents ?? 0} active
            </div>
          </div>
          <div className="stat-icon" style={{ background: 'var(--primary-soft)', color: '#818cf8' }}>
            <Users size={20} />
          </div>
        </div>

        <div className="card stat-card">
          <div>
            <div className="stat-label">Avg Readiness</div>
            <div className="stat-value">{overview?.avgReadinessScore ?? 0}%</div>
          </div>
          <div className="stat-icon" style={{ background: 'var(--success-soft)', color: '#34d399' }}>
            <TrendingUp size={20} />
          </div>
        </div>

        <div className="card stat-card">
          <div>
            <div className="stat-label">Avg Streak</div>
            <div className="stat-value">{overview?.avgStreakDays ?? 0} Days</div>
          </div>
          <div className="stat-icon" style={{ background: 'var(--warning-soft)', color: '#fbbf24' }}>
            <Flame size={20} />
          </div>
        </div>

        <div className="card stat-card">
          <div>
            <div className="stat-label">Task Completions</div>
            <div className="stat-value">{overview?.totalTaskCompletions ?? 0}</div>
          </div>
          <div className="stat-icon" style={{ background: 'var(--accent-soft)', color: '#22d3ee' }}>
            <CheckSquare size={20} />
          </div>
        </div>
      </div>

      <div className="grid grid-4" style={{ marginBottom: '1.5rem' }}>
        <Link to="/admin/companies" className="card card-hover">
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.65rem', fontWeight: 700 }}>
            <Building2 size={18} color="#c084fc" /> Companies ({overview?.totalCompanies ?? 0})
          </div>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.84rem', marginTop: '0.35rem' }}>
            Add, edit & remove placement drives
          </p>
        </Link>

        <Link to="/admin/questions" className="card card-hover">
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.65rem', fontWeight: 700 }}>
            <Brain size={18} color="#818cf8" /> Aptitude ({overview?.totalAptitudeQuestions ?? 0})
          </div>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.84rem', marginTop: '0.35rem' }}>
            Manage Quant, Logical & Verbal MCQs
          </p>
        </Link>

        <Link to="/admin/questions" className="card card-hover">
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.65rem', fontWeight: 700 }}>
            <Code2 size={18} color="#22d3ee" /> Coding ({overview?.totalCodingProblems ?? 0})
          </div>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.84rem', marginTop: '0.35rem' }}>
            Manage Java, Python & SQL challenges
          </p>
        </Link>

        <Link to="/admin/tasks" className="card card-hover">
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.65rem', fontWeight: 700 }}>
            <Bell size={18} color="#fbbf24" /> Notices ({overview?.totalNotifications ?? 0})
          </div>
          <p style={{ color: 'var(--text-muted)', fontSize: '0.84rem', marginTop: '0.35rem' }}>
            Publish placement announcements
          </p>
        </Link>
      </div>

      <div className="grid grid-2">
        <div className="card">
          <h3 style={{ fontWeight: 700, marginBottom: '1rem' }}>Task Completion Reports</h3>
          {!overview?.taskCompletionReports?.length ? (
            <p style={{ color: 'var(--text-muted)', fontSize: '0.88rem' }}>No tasks assigned yet.</p>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.9rem' }}>
              {overview.taskCompletionReports.map((t) => (
                <div key={t.taskId}>
                  <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.86rem', marginBottom: '0.35rem' }}>
                    <span>
                      <strong>{t.title}</strong>{' '}
                      <span className="badge badge-accent" style={{ marginLeft: '0.35rem' }}>{t.frequency}</span>
                    </span>
                    <span>
                      {t.completedCount}/{t.totalStudents} ({t.completionRate}%)
                    </span>
                  </div>
                  <div className="progress-track">
                    <div className="progress-fill" style={{ width: `${t.completionRate}%` }} />
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="card">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
            <h3 style={{ fontWeight: 700 }}>Student Performance & Streaks</h3>
            <Link to="/admin/students" style={{ color: '#818cf8', fontSize: '0.85rem', fontWeight: 600 }}>
              View All →
            </Link>
          </div>
          {!overview?.studentReports?.length ? (
            <p style={{ color: 'var(--text-muted)', fontSize: '0.88rem' }}>No registered students yet.</p>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.6rem' }}>
              {overview.studentReports.slice(0, 6).map((s) => (
                <div
                  key={s.id}
                  style={{
                    display: 'flex',
                    justifyContent: 'space-between',
                    alignItems: 'center',
                    padding: '0.65rem 0.85rem',
                    borderRadius: 'var(--radius-sm)',
                    background: 'var(--bg-input)',
                    border: '1px solid var(--border)',
                    fontSize: '0.85rem',
                    gap: '0.5rem',
                    flexWrap: 'wrap',
                  }}
                >
                  <div>
                    <strong>{s.fullName}</strong>
                    <div style={{ fontSize: '0.76rem', color: 'var(--text-dim)' }}>{s.email}</div>
                  </div>
                  <div style={{ display: 'flex', gap: '0.4rem', flexWrap: 'wrap' }}>
                    <span className="badge badge-warning">{s.streakDays}d streak</span>
                    <span className="badge badge-accent">{s.points} pts</span>
                    <span className="badge badge-success">{s.readinessScore}% ready</span>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
