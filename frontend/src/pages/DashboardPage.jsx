import React, { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  Brain,
  Code2,
  Mic,
  FileSearch,
  Building2,
  Compass,
  CheckCircle2,
  Circle,
  Flame,
  Target,
  Award,
  ArrowRight,
  Bell,
  Trophy,
  Pencil,
  Check,
  X,
  Rocket,
  FolderGit2,
  Gauge,
  MessageSquare,
  RotateCcw,
} from 'lucide-react';
import { api } from '../api/client';
import { useAuth } from '../context/AuthContext';
import TargetRoleSelector from '../components/TargetRoleSelector';

export default function DashboardPage() {
  const { user, setUser } = useAuth();
  const [stats, setStats] = useState(null);
  const [error, setError] = useState('');
  const [editingRole, setEditingRole] = useState(false);
  const [roleDraft, setRoleDraft] = useState(user?.targetRole || 'Software Engineer');
  const [savingRole, setSavingRole] = useState(false);

  const loadDashboard = useCallback(() => {
    api
      .getDashboard()
      .then((data) => {
        setStats(data);
        if (data?.targetRole) {
          setRoleDraft(data.targetRole);
        }
        if (data && user) {
          const updated = {
            ...user,
            readinessScore: data.readinessScore ?? user.readinessScore,
            streakDays: data.streakDays ?? user.streakDays,
            points: data.points ?? user.points,
            targetRole: data.targetRole ?? user.targetRole,
          };
          setUser(updated);
          localStorage.setItem('prepmate_user', JSON.stringify(updated));
        }
      })
      .catch((err) => setError(err.message));
  }, []);

  useEffect(() => {
    loadDashboard();
  }, [loadDashboard]);

  const handleSaveRole = async (e) => {
    e.preventDefault();
    if (!roleDraft || roleDraft.trim().length < 2) {
      setError('Please select or enter a valid target role (at least 2 characters).');
      return;
    }
    setSavingRole(true);
    setError('');
    try {
      const updatedUser = await api.updateTargetRole(roleDraft.trim());
      setUser(updatedUser);
      localStorage.setItem('prepmate_user', JSON.stringify(updatedUser));
      setStats((prev) => (prev ? { ...prev, targetRole: updatedUser.targetRole } : prev));
      setEditingRole(false);
    } catch (err) {
      setError(err.message);
    } finally {
      setSavingRole(false);
    }
  };

  const handleToggleAssigned = async (taskId) => {
    try {
      await api.toggleAssignedTask(taskId);
      loadDashboard();
    } catch (err) {
      setError(err.message);
    }
  };

  const quickActions = [
    {
      to: '/aptitude',
      title: 'Aptitude Practice',
      desc: 'Quant, Logical & Verbal MCQs with timer',
      icon: Brain,
      color: '#818cf8',
      bg: 'var(--primary-soft)',
    },
    {
      to: '/coding',
      title: 'Coding Arena',
      desc: 'Solve Java, Python & SQL challenges',
      icon: Code2,
      color: '#22d3ee',
      bg: 'var(--accent-soft)',
    },
    {
      to: '/interview',
      title: 'AI Mock Interview',
      desc: 'Practice HR & Tech rounds with Gemini AI',
      icon: Mic,
      color: '#34d399',
      bg: 'var(--success-soft)',
    },
    {
      to: '/resume',
      title: 'AI Resume Analyzer',
      desc: 'Get ATS score & skill gap feedback',
      icon: FileSearch,
      color: '#fbbf24',
      bg: 'var(--warning-soft)',
    },
    {
      to: '/companies',
      title: 'Company Prep',
      desc: 'TCS NQT, Infosys, Accenture & Admin tracks',
      icon: Building2,
      color: '#c084fc',
      bg: 'rgba(192, 132, 252, 0.14)',
    },
    {
      to: '/career',
      title: 'AI Career Guidance',
      desc: 'Personalized roadmap & placement advice',
      icon: Compass,
      color: '#f472b6',
      bg: 'rgba(244, 114, 182, 0.14)',
    },
  ];

  const simulatorTools = [
    {
      to: '/drive-simulator',
      title: 'Full Placement Drive Simulator',
      desc: 'Complete 4-round company selection process (Aptitude, Coding, Technical & HR).',
      icon: Rocket,
      color: '#818cf8',
      bg: 'var(--primary-soft)',
    },
    {
      to: '/eligibility',
      title: 'Company Eligibility Checker',
      desc: 'Match your CGPA, backlogs, branch & batch year across all 300 companies.',
      icon: CheckCircle2,
      color: '#34d399',
      bg: 'var(--success-soft)',
    },
    {
      to: '/project-simulator',
      title: 'Project Explanation Simulator',
      desc: 'Defend your resume project against AI-generated technical cross-questions.',
      icon: FolderGit2,
      color: '#22d3ee',
      bg: 'var(--accent-soft)',
    },
    {
      to: '/adaptive-aptitude',
      title: 'Adaptive Aptitude Tests',
      desc: 'Dynamic Easy, Medium & Hard aptitude questions that adapt to your accuracy.',
      icon: Gauge,
      color: '#fbbf24',
      bg: 'var(--warning-soft)',
    },
    {
      to: '/gd-simulator',
      title: 'Group Discussion Simulator',
      desc: 'Practice real placement GD topics with AI peer candidates & moderator scoring.',
      icon: MessageSquare,
      color: '#c084fc',
      bg: 'rgba(192, 132, 252, 0.14)',
    },
    {
      to: '/revision-mode',
      title: 'Interview Revision Mode',
      desc: 'Quick flashcard revision of your saved questions and weak topics.',
      icon: RotateCcw,
      color: '#f472b6',
      bg: 'rgba(244, 114, 182, 0.14)',
    },
  ];

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Hello, {user?.fullName || 'Student'} 👋</h1>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.6rem', flexWrap: 'wrap', marginTop: '0.25rem' }}>
            <p className="page-subtitle" style={{ marginTop: 0 }}>
              Target Role: <strong style={{ color: '#a5b4fc' }}>{stats?.targetRole || user?.targetRole || 'Software Engineer'}</strong> • Complete
              assigned tasks daily to earn points &amp; badges.
            </p>
            <button
              type="button"
              className="btn btn-secondary"
              style={{ padding: '0.25rem 0.55rem', fontSize: '0.78rem' }}
              onClick={() => {
                setRoleDraft(stats?.targetRole || user?.targetRole || 'Software Engineer');
                setEditingRole(!editingRole);
              }}
            >
              <Pencil size={12} /> Change Role
            </button>
          </div>
        </div>
        <Link to="/tasks" className="btn btn-primary">
          Daily & Weekly Tasks <ArrowRight size={16} />
        </Link>
      </div>

      {editingRole && (
        <form className="card" onSubmit={handleSaveRole} style={{ marginBottom: '1.1rem', borderColor: 'rgba(99,102,241,0.45)' }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.75rem' }}>
            <strong style={{ fontSize: '0.95rem' }}>Update Target Job Role</strong>
            <button
              type="button"
              className="btn btn-secondary"
              style={{ padding: '0.25rem 0.55rem', fontSize: '0.78rem' }}
              onClick={() => setEditingRole(false)}
            >
              <X size={13} /> Cancel
            </button>
          </div>
          <div style={{ display: 'flex', gap: '0.75rem', alignItems: 'flex-end', flexWrap: 'wrap' }}>
            <div style={{ flex: 1, minWidth: 260 }}>
              <TargetRoleSelector label="" value={roleDraft} onChange={setRoleDraft} required />
            </div>
            <button type="submit" className="btn btn-primary" disabled={savingRole}>
              <Check size={15} /> {savingRole ? 'Saving...' : 'Save Target Role'}
            </button>
          </div>
        </form>
      )}

      {error && (
        <div className="card" style={{ marginBottom: '1rem', borderColor: 'rgba(245,158,11,0.4)' }}>
          <span style={{ color: '#fcd34d', fontSize: '0.88rem' }}>{error}</span>
        </div>
      )}

      {/* Placement Notifications from Admin */}
      {stats?.notifications?.length > 0 && (
        <div className="card" style={{ marginBottom: '1.25rem', borderColor: 'rgba(245,158,11,0.35)' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontWeight: 700, marginBottom: '0.75rem' }}>
            <Bell size={17} color="#fbbf24" /> Placement Notifications
          </div>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.55rem' }}>
            {stats.notifications.slice(0, 3).map((n) => (
              <div
                key={n.id}
                style={{
                  padding: '0.65rem 0.85rem',
                  borderRadius: 'var(--radius-sm)',
                  background: 'var(--bg-input)',
                  border: '1px solid var(--border)',
                }}
              >
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: '0.5rem', flexWrap: 'wrap' }}>
                  <strong style={{ fontSize: '0.9rem' }}>{n.title}</strong>
                  <div style={{ display: 'flex', gap: '0.35rem' }}>
                    <span className="badge badge-accent">{n.company}</span>
                    <span className={`badge ${n.priority === 'URGENT' ? 'badge-danger' : 'badge-warning'}`}>
                      {n.priority}
                    </span>
                  </div>
                </div>
                <p style={{ color: 'var(--text-muted)', fontSize: '0.84rem', marginTop: '0.3rem' }}>{n.message}</p>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Top KPI Cards */}
      <div className="grid grid-4" style={{ marginBottom: '1.5rem' }}>
        <div className="card stat-card">
          <div>
            <div className="stat-label">Readiness Score</div>
            <div className="stat-value">{stats?.readinessScore ?? user?.readinessScore ?? 45}%</div>
          </div>
          <div className="stat-icon" style={{ background: 'var(--primary-soft)', color: '#818cf8' }}>
            <Target size={20} />
          </div>
        </div>

        <div className="card stat-card">
          <div>
            <div className="stat-label">Daily Streak</div>
            <div className="stat-value">{stats?.streakDays ?? user?.streakDays ?? 1} Days</div>
          </div>
          <div className="stat-icon" style={{ background: 'var(--warning-soft)', color: '#fbbf24' }}>
            <Flame size={20} />
          </div>
        </div>

        <div className="card stat-card">
          <div>
            <div className="stat-label">Points & Badges</div>
            <div className="stat-value">{stats?.points ?? user?.points ?? 0} pts</div>
            <div style={{ fontSize: '0.76rem', color: 'var(--text-dim)' }}>
              {stats?.achievements?.length ?? 0} badges earned
            </div>
          </div>
          <div className="stat-icon" style={{ background: 'var(--accent-soft)', color: '#22d3ee' }}>
            <Trophy size={20} />
          </div>
        </div>

        <div className="card stat-card">
          <div>
            <div className="stat-label">Tasks Completed</div>
            <div className="stat-value">
              {stats?.completedTasks ?? 0}/{stats?.totalTasks ?? 0}
            </div>
          </div>
          <div className="stat-icon" style={{ background: 'var(--success-soft)', color: '#34d399' }}>
            <CheckCircle2 size={20} />
          </div>
        </div>
      </div>

      {/* Admin-Assigned Tasks + Achievements */}
      <div className="grid grid-2" style={{ marginBottom: '1.5rem' }}>
        <div className="card">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.85rem' }}>
            <h3 style={{ fontSize: '1rem', fontWeight: 700 }}>Assigned Daily & Weekly Tasks</h3>
            <Link to="/tasks" style={{ color: '#818cf8', fontSize: '0.84rem', fontWeight: 600 }}>
              Open Tasks →
            </Link>
          </div>
          {!stats?.assignedTasks?.length ? (
            <p style={{ color: 'var(--text-muted)', fontSize: '0.86rem' }}>No tasks assigned by Admin yet.</p>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.55rem' }}>
              {stats.assignedTasks.slice(0, 4).map((t) => (
                <div
                  key={t.id}
                  onClick={() => handleToggleAssigned(t.id)}
                  style={{
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'space-between',
                    gap: '0.75rem',
                    padding: '0.65rem 0.85rem',
                    borderRadius: 'var(--radius-sm)',
                    background: 'var(--bg-input)',
                    border: '1px solid var(--border)',
                    cursor: 'pointer',
                  }}
                >
                  <div style={{ display: 'flex', alignItems: 'center', gap: '0.65rem' }}>
                    {t.completed ? <CheckCircle2 size={18} color="#10b981" /> : <Circle size={18} color="#64748b" />}
                    <div>
                      <div style={{ fontSize: '0.88rem', fontWeight: 600, textDecoration: t.completed ? 'line-through' : 'none' }}>
                        {t.title}
                      </div>
                      <div style={{ display: 'flex', gap: '0.35rem', marginTop: '0.2rem' }}>
                        <span className="badge badge-accent">{t.frequency}</span>
                        <span className="badge badge-success">+{t.points} pts</span>
                      </div>
                    </div>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="card">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.85rem' }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
              <Award size={18} color="#fbbf24" />
              <h3 style={{ fontSize: '1rem', fontWeight: 700 }}>Badges & Achievements</h3>
            </div>
            <Link to="/progress" style={{ color: '#818cf8', fontSize: '0.84rem', fontWeight: 600 }}>
              View Analytics →
            </Link>
          </div>
          {!stats?.achievements?.length ? (
            <p style={{ color: 'var(--text-muted)', fontSize: '0.86rem' }}>
              Complete Aptitude, Coding, Mock Interviews, or Daily Tasks to unlock your first achievement badge!
            </p>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.55rem' }}>
              {stats.achievements.slice(0, 4).map((b) => (
                <div
                  key={b.id || b.badgeCode}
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
                  <div>
                    <div style={{ fontWeight: 600, fontSize: '0.88rem' }}>{b.badgeTitle}</div>
                    <div style={{ fontSize: '0.78rem', color: 'var(--text-dim)' }}>{b.description}</div>
                  </div>
                  <span className="badge badge-warning">+{b.pointsBonus} pts</span>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>

      {/* Quick Actions */}
      <h2 style={{ fontSize: '1.1rem', fontWeight: 700, marginBottom: '0.9rem' }}>
        Preparation Modules
      </h2>
      <div className="grid grid-3" style={{ marginBottom: '1.5rem' }}>
        {quickActions.map((item) => {
          const Icon = item.icon;
          return (
            <Link to={item.to} key={item.to} className="card card-hover">
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.85rem', marginBottom: '0.65rem' }}>
                <div className="stat-icon" style={{ background: item.bg, color: item.color }}>
                  <Icon size={20} />
                </div>
                <div style={{ fontWeight: 700, fontSize: '1rem' }}>{item.title}</div>
              </div>
              <p style={{ color: 'var(--text-muted)', fontSize: '0.87rem' }}>{item.desc}</p>
            </Link>
          );
        })}
      </div>

      {/* Placement Simulators & Smart Tools */}
      <h2 style={{ fontSize: '1.1rem', fontWeight: 700, marginBottom: '0.9rem' }}>
        Placement Simulators &amp; Smart Tools
      </h2>
      <div className="grid grid-3" style={{ marginBottom: '1.5rem' }}>
        {simulatorTools.map((item) => {
          const Icon = item.icon;
          return (
            <div key={item.to} className="card" style={{ display: 'flex', flexDirection: 'column', justifyContent: 'space-between', gap: '0.85rem' }}>
              <div>
                <div style={{ display: 'flex', alignItems: 'center', gap: '0.85rem', marginBottom: '0.6rem' }}>
                  <div className="stat-icon" style={{ background: item.bg, color: item.color }}>
                    <Icon size={20} />
                  </div>
                  <div style={{ fontWeight: 700, fontSize: '1rem' }}>{item.title}</div>
                </div>
                <p style={{ color: 'var(--text-muted)', fontSize: '0.87rem' }}>{item.desc}</p>
              </div>
              <Link to={item.to} className="btn btn-primary" style={{ alignSelf: 'flex-start', padding: '0.45rem 0.9rem', fontSize: '0.84rem' }}>
                Start <ArrowRight size={14} />
              </Link>
            </div>
          );
        })}
      </div>

      {/* Readiness Breakdown */}
      <div className="card">
        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '1rem' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.6rem' }}>
            <Award size={18} color="#818cf8" />
            <h3 style={{ fontSize: '1rem', fontWeight: 700 }}>Placement Readiness Summary</h3>
          </div>
          <Link to="/progress" style={{ color: '#818cf8', fontSize: '0.86rem', fontWeight: 600 }}>
            View Full Analytics →
          </Link>
        </div>

        <div className="grid grid-3">
          <div>
            <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.85rem', marginBottom: '0.4rem' }}>
              <span>Aptitude Accuracy</span>
              <span>{Math.round(stats?.avgAptitudeScore ?? 0)}%</span>
            </div>
            <div className="progress-track">
              <div className="progress-fill" style={{ width: `${Math.round(stats?.avgAptitudeScore ?? 0)}%` }} />
            </div>
          </div>

          <div>
            <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.85rem', marginBottom: '0.4rem' }}>
              <span>Mock Interviews Done</span>
              <span>{stats?.mockInterviewsCount ?? 0} sessions</span>
            </div>
            <div className="progress-track">
              <div
                className="progress-fill"
                style={{ width: `${Math.min(100, (stats?.mockInterviewsCount ?? 0) * 20)}%` }}
              />
            </div>
          </div>

          <div>
            <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.85rem', marginBottom: '0.4rem' }}>
              <span>Latest Resume ATS</span>
              <span>{stats?.latestAtsScore ?? 0}%</span>
            </div>
            <div className="progress-track">
              <div className="progress-fill" style={{ width: `${stats?.latestAtsScore ?? 0}%` }} />
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}