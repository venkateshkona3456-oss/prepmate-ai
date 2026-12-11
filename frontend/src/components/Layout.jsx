import React, { useState } from 'react';
import { NavLink, useLocation } from 'react-router-dom';
import {
  LayoutDashboard,
  Brain,
  Code2,
  Mic,
  FileSearch,
  Building2,
  Compass,
  CheckSquare,
  TrendingUp,
  LogOut,
  Menu,
  X,
  Sparkles,
  Flame,
  ShieldCheck,
  Users,
  Bell,
  Trophy,
  Rocket,
  CheckCircle2,
  FolderGit2,
  Gauge,
  MessageSquare,
  RotateCcw,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';

const studentNavGroups = [
  {
    label: 'Overview',
    items: [
      { to: '/', label: 'Dashboard', icon: LayoutDashboard },
      { to: '/tasks', label: 'Daily & Weekly Tasks', icon: CheckSquare },
      { to: '/progress', label: 'Progress & Badges', icon: TrendingUp },
    ],
  },
  {
    label: 'Practice Arena',
    items: [
      { to: '/aptitude', label: 'Aptitude Practice', icon: Brain },
      { to: '/adaptive-aptitude', label: 'Adaptive Aptitude', icon: Gauge },
      { to: '/coding', label: 'Java / Python / SQL', icon: Code2 },
      { to: '/companies', label: 'Company Prep', icon: Building2 },
      { to: '/eligibility', label: 'Eligibility Checker', icon: CheckCircle2 },
      { to: '/revision-mode', label: 'Revision Mode', icon: RotateCcw },
    ],
  },
  {
    label: 'AI Mentors & Simulators',
    items: [
      { to: '/drive-simulator', label: 'Drive Simulator', icon: Rocket },
      { to: '/interview', label: 'AI Mock Interview', icon: Mic },
      { to: '/project-simulator', label: 'Project Defense AI', icon: FolderGit2 },
      { to: '/gd-simulator', label: 'GD Simulator', icon: MessageSquare },
      { to: '/resume', label: 'AI Resume Analyzer', icon: FileSearch },
      { to: '/career', label: 'AI Career Guidance', icon: Compass },
    ],
  },
];

const adminNavGroups = [
  {
    label: 'Admin Panel',
    items: [
      { to: '/admin', label: 'Overview & Reports', icon: LayoutDashboard },
      { to: '/admin/companies', label: 'Manage Companies', icon: Building2 },
      { to: '/admin/questions', label: 'Questions Bank', icon: Brain },
      { to: '/admin/tasks', label: 'Tasks & Notices', icon: Bell },
      { to: '/admin/students', label: 'Students & Streaks', icon: Users },
    ],
  },
];

export default function Layout({ children }) {
  const { user, isAdmin, logout } = useAuth();
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const location = useLocation();

  const navGroups = isAdmin ? adminNavGroups : studentNavGroups;

  const initials = (user?.fullName || 'User')
    .split(' ')
    .map((n) => n[0])
    .join('')
    .slice(0, 2)
    .toUpperCase();

  return (
    <div className="app-shell">
      <div
        className={`sidebar-backdrop ${sidebarOpen ? 'open' : ''}`}
        onClick={() => setSidebarOpen(false)}
      />

      <aside className={`sidebar ${sidebarOpen ? 'open' : ''}`}>
        <div className="sidebar-header">
          <div className="brand">
            <div className="brand-icon">
              <Sparkles size={18} />
            </div>
            <span>PrepMate AI</span>
          </div>
          <button
            className="mobile-menu-btn"
            onClick={() => setSidebarOpen(false)}
            aria-label="Close navigation"
          >
            <X size={18} />
          </button>
        </div>

        <nav className="sidebar-nav">
          {navGroups.map((group) => (
            <div key={group.label}>
              <div className="nav-section-label">{group.label}</div>
              {group.items.map((item) => {
                const Icon = item.icon;
                return (
                  <NavLink
                    key={item.to}
                    to={item.to}
                    end={item.to === '/' || item.to === '/admin'}
                    className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
                    onClick={() => setSidebarOpen(false)}
                  >
                    <Icon size={18} />
                    <span>{item.label}</span>
                  </NavLink>
                );
              })}
            </div>
          ))}
        </nav>

        <div className="sidebar-footer">
          <div className="user-chip">
            <div className="avatar">{initials}</div>
            <div className="user-meta">
              <div className="user-name">{user?.fullName || 'User'}</div>
              <div className="user-role">{isAdmin ? 'ADMIN' : user?.targetRole || 'Software Engineer'}</div>
            </div>
          </div>
          <button
            className="btn btn-secondary"
            style={{ padding: '0.45rem 0.6rem' }}
            onClick={logout}
            title="Logout"
          >
            <LogOut size={16} />
          </button>
        </div>
      </aside>

      <div className="main-area">
        <header className="topbar">
          <div className="topbar-left">
            <button
              className="mobile-menu-btn"
              onClick={() => setSidebarOpen(true)}
              aria-label="Open navigation"
            >
              <Menu size={20} />
            </button>
            <span style={{ fontSize: '0.9rem', color: 'var(--text-muted)', fontWeight: 500 }}>
              {isAdmin
                ? 'PrepMate AI • Placement Admin Control Panel'
                : location.pathname === '/'
                  ? 'Welcome back to your Placement Command Center'
                  : 'PrepMate AI • Placement Readiness Suite'}
            </span>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: '0.6rem', flexWrap: 'wrap' }}>
            {isAdmin ? (
              <span className="badge badge-primary">
                <ShieldCheck size={14} /> ADMIN ROLE
              </span>
            ) : (
              <>
                <span className="badge badge-warning">
                  <Flame size={14} /> {user?.streakDays || 1} Day Streak
                </span>
                <span className="badge badge-accent">
                  <Trophy size={14} /> {user?.points ?? 0} pts
                </span>
                <span className="badge badge-primary">
                  Readiness: {user?.readinessScore || 45}%
                </span>
              </>
            )}
          </div>
        </header>

        <main className="page-content">{children}</main>
      </div>
    </div>
  );
}
