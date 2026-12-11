import React, { useEffect, useState } from 'react';
import { Compass, Send } from 'lucide-react';
import { api } from '../api/client';

const QUICK_PROMPTS = [
  'Create a 4-week study roadmap for TCS Digital & Infosys DSE.',
  'Should I focus more on Java Spring Boot or Python for campus placements?',
  'How do I explain my academic project effectively in a technical interview?',
];

export default function CareerGuidancePage() {
  const [query, setQuery] = useState('');
  const [messages, setMessages] = useState([
    {
      sender: 'ai',
      text: 'Hi! I am your PrepMate AI Career Mentor. Ask me about placement roadmaps, skill choices, project ideas, or off-campus strategies.',
    },
  ]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    api
      .getCareerHistory()
      .then((logs) => {
        if (logs && logs.length > 0) {
          const formatted = [];
          logs.forEach((log) => {
            formatted.push({ sender: 'user', text: log.userQuery });
            formatted.push({ sender: 'ai', text: log.aiResponse });
          });
          setMessages((prev) => [...prev, ...formatted]);
        }
      })
      .catch(() => {});
  }, []);

  const ask = async (textToSend) => {
    const prompt = (textToSend ?? query).trim();
    if (!prompt) return;

    setMessages((prev) => [...prev, { sender: 'user', text: prompt }]);
    setQuery('');
    setLoading(true);
    try {
      const res = await api.askCareerGuidance({ query: prompt });
      setMessages((prev) => [...prev, { sender: 'ai', text: res.aiResponse }]);
    } catch (err) {
      setMessages((prev) => [...prev, { sender: 'ai', text: `Error: ${err.message}` }]);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div>
      <div className="page-header">
        <div>
          <h1 className="page-title">AI Career Guidance</h1>
          <p className="page-subtitle">
            Get personalized placement roadmaps, tech stack advice, and interview strategy from Gemini AI.
          </p>
        </div>
      </div>

      <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.5rem', marginBottom: '1rem' }}>
        {QUICK_PROMPTS.map((p) => (
          <button key={p} className="btn btn-secondary" style={{ fontSize: '0.8rem' }} onClick={() => ask(p)}>
            <Compass size={14} /> {p}
          </button>
        ))}
      </div>

      <div className="chat-box" style={{ maxHeight: 480, marginBottom: '1rem' }}>
        {messages.map((m, idx) => (
          <div key={idx} className={`chat-msg ${m.sender}`}>
            {m.text}
          </div>
        ))}
        {loading && <div className="chat-msg ai">Generating career advice...</div>}
      </div>

      <form
        onSubmit={(e) => {
          e.preventDefault();
          ask();
        }}
        style={{ display: 'flex', gap: '0.65rem' }}
      >
        <input
          style={{ flex: 1 }}
          placeholder="Ask your career mentor anything..."
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          disabled={loading}
        />
        <button type="submit" className="btn btn-primary" disabled={loading || !query.trim()}>
          <Send size={16} /> Ask Mentor
        </button>
      </form>
    </div>
  );
}
