import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import Layout from './components/Layout';
import AuthPage from './pages/AuthPage';
import DashboardPage from './pages/DashboardPage';
import AptitudePage from './pages/AptitudePage';
import CodingPage from './pages/CodingPage';
import MockInterviewPage from './pages/MockInterviewPage';
import ResumeAnalyzerPage from './pages/ResumeAnalyzerPage';
import CompaniesPage from './pages/CompaniesPage';
import CareerGuidancePage from './pages/CareerGuidancePage';
import DailyTasksPage from './pages/DailyTasksPage';
import ProgressPage from './pages/ProgressPage';
import AdminOverviewPage from './pages/admin/AdminOverviewPage';
import AdminCompaniesPage from './pages/admin/AdminCompaniesPage';
import AdminQuestionsPage from './pages/admin/AdminQuestionsPage';
import AdminTasksNotificationsPage from './pages/admin/AdminTasksNotificationsPage';
import AdminStudentsPage from './pages/admin/AdminStudentsPage';
import DriveSimulatorPage from './pages/DriveSimulatorPage';
import EligibilityCheckerPage from './pages/EligibilityCheckerPage';
import ProjectSimulatorPage from './pages/ProjectSimulatorPage';
import AdaptiveAptitudePage from './pages/AdaptiveAptitudePage';
import GroupDiscussionPage from './pages/GroupDiscussionPage';
import RevisionModePage from './pages/RevisionModePage';

function ProtectedRoutes() {
  const { user, isAdmin, loading } = useAuth();

  if (loading) {
    return (
      <div style={{ minHeight: '100vh', display: 'grid', placeItems: 'center' }}>
        Loading PrepMate AI...
      </div>
    );
  }

  if (!user) {
    return <AuthPage />;
  }

  return (
    <Layout>
      {isAdmin ? (
        <Routes>
          <Route path="/admin" element={<AdminOverviewPage />} />
          <Route path="/admin/companies" element={<AdminCompaniesPage />} />
          <Route path="/admin/questions" element={<AdminQuestionsPage />} />
          <Route path="/admin/tasks" element={<AdminTasksNotificationsPage />} />
          <Route path="/admin/students" element={<AdminStudentsPage />} />
          <Route path="*" element={<Navigate to="/admin" replace />} />
        </Routes>
      ) : (
        <Routes>
          <Route path="/" element={<DashboardPage />} />
          <Route path="/aptitude" element={<AptitudePage />} />
          <Route path="/coding" element={<CodingPage />} />
          <Route path="/interview" element={<MockInterviewPage />} />
          <Route path="/resume" element={<ResumeAnalyzerPage />} />
          <Route path="/companies" element={<CompaniesPage />} />
          <Route path="/career" element={<CareerGuidancePage />} />
          <Route path="/tasks" element={<DailyTasksPage />} />
          <Route path="/progress" element={<ProgressPage />} />
          <Route path="/drive-simulator" element={<DriveSimulatorPage />} />
          <Route path="/eligibility" element={<EligibilityCheckerPage />} />
          <Route path="/project-simulator" element={<ProjectSimulatorPage />} />
          <Route path="/adaptive-aptitude" element={<AdaptiveAptitudePage />} />
          <Route path="/gd-simulator" element={<GroupDiscussionPage />} />
          <Route path="/revision-mode" element={<RevisionModePage />} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      )}
    </Layout>
  );
}

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <ProtectedRoutes />
      </AuthProvider>
    </BrowserRouter>
  );
}
