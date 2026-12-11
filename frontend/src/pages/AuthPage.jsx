import React, { useState } from 'react';
import { Sparkles, CheckCircle2, ArrowRight, ShieldCheck, GraduationCap } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import TargetRoleSelector from '../components/TargetRoleSelector';

export default function AuthPage() {
  const { login, register, logout } = useAuth();
  const [mode, setMode] = useState('STUDENT_LOGIN'); // STUDENT_LOGIN | STUDENT_REGISTER | ADMIN_LOGIN
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const [form, setForm] = useState({
    fullName: '',
    email: '',
    password: '',
    college: '',
    branch: 'Computer Science',
    graduationYear: 2026,
    targetRole: 'Software Engineer',
  });

  const handleChange = (e) => {
    setForm((prev) => ({ ...prev, [e.target.name]: e.target.value }));
  };

  const switchMode = (nextMode) => {
    setMode(nextMode);
    setError('');
    if (nextMode === 'ADMIN_LOGIN') {
      setForm((prev) => ({ ...prev, email: '', password: '' }));
    } else {
      setForm((prev) => ({ ...prev, email: '', password: '' }));
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    if (mode === 'STUDENT_REGISTER' && (!form.targetRole || form.targetRole.trim().length < 2)) {
      setError('Please select or enter your target job role.');
      return;
    }
    setSubmitting(true);
    try {
      if (mode === 'STUDENT_REGISTER') {
        await register({
          ...form,
          targetRole: form.targetRole.trim(),
          graduationYear: Number(form.graduationYear) || 2026,
        });
      } else {
        const loggedUser = await login(form.email, form.password);
        if (mode === 'ADMIN_LOGIN' && loggedUser?.role?.toUpperCase() !== 'ADMIN') {
          logout();
          throw new Error('This account does not have Admin privileges.');
        }
      }
    } catch (err) {
      setError(err.message || 'Authentication failed. Please check your details.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="auth-wrapper">
      <div className="auth-hero">
        <div className="brand" style={{ fontSize: '1.4rem' }}>
          <div className="brand-icon" style={{ width: 42, height: 42 }}>
            <Sparkles size={22} />
          </div>
          <span>PrepMate AI</span>
        </div>
        <h1>
          Crack Campus Placements with{' '}
          <span style={{ color: '#818cf8' }}>AI-Guided Practice</span>
        </h1>
        <p style={{ color: 'var(--text-muted)', maxWidth: 520, fontSize: '1.05rem' }}>
          Complete Student & Admin placement platform for Aptitude, Java/Python/SQL Coding,
          Company-Specific Tracks, AI Mock Interviews, ATS Resume Analysis, and Progress Analytics.
        </p>

        <div className="auth-hero-list">
          {[
            'Role-Based Access: Student Practice Portal & Admin Control Panel',
            'Admin-Assigned Daily/Weekly Tasks, Points, Streaks & Achievement Badges',
            'Real-time AI Mock Interviews & Resume ATS Analyzer (Gemini)',
            'Dedicated TCS NQT, Infosys SP/DSE, Accenture & Custom Company Tracks',
          ].map((text) => (
            <div className="auth-hero-item" key={text}>
              <CheckCircle2 size={18} color="#10b981" />
              <span>{text}</span>
            </div>
          ))}
        </div>
      </div>

      <div className="auth-panel">
        <div className="auth-card">
          <div className="tabs" style={{ marginBottom: '1rem' }}>
            <button
              type="button"
              className={`tab-btn ${mode === 'STUDENT_LOGIN' ? 'active' : ''}`}
              onClick={() => switchMode('STUDENT_LOGIN')}
            >
              <GraduationCap size={14} /> Student Login
            </button>
            <button
              type="button"
              className={`tab-btn ${mode === 'STUDENT_REGISTER' ? 'active' : ''}`}
              onClick={() => switchMode('STUDENT_REGISTER')}
            >
              Register
            </button>
            <button
              type="button"
              className={`tab-btn ${mode === 'ADMIN_LOGIN' ? 'active' : ''}`}
              onClick={() => switchMode('ADMIN_LOGIN')}
            >
              <ShieldCheck size={14} /> Admin Login
            </button>
          </div>

          <div style={{ marginBottom: '1.15rem' }}>
            <h2 style={{ fontSize: '1.35rem', fontWeight: 700 }}>
              {mode === 'STUDENT_REGISTER'
                ? 'Create Student Account'
                : mode === 'ADMIN_LOGIN'
                  ? 'Admin Portal Sign In'
                  : 'Sign In to PrepMate AI'}
            </h2>
            <p style={{ color: 'var(--text-muted)', fontSize: '0.86rem', marginTop: '0.2rem' }}>
              {mode === 'STUDENT_REGISTER'
                ? 'Start your personalized placement preparation journey'
                : mode === 'ADMIN_LOGIN'
                  ? 'Manage companies, questions, tasks, notifications & student progress'
                  : 'Welcome back! Continue your daily streak.'}
            </p>
          </div>

          {error && (
            <div
              style={{
                background: 'var(--danger-soft)',
                border: '1px solid rgba(239,68,68,0.3)',
                color: '#fca5a5',
                padding: '0.7rem 0.9rem',
                borderRadius: 'var(--radius-sm)',
                fontSize: '0.86rem',
                marginBottom: '1rem',
              }}
            >
              {error}
            </div>
          )}

          <form onSubmit={handleSubmit}>
            {mode === 'STUDENT_REGISTER' && (
              <>
                <div className="form-group">
                  <label className="form-label">Full Name</label>
                  <input
                    name="fullName"
                    required
                    placeholder="e.g., Aarav Sharma"
                    value={form.fullName}
                    onChange={handleChange}
                  />
                </div>
                <div className="grid grid-2" style={{ gap: '0.75rem' }}>
                  <div className="form-group">
                    <label className="form-label">College</label>
                    <input
                      name="college"
                      placeholder="e.g., NIT Trichy"
                      value={form.college}
                      onChange={handleChange}
                    />
                  </div>
                  <div className="form-group">
                    <label className="form-label">Graduation Year</label>
                    <input
                      name="graduationYear"
                      type="number"
                      min="2020"
                      max="2035"
                      value={form.graduationYear}
                      onChange={handleChange}
                    />
                  </div>
                </div>
                <div style={{ marginBottom: '1rem' }}>
                  <TargetRoleSelector
                    label="Target Job Role"
                    value={form.targetRole}
                    onChange={(role) => setForm((prev) => ({ ...prev, targetRole: role }))}
                    required
                  />
                </div>
              </>
            )}

            <div className="form-group">
              <label className="form-label">Email Address</label>
              <input
                name="email"
                type="email"
                required
                placeholder={mode === 'ADMIN_LOGIN' ? 'admin@prepmate.ai' : 'student@college.edu'}
                value={form.email}
                onChange={handleChange}
              />
            </div>

            <div className="form-group">
              <label className="form-label">Password</label>
              <input
                name="password"
                type="password"
                required
                minLength={6}
                placeholder="••••••••"
                value={form.password}
                onChange={handleChange}
              />
            </div>

            <button
              type="submit"
              className="btn btn-primary"
              style={{ width: '100%', marginTop: '0.5rem' }}
              disabled={submitting}
            >
              {submitting
                ? 'Please wait...'
                : mode === 'STUDENT_REGISTER'
                  ? 'Create Student Account'
                  : mode === 'ADMIN_LOGIN'
                    ? 'Sign In as Admin'
                    : 'Sign In'}
              <ArrowRight size={16} />
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}
