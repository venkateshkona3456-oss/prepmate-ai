const rawApiBase = (import.meta.env.VITE_API_BASE_URL || '/api').trim().replace(/\/+$/, '');
const API_BASE = rawApiBase === '/api' || rawApiBase.endsWith('/api') ? rawApiBase : `${rawApiBase}/api`;

function parseSafeJson(text) {
  if (!text) return null;
  try {
    return JSON.parse(text);
  } catch {
    return null;
  }
}

export async function apiRequest(path, options = {}) {
  const token = localStorage.getItem('prepmate_token');
  const headers = {
    'Content-Type': 'application/json',
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
    ...(options.headers || {}),
  };

  let response;
  try {
    response = await fetch(`${API_BASE}${path}`, {
      ...options,
      headers,
    });
  } catch (networkErr) {
    throw new Error('Cannot connect to backend API server. Please verify the API URL and server status.');
  }

  if (response.status === 401) {
    localStorage.removeItem('prepmate_token');
    localStorage.removeItem('prepmate_user');
    window.dispatchEvent(new Event('prepmate:unauthorized'));
  }

  const text = await response.text();
  const data = parseSafeJson(text);

  if (!response.ok) {
    if (response.status === 500 && !data) {
      throw new Error(
        'Backend API unreachable or returned an internal error (HTTP 500). Ensure the API service is running and connected to MySQL.'
      );
    }
    const message = data?.message || data?.error || (text && text.length < 200 ? text : null) || `Request failed (${response.status})`;
    throw new Error(message);
  }

  return data;
}

export const api = {
  // Auth & Profile
  register: (payload) => apiRequest('/auth/register', { method: 'POST', body: JSON.stringify(payload) }),
  login: (payload) => apiRequest('/auth/login', { method: 'POST', body: JSON.stringify(payload) }),
  me: () => apiRequest('/auth/me'),
  updateProfile: (payload) => apiRequest('/auth/profile', { method: 'PUT', body: JSON.stringify(payload) }),
  updateTargetRole: (targetRole) => apiRequest('/auth/target-role', { method: 'PATCH', body: JSON.stringify({ targetRole }) }),

  // Student Dashboard, Notifications & Progress
  getDashboard: () => apiRequest('/dashboard'),
  getProgress: () => apiRequest('/progress'),
  getNotifications: () => apiRequest('/notifications'),

  // Aptitude
  getAptitudeQuestions: (category) =>
    apiRequest(`/aptitude/questions${category && category !== 'ALL' ? `?category=${category}` : ''}`),
  submitAptitudeAttempt: (payload) =>
    apiRequest('/aptitude/attempt', { method: 'POST', body: JSON.stringify(payload) }),
  getAptitudeHistory: () => apiRequest('/aptitude/history'),

  // Coding
  getCodingProblems: (language) =>
    apiRequest(`/coding/problems${language && language !== 'ALL' ? `?language=${language}` : ''}`),
  submitCode: (payload) =>
    apiRequest('/coding/submit', { method: 'POST', body: JSON.stringify(payload) }),
  getCodingSubmissions: () => apiRequest('/coding/submissions'),

  // Company Prep
  getCompanyModules: (company) =>
    apiRequest(`/companies${company && company !== 'ALL' ? `?company=${company}` : ''}`),
  getCompanyCatalog: ({ category = 'ALL', search = '', difficulty = 'ALL', targetsOnly = false, page = 0, size = 24 } = {}) => {
    const params = new URLSearchParams({
      category,
      search,
      difficulty,
      targetsOnly: String(targetsOnly),
      page: String(page),
      size: String(size),
    });
    return apiRequest(`/companies/catalog?${params.toString()}`);
  },
  getCompanyDetail: (id) => apiRequest(`/companies/${id}`),
  toggleTargetCompany: (id) => apiRequest(`/companies/${id}/target`, { method: 'POST' }),
  toggleSaveQuestion: (questionId) => apiRequest(`/companies/questions/${questionId}/save`, { method: 'POST' }),
  getSavedQuestions: () => apiRequest('/companies/saved-questions'),
  markCompanyQuestionPracticed: (questionId) => apiRequest(`/companies/questions/${questionId}/practice`, { method: 'POST' }),
  createCompanyTask: (companyId, title, frequency = 'DAILY') =>
    apiRequest(`/companies/${companyId}/tasks`, { method: 'POST', body: JSON.stringify({ title, frequency }) }),
  toggleCompanyTask: (taskId) => apiRequest(`/companies/tasks/${taskId}/toggle`, { method: 'PATCH' }),
  deleteCompanyTask: (taskId) => apiRequest(`/companies/tasks/${taskId}`, { method: 'DELETE' }),

  // Daily & Admin-Assigned Tasks
  getDailyTasks: () => apiRequest('/tasks'),
  createDailyTask: (payload) => apiRequest('/tasks', { method: 'POST', body: JSON.stringify(payload) }),
  toggleDailyTask: (id) => apiRequest(`/tasks/${id}/toggle`, { method: 'PATCH' }),
  deleteDailyTask: (id) => apiRequest(`/tasks/${id}`, { method: 'DELETE' }),
  getAssignedTasks: () => apiRequest('/tasks/assigned'),
  toggleAssignedTask: (id) => apiRequest(`/tasks/assigned/${id}/toggle`, { method: 'PATCH' }),

  // AI Endpoints
  startMockInterview: (payload) =>
    apiRequest('/ai/interview/start', { method: 'POST', body: JSON.stringify(payload) }),
  replyMockInterview: (payload) =>
    apiRequest('/ai/interview/reply', { method: 'POST', body: JSON.stringify(payload) }),
  getInterviewHistory: () => apiRequest('/ai/interview/history'),
  analyzeResume: (payload) =>
    apiRequest('/ai/resume/analyze', { method: 'POST', body: JSON.stringify(payload) }),
  getResumeHistory: () => apiRequest('/ai/resume/history'),
  askCareerGuidance: (payload) =>
    apiRequest('/ai/career-guidance', { method: 'POST', body: JSON.stringify(payload) }),
  getCareerHistory: () => apiRequest('/ai/career-guidance/history'),

  // Admin Panel APIs
  adminGetOverview: () => apiRequest('/admin/overview'),
  adminGetCompanies: (category = 'ALL', search = '') => {
    const params = new URLSearchParams();
    if (category && category !== 'ALL') params.set('category', category);
    if (search) params.set('search', search);
    const qs = params.toString();
    return apiRequest(`/admin/companies${qs ? `?${qs}` : ''}`);
  },
  adminCreateCompany: (payload) => apiRequest('/admin/companies', { method: 'POST', body: JSON.stringify(payload) }),
  adminUpdateCompany: (id, payload) => apiRequest(`/admin/companies/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  adminDeleteCompany: (id) => apiRequest(`/admin/companies/${id}`, { method: 'DELETE' }),
  adminGetCompanyQuestions: (companyId) => apiRequest(`/admin/companies/${companyId}/questions`),
  adminCreateCompanyQuestion: (companyId, payload) =>
    apiRequest(`/admin/companies/${companyId}/questions`, { method: 'POST', body: JSON.stringify(payload) }),
  adminUpdateCompanyQuestion: (questionId, payload) =>
    apiRequest(`/admin/companies/questions/${questionId}`, { method: 'PUT', body: JSON.stringify(payload) }),
  adminDeleteCompanyQuestion: (questionId) =>
    apiRequest(`/admin/companies/questions/${questionId}`, { method: 'DELETE' }),
  adminGetCompanyTasks: (companyId) => apiRequest(`/admin/companies/${companyId}/tasks`),

  adminGetAptitude: () => apiRequest('/admin/aptitude'),
  adminCreateAptitude: (payload) => apiRequest('/admin/aptitude', { method: 'POST', body: JSON.stringify(payload) }),
  adminUpdateAptitude: (id, payload) => apiRequest(`/admin/aptitude/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  adminDeleteAptitude: (id) => apiRequest(`/admin/aptitude/${id}`, { method: 'DELETE' }),

  adminGetCoding: () => apiRequest('/admin/coding'),
  adminCreateCoding: (payload) => apiRequest('/admin/coding', { method: 'POST', body: JSON.stringify(payload) }),
  adminUpdateCoding: (id, payload) => apiRequest(`/admin/coding/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  adminDeleteCoding: (id) => apiRequest(`/admin/coding/${id}`, { method: 'DELETE' }),

  adminGetTasks: () => apiRequest('/admin/tasks'),
  adminCreateTask: (payload) => apiRequest('/admin/tasks', { method: 'POST', body: JSON.stringify(payload) }),
  adminUpdateTask: (id, payload) => apiRequest(`/admin/tasks/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  adminDeleteTask: (id) => apiRequest(`/admin/tasks/${id}`, { method: 'DELETE' }),

  adminGetNotifications: () => apiRequest('/admin/notifications'),
  adminCreateNotification: (payload) => apiRequest('/admin/notifications', { method: 'POST', body: JSON.stringify(payload) }),
  adminUpdateNotification: (id, payload) => apiRequest(`/admin/notifications/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  adminDeleteNotification: (id) => apiRequest(`/admin/notifications/${id}`, { method: 'DELETE' }),

  adminGetStudents: () => apiRequest('/admin/students'),
  adminGetStudentDetail: (id) => apiRequest(`/admin/students/${id}`),
  adminUpdateStudent: (id, payload) => apiRequest(`/admin/students/${id}`, { method: 'PATCH', body: JSON.stringify(payload) }),

  // 6 New Placement Preparation Features
  getDriveHistory: () => apiRequest('/features/drive/history'),
  startPlacementDrive: (payload) =>
    apiRequest('/features/drive/start', { method: 'POST', body: JSON.stringify(payload) }),
  submitDriveAptitude: (payload) =>
    apiRequest('/features/drive/aptitude', { method: 'POST', body: JSON.stringify(payload) }),
  submitDriveCoding: (payload) =>
    apiRequest('/features/drive/coding', { method: 'POST', body: JSON.stringify(payload) }),
  submitDriveTechnical: (payload) =>
    apiRequest('/features/drive/technical', { method: 'POST', body: JSON.stringify(payload) }),
  submitDriveHr: (payload) =>
    apiRequest('/features/drive/hr', { method: 'POST', body: JSON.stringify(payload) }),

  checkEligibility: (payload) =>
    apiRequest('/features/eligibility/check', { method: 'POST', body: JSON.stringify(payload) }),

  getProjectDefenseHistory: () => apiRequest('/features/project/history'),
  startProjectDefense: (payload) =>
    apiRequest('/features/project/start', { method: 'POST', body: JSON.stringify(payload) }),
  replyProjectDefense: (payload) =>
    apiRequest('/features/project/reply', { method: 'POST', body: JSON.stringify(payload) }),

  getAdaptiveAptitudeHistory: () => apiRequest('/features/adaptive-aptitude/history'),
  startAdaptiveAptitude: (payload) =>
    apiRequest('/features/adaptive-aptitude/start', { method: 'POST', body: JSON.stringify(payload) }),
  answerAdaptiveAptitude: (payload) =>
    apiRequest('/features/adaptive-aptitude/answer', { method: 'POST', body: JSON.stringify(payload) }),

  getGdHistory: () => apiRequest('/features/gd/history'),
  startGd: (payload) => apiRequest('/features/gd/start', { method: 'POST', body: JSON.stringify(payload) }),
  replyGd: (payload) => apiRequest('/features/gd/reply', { method: 'POST', body: JSON.stringify(payload) }),

  getRevisionOverview: () => apiRequest('/features/revision/overview'),
  markRevisionDone: (questionId) =>
    apiRequest(`/features/revision/mark/${questionId}`, { method: 'POST' }),
};
