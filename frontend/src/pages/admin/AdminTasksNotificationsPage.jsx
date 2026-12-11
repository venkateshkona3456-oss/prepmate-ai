import React, { useEffect, useState } from 'react';
import { Plus, Pencil, Trash2, Bell, CheckSquare, X } from 'lucide-react';
import { api } from '../../api/client';

const EMPTY_TASK = {
  title: '',
  description: '',
  category: 'CODING',
  frequency: 'DAILY',
  estimatedMinutes: 30,
  points: 25,
  dueDate: new Date().toISOString().slice(0, 10),
  active: true,
};

const EMPTY_NOTICE = {
  title: '',
  company: 'ALL',
  message: '',
  priority: 'IMPORTANT',
  active: true,
};

export default function AdminTasksNotificationsPage() {
  const [tasks, setTasks] = useState([]);
  const [notices, setNotices] = useState([]);
  const [taskForm, setTaskForm] = useState(EMPTY_TASK);
  const [noticeForm, setNoticeForm] = useState(EMPTY_NOTICE);
  const [editingTaskId, setEditingTaskId] = useState(null);
  const [editingNoticeId, setEditingNoticeId] = useState(null);
  const [error, setError] = useState('');

  const loadAll = () => {
    api.adminGetTasks().then((d) => setTasks(d || [])).catch((e) => setError(e.message));
    api.adminGetNotifications().then((d) => setNotices(d || [])).catch((e) => setError(e.message));
  };

  useEffect(() => {
    loadAll();
  }, []);

  const saveTask = async (e) => {
    e.preventDefault();
    setError('');
    try {
      const payload = {
        ...taskForm,
        estimatedMinutes: Number(taskForm.estimatedMinutes) || 30,
        points: Number(taskForm.points) || 20,
      };
      if (editingTaskId) {
        await api.adminUpdateTask(editingTaskId, payload);
      } else {
        await api.adminCreateTask(payload);
      }
      setTaskForm(EMPTY_TASK);
      setEditingTaskId(null);
      loadAll();
    } catch (err) {
      setError(err.message);
    }
  };

  const saveNotice = async (e) => {
    e.preventDefault();
    setError('');
    try {
      if (editingNoticeId) {
        await api.adminUpdateNotification(editingNoticeId, noticeForm);
      } else {
        await api.adminCreateNotification(noticeForm);
      }
      setNoticeForm(EMPTY_NOTICE);
      setEditingNoticeId(null);
      loadAll();
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Tasks & Placement Notifications</h1>
          <p className="page-subtitle">
            Assign Daily/Weekly tasks (tracked per student) and publish placement alerts to all students.
          </p>
        </div>
      </div>

      {error && (
        <div className="card" style={{ marginBottom: '1rem', borderColor: 'rgba(239,68,68,0.4)' }}>
          <span style={{ color: '#fca5a5', fontSize: '0.88rem' }}>{error}</span>
        </div>
      )}

      <div className="grid grid-2">
        {/* Daily & Weekly Tasks */}
        <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          <form className="card" onSubmit={saveTask}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontWeight: 700 }}>
                <CheckSquare size={18} color="#34d399" /> {editingTaskId ? 'Edit Assigned Task' : 'Create Daily / Weekly Task'}
              </div>
              {editingTaskId && (
                <button
                  type="button"
                  className="btn btn-secondary"
                  style={{ padding: '0.35rem 0.65rem', fontSize: '0.8rem' }}
                  onClick={() => {
                    setEditingTaskId(null);
                    setTaskForm(EMPTY_TASK);
                  }}
                >
                  <X size={14} /> Cancel
                </button>
              )}
            </div>

            <div className="form-group">
              <label className="form-label">Task Title</label>
              <input value={taskForm.title} onChange={(e) => setTaskForm({ ...taskForm, title: e.target.value })} placeholder="e.g., Solve 2 Java Array Problems" required />
            </div>

            <div className="form-group">
              <label className="form-label">Description</label>
              <textarea rows={2} value={taskForm.description} onChange={(e) => setTaskForm({ ...taskForm, description: e.target.value })} />
            </div>

            <div className="grid grid-2" style={{ gap: '0.65rem' }}>
              <div className="form-group">
                <label className="form-label">Frequency</label>
                <select value={taskForm.frequency} onChange={(e) => setTaskForm({ ...taskForm, frequency: e.target.value })}>
                  <option value="DAILY">DAILY</option>
                  <option value="WEEKLY">WEEKLY</option>
                </select>
              </div>
              <div className="form-group">
                <label className="form-label">Category</label>
                <select value={taskForm.category} onChange={(e) => setTaskForm({ ...taskForm, category: e.target.value })}>
                  <option value="CODING">CODING</option>
                  <option value="APTITUDE">APTITUDE</option>
                  <option value="SQL">SQL</option>
                  <option value="INTERVIEW">INTERVIEW</option>
                  <option value="RESUME">RESUME</option>
                  <option value="COMPANY">COMPANY</option>
                </select>
              </div>
              <div className="form-group">
                <label className="form-label">Minutes</label>
                <input type="number" min="5" max="480" value={taskForm.estimatedMinutes} onChange={(e) => setTaskForm({ ...taskForm, estimatedMinutes: e.target.value })} />
              </div>
              <div className="form-group">
                <label className="form-label">Reward Points</label>
                <input type="number" min="5" max="500" value={taskForm.points} onChange={(e) => setTaskForm({ ...taskForm, points: e.target.value })} />
              </div>
            </div>

            <div className="form-group">
              <label className="form-label">Due Date</label>
              <input type="date" value={taskForm.dueDate} onChange={(e) => setTaskForm({ ...taskForm, dueDate: e.target.value })} />
            </div>

            <button type="submit" className="btn btn-primary">
              <Plus size={16} /> {editingTaskId ? 'Update Task' : 'Assign to Students'}
            </button>
          </form>

          {tasks.map((t) => (
            <div className="card" key={t.id}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: '0.5rem' }}>
                <div>
                  <div style={{ fontWeight: 700 }}>{t.title}</div>
                  <div style={{ display: 'flex', gap: '0.4rem', flexWrap: 'wrap', marginTop: '0.35rem' }}>
                    <span className="badge badge-accent">{t.frequency}</span>
                    <span className="badge badge-primary">{t.category}</span>
                    <span className="badge badge-success">+{t.points} pts</span>
                    <span className="badge badge-warning">
                      Done: {t.completedCount ?? 0}/{t.totalStudents ?? 0}
                    </span>
                  </div>
                </div>
                <div style={{ display: 'flex', gap: '0.4rem' }}>
                  <button
                    className="btn btn-secondary"
                    style={{ padding: '0.35rem 0.6rem' }}
                    onClick={() => {
                      setEditingTaskId(t.id);
                      setTaskForm({
                        title: t.title,
                        description: t.description || '',
                        category: t.category,
                        frequency: t.frequency,
                        estimatedMinutes: t.estimatedMinutes || 30,
                        points: t.points || 20,
                        dueDate: t.dueDate || new Date().toISOString().slice(0, 10),
                        active: t.active !== false,
                      });
                    }}
                  >
                    <Pencil size={13} />
                  </button>
                  <button
                    className="btn btn-danger"
                    style={{ padding: '0.35rem 0.6rem' }}
                    onClick={() => api.adminDeleteTask(t.id).then(loadAll).catch((e) => setError(e.message))}
                  >
                    <Trash2 size={13} />
                  </button>
                </div>
              </div>
              {t.description && (
                <p style={{ color: 'var(--text-muted)', fontSize: '0.84rem', marginTop: '0.5rem' }}>{t.description}</p>
              )}
            </div>
          ))}
        </div>

        {/* Placement Notifications */}
        <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          <form className="card" onSubmit={saveNotice}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontWeight: 700 }}>
                <Bell size={18} color="#fbbf24" /> {editingNoticeId ? 'Edit Notification' : 'Publish Placement Notification'}
              </div>
              {editingNoticeId && (
                <button
                  type="button"
                  className="btn btn-secondary"
                  style={{ padding: '0.35rem 0.65rem', fontSize: '0.8rem' }}
                  onClick={() => {
                    setEditingNoticeId(null);
                    setNoticeForm(EMPTY_NOTICE);
                  }}
                >
                  <X size={14} /> Cancel
                </button>
              )}
            </div>

            <div className="form-group">
              <label className="form-label">Notification Title</label>
              <input value={noticeForm.title} onChange={(e) => setNoticeForm({ ...noticeForm, title: e.target.value })} placeholder="e.g., Accenture Campus Drive Registration" required />
            </div>

            <div className="grid grid-2" style={{ gap: '0.65rem' }}>
              <div className="form-group">
                <label className="form-label">Company</label>
                <input value={noticeForm.company} onChange={(e) => setNoticeForm({ ...noticeForm, company: e.target.value })} placeholder="ALL / TCS / INFOSYS" />
              </div>
              <div className="form-group">
                <label className="form-label">Priority</label>
                <select value={noticeForm.priority} onChange={(e) => setNoticeForm({ ...noticeForm, priority: e.target.value })}>
                  <option value="INFO">INFO</option>
                  <option value="IMPORTANT">IMPORTANT</option>
                  <option value="URGENT">URGENT</option>
                </select>
              </div>
            </div>

            <div className="form-group">
              <label className="form-label">Message</label>
              <textarea rows={3} value={noticeForm.message} onChange={(e) => setNoticeForm({ ...noticeForm, message: e.target.value })} required />
            </div>

            <button type="submit" className="btn btn-primary">
              <Plus size={16} /> {editingNoticeId ? 'Update Notice' : 'Publish Notification'}
            </button>
          </form>

          {notices.map((n) => (
            <div className="card" key={n.id}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: '0.5rem' }}>
                <div>
                  <div style={{ fontWeight: 700 }}>{n.title}</div>
                  <div style={{ display: 'flex', gap: '0.4rem', marginTop: '0.35rem' }}>
                    <span className="badge badge-accent">{n.company}</span>
                    <span className={`badge ${n.priority === 'URGENT' ? 'badge-danger' : 'badge-warning'}`}>
                      {n.priority}
                    </span>
                  </div>
                </div>
                <div style={{ display: 'flex', gap: '0.4rem' }}>
                  <button
                    className="btn btn-secondary"
                    style={{ padding: '0.35rem 0.6rem' }}
                    onClick={() => {
                      setEditingNoticeId(n.id);
                      setNoticeForm({
                        title: n.title,
                        company: n.company || 'ALL',
                        message: n.message,
                        priority: n.priority || 'INFO',
                        active: n.active !== false,
                      });
                    }}
                  >
                    <Pencil size={13} />
                  </button>
                  <button
                    className="btn btn-danger"
                    style={{ padding: '0.35rem 0.6rem' }}
                    onClick={() => api.adminDeleteNotification(n.id).then(loadAll).catch((e) => setError(e.message))}
                  >
                    <Trash2 size={13} />
                  </button>
                </div>
              </div>
              <p style={{ color: 'var(--text-muted)', fontSize: '0.86rem', marginTop: '0.55rem' }}>{n.message}</p>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
