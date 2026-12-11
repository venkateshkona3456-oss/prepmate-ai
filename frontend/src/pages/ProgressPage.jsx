import React, { useEffect, useState } from 'react';
import { TrendingUp, Award, Code2, Brain, Mic, FileSearch, Save, UserCheck, Trophy, Flame } from 'lucide-react';
import { api } from '../api/client';
import { useAuth } from '../context/AuthContext';
import TargetRoleSelector from '../components/TargetRoleSelector';

export default function ProgressPage() {
  const { user, setUser } = useAuth();
  const [data, setData] = useState(null);
  const [saving, setSaving] = useState(false);
  const [saveMsg, setSaveMsg] = useState('');
  const [profile, setProfile] = useState({
    fullName: user?.fullName || '',
    college: user?.college || '',
    branch: user?.branch || 'Computer Science',
    graduationYear: user?.graduationYear || 2026,
    targetRole: user?.targetRole || 'Software Engineer',
    targetCompanies: user?.targetCompanies || 'TCS, Infosys, Accenture',
  });

  useEffect(() => {
    api
      .getProgress()
      .then((res) => {
        setData(res);
        if (res && user) {
          const updated = {
            ...user,
            readinessScore: res.readinessScore ?? user.readinessScore,
            points: res.points ?? user.points,
            streakDays: res.streakDays ?? user.streakDays,
          };
          setUser(updated);
          localStorage.setItem('prepmate_user', JSON.stringify(updated));
        }
      })
      .catch(() => setData(null));
  }, []);

  const handleSaveProfile = async (e) => {
    e.preventDefault();
    setSaving(true);
    setSaveMsg('');
    try {
      const updated = await api.updateProfile({
        ...profile,
        graduationYear: Number(profile.graduationYear) || 2026,
      });
      setUser(updated);
      localStorage.setItem('prepmate_user', JSON.stringify(updated));
      setSaveMsg('Profile & placement targets updated!');
    } catch (err) {
      setSaveMsg(`Error: ${err.message}`);
    } finally {
      setSaving(false);
    }
  };

  const readiness = data?.readinessScore ?? user?.readinessScore ?? 45;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Progress Tracking, Badges & Profile</h1>
          <p className="page-subtitle">
            Track your readiness score, points, streaks, achievement badges, and placement targets.
          </p>
        </div>
      </div>

      <div className="grid grid-4" style={{ marginBottom: '1.5rem' }}>
        <div className="card stat-card">
          <div>
            <div className="stat-label">Overall Readiness</div>
            <div className="stat-value">{readiness}%</div>
          </div>
          <div className="stat-icon" style={{ background: 'var(--primary-soft)', color: '#818cf8' }}>
            <TrendingUp size={20} />
          </div>
        </div>

        <div className="card stat-card">
          <div>
            <div className="stat-label">Points & Streak</div>
            <div className="stat-value">{data?.points ?? user?.points ?? 0} pts</div>
            <div style={{ fontSize: '0.78rem', color: 'var(--text-dim)', display: 'flex', alignItems: 'center', gap: '0.25rem' }}>
              <Flame size={12} color="#fbbf24" /> {data?.streakDays ?? user?.streakDays ?? 1} Day Streak
            </div>
          </div>
          <div className="stat-icon" style={{ background: 'var(--warning-soft)', color: '#fbbf24' }}>
            <Trophy size={20} />
          </div>
        </div>

        <div className="card stat-card">
          <div>
            <div className="stat-label">Aptitude & Coding</div>
            <div className="stat-value">
              {(data?.aptitudeAttemptsCount ?? 0) + (data?.codingSubmissionsCount ?? 0)}
            </div>
            <div style={{ fontSize: '0.78rem', color: 'var(--text-dim)' }}>
              {data?.aptitudeAttemptsCount ?? 0} Apt • {data?.codingSubmissionsCount ?? 0} Code
            </div>
          </div>
          <div className="stat-icon" style={{ background: 'var(--success-soft)', color: '#34d399' }}>
            <Code2 size={20} />
          </div>
        </div>

        <div className="card stat-card">
          <div>
            <div className="stat-label">Mock Interviews</div>
            <div className="stat-value">{data?.mockInterviewsCount ?? 0}</div>
          </div>
          <div className="stat-icon" style={{ background: 'var(--accent-soft)', color: '#22d3ee' }}>
            <Mic size={20} />
          </div>
        </div>
      </div>

      {/* Achievements & Badges */}
      <div className="card" style={{ marginBottom: '1.5rem' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '1rem', fontWeight: 700 }}>
          <Trophy size={18} color="#fbbf24" /> Earned Badges & Achievements ({data?.achievements?.length ?? 0})
        </div>
        {!data?.achievements?.length ? (
          <p style={{ color: 'var(--text-muted)', fontSize: '0.88rem' }}>
            Keep practicing! Badges unlock automatically at milestones like 80%+ Aptitude, 3+ Coding submissions, 3-day & 7-day streaks, AI Mock Interviews, and 100+ points.
          </p>
        ) : (
          <div className="grid grid-3">
            {data.achievements.map((b) => (
              <div
                key={b.id || b.badgeCode}
                style={{
                  padding: '0.85rem',
                  borderRadius: 'var(--radius-sm)',
                  background: 'var(--bg-input)',
                  border: '1px solid rgba(245,158,11,0.3)',
                }}
              >
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.35rem' }}>
                  <strong style={{ fontSize: '0.92rem' }}>{b.badgeTitle}</strong>
                  <span className="badge badge-warning">+{b.pointsBonus} pts</span>
                </div>
                <p style={{ color: 'var(--text-muted)', fontSize: '0.82rem' }}>{b.description}</p>
              </div>
            ))}
          </div>
        )}
      </div>

      <div className="grid grid-2" style={{ marginBottom: '1.5rem' }}>
        <div className="card">
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '1rem', fontWeight: 700 }}>
            <Award size={18} color="#818cf8" /> Skill Area Breakdown
          </div>

          <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
            {[
              { label: 'Aptitude Average Score', value: Math.round(data?.avgAptitudeScore ?? 0) },
              { label: 'Coding Average Score', value: Math.round(data?.avgCodingScore ?? 0) },
              { label: 'Mock Interview Average', value: Math.round(data?.avgInterviewScore ?? 0) },
              { label: 'Latest Resume ATS Score', value: data?.latestAtsScore ?? 0 },
            ].map((metric) => (
              <div key={metric.label}>
                <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.86rem', marginBottom: '0.35rem' }}>
                  <span>{metric.label}</span>
                  <strong>{metric.value}%</strong>
                </div>
                <div className="progress-track">
                  <div className="progress-fill" style={{ width: `${metric.value}%` }} />
                </div>
              </div>
            ))}
          </div>
        </div>

        <div className="card">
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '1rem', fontWeight: 700 }}>
            <FileSearch size={18} color="#22d3ee" /> Recent Activity
          </div>
          {!data?.recentAttempts || data.recentAttempts.length === 0 ? (
            <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem' }}>
              Complete an aptitude test, coding challenge, or mock interview to see your activity history here.
            </p>
          ) : (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '0.65rem' }}>
              {data.recentAttempts.map((item, idx) => (
                <div
                  key={idx}
                  style={{
                    display: 'flex',
                    justifyContent: 'space-between',
                    padding: '0.65rem 0.85rem',
                    borderRadius: 'var(--radius-sm)',
                    background: 'var(--bg-input)',
                    border: '1px solid var(--border)',
                    fontSize: '0.88rem',
                  }}
                >
                  <span>{item.label}</span>
                  <span className="badge badge-primary">{item.score}</span>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>

      {/* Student Profile & Target Settings */}
      <form className="card" onSubmit={handleSaveProfile}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', marginBottom: '1rem', fontWeight: 700 }}>
          <UserCheck size={18} color="#34d399" /> Student Profile & Placement Targets
        </div>
        <div className="grid grid-3" style={{ gap: '0.85rem' }}>
          <div className="form-group">
            <label className="form-label">Full Name</label>
            <input
              value={profile.fullName}
              onChange={(e) => setProfile({ ...profile, fullName: e.target.value })}
              required
            />
          </div>
          <div className="form-group">
            <label className="form-label">College</label>
            <input
              value={profile.college}
              onChange={(e) => setProfile({ ...profile, college: e.target.value })}
            />
          </div>
          <div className="form-group">
            <label className="form-label">Branch</label>
            <input
              value={profile.branch}
              onChange={(e) => setProfile({ ...profile, branch: e.target.value })}
            />
          </div>
          <div className="form-group">
            <label className="form-label">Graduation Year</label>
            <input
              type="number"
              min="2020"
              max="2035"
              value={profile.graduationYear}
              onChange={(e) => setProfile({ ...profile, graduationYear: e.target.value })}
            />
          </div>
          <TargetRoleSelector
            label="Target Role"
            value={profile.targetRole}
            onChange={(role) => setProfile({ ...profile, targetRole: role })}
            required
          />
          <div className="form-group">
            <label className="form-label">Target Companies</label>
            <input
              value={profile.targetCompanies}
              onChange={(e) => setProfile({ ...profile, targetCompanies: e.target.value })}
            />
          </div>
        </div>
        <div style={{ display: 'flex', alignItems: 'center', gap: '1rem', marginTop: '0.5rem' }}>
          <button type="submit" className="btn btn-primary" disabled={saving}>
            <Save size={15} /> {saving ? 'Saving...' : 'Save Profile'}
          </button>
          {saveMsg && (
            <span style={{ fontSize: '0.86rem', color: saveMsg.startsWith('Error') ? '#fca5a5' : '#6ee7b7' }}>
              {saveMsg}
            </span>
          )}
        </div>
      </form>
    </div>
  );
}
