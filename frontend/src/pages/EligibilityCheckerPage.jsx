import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import { CheckCircle2, AlertTriangle, XCircle, Search, ExternalLink, ArrowRight } from 'lucide-react';
import { api } from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function EligibilityCheckerPage() {
  const { user } = useAuth();
  const [cgpa, setCgpa] = useState('7.5');
  const [activeBacklogs, setActiveBacklogs] = useState('0');
  const [branch, setBranch] = useState(user?.branch || 'Computer Science');
  const [graduationYear, setGraduationYear] = useState(String(user?.graduationYear || 2026));
  const [category, setCategory] = useState('ALL');
  const [statusFilter, setStatusFilter] = useState('ALL');
  const [search, setSearch] = useState('');
  const [report, setReport] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleCheck = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      const data = await api.checkEligibility({
        cgpa: Number(cgpa),
        activeBacklogs: Number(activeBacklogs),
        branch: branch.trim(),
        graduationYear: Number(graduationYear),
        category,
      });
      setReport(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const filteredResults = (report?.results || []).filter((r) => {
    const matchStatus = statusFilter === 'ALL' || r.status === statusFilter;
    const q = search.trim().toLowerCase();
    const matchSearch = !q || r.companyName.toLowerCase().includes(q) || (r.fresherRoles || '').toLowerCase().includes(q);
    return matchStatus && matchSearch;
  });

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Company Eligibility Checker</h1>
          <p className="page-subtitle">
            Check which of our 300 Product-Based, Service-Based, and Startup companies you qualify for using your CGPA, active backlogs, branch, and graduation year.
          </p>
        </div>
      </div>

      {error && (
        <div className="card" style={{ marginBottom: '1rem', borderColor: 'rgba(239,68,68,0.4)' }}>
          <span style={{ color: '#fca5a5', fontSize: '0.88rem' }}>{error}</span>
        </div>
      )}

      <form className="card" onSubmit={handleCheck} style={{ marginBottom: '1.25rem' }}>
        <div className="grid grid-3" style={{ gap: '0.85rem', marginBottom: '0.9rem' }}>
          <div className="form-group" style={{ marginBottom: 0 }}>
            <label className="form-label">Current CGPA (0.0 – 10.0)</label>
            <input type="number" step="0.1" min="0" max="10" value={cgpa} onChange={(e) => setCgpa(e.target.value)} required />
          </div>
          <div className="form-group" style={{ marginBottom: 0 }}>
            <label className="form-label">Active Backlogs</label>
            <input type="number" min="0" max="20" value={activeBacklogs} onChange={(e) => setActiveBacklogs(e.target.value)} required />
          </div>
          <div className="form-group" style={{ marginBottom: 0 }}>
            <label className="form-label">Branch / Degree</label>
            <select value={branch} onChange={(e) => setBranch(e.target.value)}>
              <option value="Computer Science">Computer Science (CSE)</option>
              <option value="Information Technology">Information Technology (IT)</option>
              <option value="AI & Data Science">AI &amp; Data Science</option>
              <option value="Electronics & Communication">ECE (Circuital)</option>
              <option value="Electrical Engineering">EEE (Circuital)</option>
              <option value="Mechanical Engineering">Mechanical Engineering</option>
              <option value="Civil Engineering">Civil Engineering</option>
              <option value="MCA / BCA">MCA / BCA</option>
            </select>
          </div>
          <div className="form-group" style={{ marginBottom: 0 }}>
            <label className="form-label">Graduation Year</label>
            <input type="number" min="2020" max="2035" value={graduationYear} onChange={(e) => setGraduationYear(e.target.value)} required />
          </div>
          <div className="form-group" style={{ marginBottom: 0 }}>
            <label className="form-label">Company Category</label>
            <select value={category} onChange={(e) => setCategory(e.target.value)}>
              <option value="ALL">All 300 Companies</option>
              <option value="PRODUCT_BASED">Product-Based Top 100</option>
              <option value="SERVICE_BASED">Service-Based Top 100</option>
              <option value="STARTUPS">Startups Top 100</option>
            </select>
          </div>
          <div style={{ display: 'flex', alignItems: 'flex-end' }}>
            <button type="submit" className="btn btn-primary" style={{ width: '100%' }} disabled={loading}>
              <CheckCircle2 size={16} /> {loading ? 'Evaluating...' : 'Start Eligibility Check'}
            </button>
          </div>
        </div>
      </form>

      {report && (
        <div>
          <div className="grid grid-4" style={{ marginBottom: '1.15rem' }}>
            <div className="card stat-card">
              <div>
                <div className="stat-label">Checked Companies</div>
                <div className="stat-value">{report.summary.totalChecked}</div>
              </div>
            </div>
            <div className="card stat-card">
              <div>
                <div className="stat-label">Eligible</div>
                <div className="stat-value" style={{ color: '#34d399' }}>{report.summary.eligibleCount}</div>
              </div>
            </div>
            <div className="card stat-card">
              <div>
                <div className="stat-label">Borderline</div>
                <div className="stat-value" style={{ color: '#fbbf24' }}>{report.summary.borderlineCount}</div>
              </div>
            </div>
            <div className="card stat-card">
              <div>
                <div className="stat-label">Not Eligible</div>
                <div className="stat-value" style={{ color: '#f87171' }}>{report.summary.notEligibleCount}</div>
              </div>
            </div>
          </div>

          <div className="card" style={{ marginBottom: '1rem', padding: '0.85rem' }}>
            <div style={{ display: 'flex', gap: '0.75rem', flexWrap: 'wrap', alignItems: 'center', justifyContent: 'space-between' }}>
              <div className="tabs" style={{ marginBottom: 0 }}>
                {['ALL', 'ELIGIBLE', 'BORDERLINE', 'NOT_ELIGIBLE'].map((st) => (
                  <button
                    key={st}
                    type="button"
                    className={`tab-btn ${statusFilter === st ? 'active' : ''}`}
                    onClick={() => setStatusFilter(st)}
                  >
                    {st.replace('_', ' ')}
                  </button>
                ))}
              </div>
              <div style={{ position: 'relative', minWidth: 220 }}>
                <Search size={14} style={{ position: 'absolute', left: 10, top: 12, color: 'var(--text-dim)' }} />
                <input
                  style={{ width: '100%', paddingLeft: '2rem' }}
                  placeholder="Filter company..."
                  value={search}
                  onChange={(e) => setSearch(e.target.value)}
                />
              </div>
            </div>
          </div>

          <div className="grid grid-2">
            {filteredResults.slice(0, 60).map((item) => (
              <div className="card" key={item.companyId} style={{ display: 'flex', flexDirection: 'column', justifyContent: 'space-between', gap: '0.65rem' }}>
                <div>
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', gap: '0.5rem', marginBottom: '0.45rem' }}>
                    <strong>{item.companyName}</strong>
                    <span className={`badge ${item.status === 'ELIGIBLE' ? 'badge-success' : item.status === 'BORDERLINE' ? 'badge-warning' : 'badge-danger'}`}>
                      {item.status === 'ELIGIBLE' && <CheckCircle2 size={12} />}
                      {item.status === 'BORDERLINE' && <AlertTriangle size={12} />}
                      {item.status === 'NOT_ELIGIBLE' && <XCircle size={12} />}
                      {' '}{item.status.replace('_', ' ')}
                    </span>
                  </div>
                  <div style={{ fontSize: '0.8rem', color: 'var(--text-dim)', marginBottom: '0.45rem' }}>
                    {item.category.replace('_', ' ')} • Min CGPA ~{item.minCgpa}+ • Max Backlogs: {item.maxBacklogs}
                  </div>
                  {item.gapReasons?.length > 0 ? (
                    <div style={{ fontSize: '0.83rem', color: '#fca5a5' }}>
                      Gap: {item.gapReasons.join('; ')}
                    </div>
                  ) : (
                    <div style={{ fontSize: '0.83rem', color: '#6ee7b7' }}>
                      {item.metReasons.join(' • ')}
                    </div>
                  )}
                </div>

                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', borderTop: '1px solid var(--border)', paddingTop: '0.55rem' }}>
                  {item.careersPageUrl ? (
                    <a href={item.careersPageUrl} target="_blank" rel="noreferrer" style={{ fontSize: '0.8rem', color: 'var(--text-muted)', display: 'inline-flex', alignItems: 'center', gap: '0.25rem' }}>
                      Careers Page <ExternalLink size={12} />
                    </a>
                  ) : <span />}
                  <Link to={`/companies?open=${item.companyId}`} style={{ fontSize: '0.82rem', color: '#818cf8', fontWeight: 600, display: 'inline-flex', alignItems: 'center', gap: '0.25rem' }}>
                    Prepare <ArrowRight size={13} />
                  </Link>
                </div>
              </div>
            ))}
          </div>
          {filteredResults.length > 60 && (
            <p style={{ color: 'var(--text-dim)', fontSize: '0.84rem', marginTop: '0.85rem' }}>
              Showing top 60 of {filteredResults.length} matches. Use search above to find specific companies.
            </p>
          )}
        </div>
      )}
    </div>
  );
}
