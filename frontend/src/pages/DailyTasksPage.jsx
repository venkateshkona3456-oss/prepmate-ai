import React, { useEffect, useState } from 'react';
import { Plus, Trash2, CheckCircle2, Circle, Clock, ShieldCheck } from 'lucide-react';
import { api } from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function DailyTasksPage() {
  const { user, setUser } = useAuth();
  const [assignedTasks, setAssignedTasks] = useState([]);
  const [tasks, setTasks] = useState([]);
  const [title, setTitle] = useState('');
  const [category, setCategory] = useState('CODING');
  const [minutes, setMinutes] = useState(30);
  const [error, setError] = useState('');

  const syncStats = () => {
    api
      .getDashboard()
      .then((d) => {
        if (d && user) {
          const updated = { ...user, points: d.points, streakDays: d.streakDays, readinessScore: d.readinessScore };
          setUser(updated);
          localStorage.setItem('prepmate_user', JSON.stringify(updated));
        }
      })
      .catch(() => {});
  };

  const loadTasks = () => {
    setError('');
    api
      .getAssignedTasks()
      .then((data) => setAssignedTasks(data || []))
      .catch((err) => setError(err.message));

    api
      .getDailyTasks()
      .then((data) => setTasks(data || []))
      .catch((err) => setError(err.message));
  };

  useEffect(() => {
    loadTasks();
  }, []);

  const handleToggleAssigned = async (id) => {
    setError('');
    try {
      const updated = await api.toggleAssignedTask(id);
      setAssignedTasks((prev) =>
        prev.map((t) => (t.id === id ? { ...t, completed: updated.completed } : t))
      );
      syncStats();
    } catch (err) {
      setError(err.message);
    }
  };

  const handleAdd = async (e) => {
    e.preventDefault();
    if (title.trim().length < 2) {
      setError('Task title must be at least 2 characters.');
      return;
    }
    setError('');
    try {
      const created = await api.createDailyTask({
        title: title.trim(),
        category,
        estimatedMinutes: Number(minutes) || 30,
      });
      setTasks((prev) => [created, ...prev]);
      setTitle('');
    } catch (err) {
      setError(err.message);
    }
  };

  const handleToggle = async (id) => {
    setError('');
    try {
      const updated = await api.toggleDailyTask(id);
      setTasks((prev) => prev.map((t) => (t.id === id ? updated : t)));
      syncStats();
    } catch (err) {
      setError(err.message);
    }
  };

  const handleDelete = async (id) => {
    setError('');
    try {
      await api.deleteDailyTask(id);
      setTasks((prev) => prev.filter((t) => t.id !== id));
      syncStats();
    } catch (err) {
      setError(err.message);
    }
  };

  const totalCompleted =
    assignedTasks.filter((t) => t.completed).length + tasks.filter((t) => t.completed).length;
  const totalCount = assignedTasks.length + tasks.length;

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">Daily & Weekly Learning Tasks</h1>
          <p className="page-subtitle">
            Complete Admin-assigned goals and personal targets to earn points and keep your streak alive.
          </p>
        </div>
        <span className="badge badge-success" style={{ padding: '0.45rem 0.85rem', fontSize: '0.85rem' }}>
          {totalCompleted} / {totalCount} Completed
        </span>
      </div>

      {error && (
        <div className="card" style={{ marginBottom: '1rem', borderColor: 'rgba(239,68,68,0.4)' }}>
          <span style={{ color: '#fca5a5', fontSize: '0.88rem' }}>{error}</span>
        </div>
      )}

      {/* Admin Assigned Daily & Weekly Tasks */}
      <div style={{ marginBottom: '1.75rem' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', fontWeight: 700, marginBottom: '0.75rem' }}>
          <ShieldCheck size={18} color="#818cf8" /> Assigned by Placement Admin ({assignedTasks.length})
        </div>
        {assignedTasks.length === 0 ? (
          <div className="card">No Admin tasks assigned right now.</div>
        ) : (
          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.7rem' }}>
            {assignedTasks.map((task) => (
              <div
                key={task.id}
                className="card"
                onClick={() => handleToggleAssigned(task.id)}
                style={{
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'space-between',
                  gap: '1rem',
                  padding: '0.95rem 1.15rem',
                  cursor: 'pointer',
                  opacity: task.completed ? 0.78 : 1,
                }}
              >
                <div style={{ display: 'flex', alignItems: 'center', gap: '0.85rem' }}>
                  {task.completed ? <CheckCircle2 size={20} color="#10b981" /> : <Circle size={20} color="#64748b" />}
                  <div>
                    <div style={{ fontWeight: 600, textDecoration: task.completed ? 'line-through' : 'none' }}>
                      {task.title}
                    </div>
                    {task.description && (
                      <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)', marginTop: '0.15rem' }}>
                        {task.description}
                      </div>
                    )}
                    <div style={{ display: 'flex', gap: '0.45rem', marginTop: '0.35rem', flexWrap: 'wrap', alignItems: 'center' }}>
                      <span className="badge badge-accent">{task.frequency}</span>
                      <span className="badge badge-primary">{task.category}</span>
                      <span className="badge badge-success">+{task.points} pts</span>
                      <span style={{ fontSize: '0.78rem', color: 'var(--text-dim)', display: 'inline-flex', alignItems: 'center', gap: '0.25rem' }}>
                        <Clock size={12} /> {task.estimatedMinutes} mins
                      </span>
                    </div>
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Personal Study Tasks */}
      <h3 style={{ fontWeight: 700, marginBottom: '0.75rem' }}>My Personal Study Goals</h3>
      <form className="card" onSubmit={handleAdd} style={{ marginBottom: '1rem' }}>
        <div className="task-form-grid">
          <div className="form-group" style={{ marginBottom: 0 }}>
            <label className="form-label">Task Title</label>
            <input
              placeholder="e.g., Solve 3 Java Array problems"
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              required
            />
          </div>
          <div className="form-group" style={{ marginBottom: 0 }}>
            <label className="form-label">Category</label>
            <select value={category} onChange={(e) => setCategory(e.target.value)}>
              <option value="CODING">Coding</option>
              <option value="APTITUDE">Aptitude</option>
              <option value="SQL">SQL</option>
              <option value="INTERVIEW">Interview</option>
              <option value="RESUME">Resume</option>
            </select>
          </div>
          <div className="form-group" style={{ marginBottom: 0 }}>
            <label className="form-label">Minutes</label>
            <input
              type="number"
              min="5"
              max="240"
              value={minutes}
              onChange={(e) => setMinutes(e.target.value)}
            />
          </div>
          <button type="submit" className="btn btn-primary">
            <Plus size={16} /> Add Task
          </button>
        </div>
      </form>

      <div style={{ display: 'flex', flexDirection: 'column', gap: '0.7rem' }}>
        {tasks.length === 0 ? (
          <div className="card">No personal tasks yet. Add your first study goal above!</div>
        ) : (
          tasks.map((task) => (
            <div
              key={task.id}
              className="card"
              style={{
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'space-between',
                gap: '1rem',
                padding: '0.95rem 1.15rem',
                opacity: task.completed ? 0.72 : 1,
              }}
            >
              <div
                style={{ display: 'flex', alignItems: 'center', gap: '0.85rem', cursor: 'pointer', flex: 1 }}
                onClick={() => handleToggle(task.id)}
              >
                {task.completed ? (
                  <CheckCircle2 size={20} color="#10b981" />
                ) : (
                  <Circle size={20} color="#64748b" />
                )}
                <div>
                  <div
                    style={{
                      fontWeight: 600,
                      textDecoration: task.completed ? 'line-through' : 'none',
                    }}
                  >
                    {task.title}
                  </div>
                  <div style={{ display: 'flex', gap: '0.5rem', marginTop: '0.25rem', alignItems: 'center' }}>
                    <span className="badge badge-primary">{task.category}</span>
                    <span style={{ fontSize: '0.78rem', color: 'var(--text-dim)', display: 'inline-flex', alignItems: 'center', gap: '0.25rem' }}>
                      <Clock size={12} /> {task.estimatedMinutes} mins
                    </span>
                  </div>
                </div>
              </div>

              <button
                className="btn btn-danger"
                style={{ padding: '0.4rem 0.65rem' }}
                onClick={() => handleDelete(task.id)}
                title="Delete task"
              >
                <Trash2 size={15} />
              </button>
            </div>
          ))
        )}
      </div>
    </div>
  );
}
