import React, { useState } from 'react';
import { createClient } from '@supabase/supabase-js';

const supabaseUrl = import.meta.env.VITE_SUPABASE_URL as string | undefined;
const supabaseAnonKey = import.meta.env.VITE_SUPABASE_ANON_KEY as string | undefined;
const supabase = supabaseUrl && supabaseAnonKey ? createClient(supabaseUrl, supabaseAnonKey) : null;

interface ManagedUser {
  username: string;
  profileName: string;
  deviceUuid: string;
  studyHoursToday: number;
  status: 'active' | 'suspended';
}

export const App: React.FC = () => {
  const [tab, setTab] = useState<'overview' | 'users' | 'monitoring' | 'announcements'>('overview');
  const [users, setUsers] = useState<ManagedUser[]>([
    { username: 'aarav_netjrf', profileName: 'Aarav Sharma', deviceUuid: 'uuid-91a2-4c11', studyHoursToday: 3.5, status: 'active' },
    { username: 'sana_edu', profileName: 'Sana Khan', deviceUuid: 'uuid-54b8-8d20', studyHoursToday: 2.0, status: 'active' }
  ]);
  const [announcement, setAnnouncement] = useState('');
  const [announcements, setAnnouncements] = useState<string[]>([
    'WAVI v1.0.0 Phase 1-6 Foundation Live — Offline-First & Privacy-First.'
  ]);

  const toggleStatus = (username: string) => {
    setUsers((prev) =>
      prev.map((u) =>
        u.username === username ? { ...u, status: u.status === 'active' ? 'suspended' : 'active' } : u
      )
    );
  };

  return (
    <div style={{ maxWidth: 1080, margin: '0 auto', padding: 24 }}>
      <header style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 20 }}>
        <div>
          <h1 style={{ margin: 0, color: '#1E2920' }}>WAVI Admin Dashboard</h1>
          <p style={{ margin: '4px 0 0', fontSize: 13, color: '#5C6B5E' }}>
            Backend: {supabase ? 'Supabase Connected' : 'Local Preview (Set VITE_SUPABASE_URL & VITE_SUPABASE_ANON_KEY)'}
          </p>
        </div>
        <div style={{ display: 'flex', gap: 8 }}>
          {(['overview', 'users', 'monitoring', 'announcements'] as const).map((t) => (
            <button
              key={t}
              onClick={() => setTab(t)}
              style={{
                padding: '8px 14px',
                borderRadius: 12,
                border: '1px solid #718B68',
                background: tab === t ? '#718B68' : '#FFFFFF',
                color: tab === t ? '#FFFFFF' : '#1E2920',
                cursor: 'pointer',
                fontWeight: 600
              }}
            >
              {t.toUpperCase()}
            </button>
          ))}
        </div>
      </header>

      {tab === 'overview' && (
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(220px, 1fr))', gap: 16 }}>
          <div style={{ background: '#FFFFFF', padding: 18, borderRadius: 18, border: '1px solid #C5D7B9' }}>
            <div style={{ fontSize: 12, color: '#5C6B5E' }}>Registered Users</div>
            <div style={{ fontSize: 28, fontWeight: 700 }}>{users.length}</div>
          </div>
          <div style={{ background: '#FFFFFF', padding: 18, borderRadius: 18, border: '1px solid #C5D7B9' }}>
            <div style={{ fontSize: 12, color: '#5C6B5E' }}>Active Accounts</div>
            <div style={{ fontSize: 28, fontWeight: 700 }}>{users.filter((u) => u.status === 'active').length}</div>
          </div>
          <div style={{ background: '#FFFFFF', padding: 18, borderRadius: 18, border: '1px solid #C5D7B9' }}>
            <div style={{ fontSize: 12, color: '#5C6B5E' }}>Privacy Policy</div>
            <div style={{ fontSize: 16, fontWeight: 700, color: '#53694B' }}>No Hidden Camera Surveillance</div>
          </div>
        </div>
      )}

      {tab === 'users' && (
        <div style={{ background: '#FFFFFF', padding: 18, borderRadius: 18, border: '1px solid #C5D7B9' }}>
          <h2 style={{ marginTop: 0 }}>User & Device Management</h2>
          {users.map((u) => (
            <div key={u.username} style={{ display: 'flex', justifyContent: 'space-between', padding: '10px 0', borderBottom: '1px solid #F7F3E9' }}>
              <div>
                <strong>{u.profileName}</strong> (@{u.username}) — Device: {u.deviceUuid}
              </div>
              <button onClick={() => toggleStatus(u.username)} style={{ borderRadius: 8, padding: '6px 12px', cursor: 'pointer' }}>
                {u.status === 'active' ? 'Suspend' : 'Reactivate'}
              </button>
            </div>
          ))}
        </div>
      )}

      {tab === 'monitoring' && (
        <div style={{ background: '#FFFFFF', padding: 18, borderRadius: 18, border: '1px solid #C5D7B9' }}>
          <h2 style={{ marginTop: 0 }}>Consent-Based Study & Screen-Time Reports</h2>
          <p style={{ fontSize: 13, color: '#5C6B5E' }}>
            Shows only consented study duration, test scores, and declared exam proctoring summaries — never remote covert camera activation.
          </p>
          {users.map((u) => (
            <div key={u.username} style={{ padding: '8px 0', borderBottom: '1px solid #F7F3E9' }}>
              <strong>{u.profileName}</strong>: {u.studyHoursToday} hrs studied today
            </div>
          ))}
        </div>
      )}

      {tab === 'announcements' && (
        <div style={{ background: '#FFFFFF', padding: 18, borderRadius: 18, border: '1px solid #C5D7B9' }}>
          <h2 style={{ marginTop: 0 }}>Publish Announcements</h2>
          <div style={{ display: 'flex', gap: 8, marginBottom: 12 }}>
            <input
              value={announcement}
              onChange={(e) => setAnnouncement(e.target.value)}
              placeholder="Write announcement..."
              style={{ flex: 1, padding: 10, borderRadius: 10, border: '1px solid #C5D7B9' }}
            />
            <button
              onClick={() => {
                if (!announcement.trim()) return;
                setAnnouncements((prev) => [announcement.trim(), ...prev]);
                setAnnouncement('');
              }}
              style={{ padding: '10px 16px', borderRadius: 10, background: '#718B68', color: '#fff', border: 'none', cursor: 'pointer' }}
            >
              Post
            </button>
          </div>
          <ul>
            {announcements.map((a, i) => (
              <li key={i}>{a}</li>
            ))}
          </ul>
        </div>
      )}
    </div>
  );
};
