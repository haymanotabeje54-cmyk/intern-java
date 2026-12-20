import { useState, type FormEvent } from 'react';
import { Save, KeyRound } from 'lucide-react';
import { api } from '../api';
import type { AuthenticatedUser } from '../types';

interface AccountViewProps {
  user: AuthenticatedUser;
  onProfileUpdated: (user: AuthenticatedUser) => void;
  onPasswordChanged: () => void;
}

export function AccountView({
  user,
  onProfileUpdated,
  onPasswordChanged,
}: AccountViewProps) {
  const [name, setName] = useState(user.name || '');
  const [email, setEmail] = useState(user.email || '');
  const [profileMsg, setProfileMsg] = useState<{ type: 'success' | 'error'; text: string } | null>(null);

  const [currentPassword, setCurrentPassword] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [passwordMsg, setPasswordMsg] = useState<{ type: 'success' | 'error'; text: string } | null>(null);

  async function handleSaveProfile(e: FormEvent) {
    e.preventDefault();
    setProfileMsg(null);
    try {
      const updated = await api.updateProfile(name.trim(), email.trim());
      onProfileUpdated(updated);
      setProfileMsg({ type: 'success', text: 'Profile updated successfully.' });
    } catch (err) {
      setProfileMsg({
        type: 'error',
        text: err instanceof Error ? err.message : 'Unable to update profile.',
      });
    }
  }

  async function handleChangePassword(e: FormEvent) {
    e.preventDefault();
    setPasswordMsg(null);
    if (newPassword !== confirmPassword) {
      setPasswordMsg({ type: 'error', text: 'New password and confirmation do not match.' });
      return;
    }
    try {
      await api.changePassword(currentPassword, newPassword);
      setCurrentPassword('');
      setNewPassword('');
      setConfirmPassword('');
      onPasswordChanged();
    } catch (err) {
      setPasswordMsg({
        type: 'error',
        text: err instanceof Error ? err.message : 'Unable to change password.',
      });
    }
  }

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '1.25rem' }}>
      <div className="page-header" style={{ marginBottom: 0 }}>
        <div>
          <div className="page-eyebrow">Preferences</div>
          <h1 className="page-title">Account Settings</h1>
          <p className="page-desc">
            Update your profile information or change your account password.
          </p>
        </div>
      </div>

      <div className="card">
        <h2 className="section-title">Profile Information</h2>
        <form onSubmit={handleSaveProfile} className="form-grid">
          <div className="field">
            <label className="field-label">Full Name</label>
            <input
              type="text"
              className="input"
              value={name}
              onChange={(e) => setName(e.target.value)}
              required
            />
          </div>
          <div className="field">
            <label className="field-label">Email Address</label>
            <input
              type="email"
              className="input"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
            />
          </div>
          <div className="field">
            <label className="field-label">Role</label>
            <input
              type="text"
              className="input"
              value={user.role || 'Standard User'}
              disabled
            />
          </div>
          <button type="submit" className="btn btn-primary">
            <Save size={15} />
            <span>Save Profile</span>
          </button>
        </form>
        {profileMsg && (
          <div
            className={`alert ${profileMsg.type === 'success' ? 'alert-success' : 'alert-error'}`}
            style={{ marginTop: '1rem' }}
          >
            <span>{profileMsg.text}</span>
          </div>
        )}
      </div>

      <div className="card">
        <h2 className="section-title">Change Password</h2>
        <form onSubmit={handleChangePassword} className="form-grid">
          <div className="field">
            <label className="field-label">Current Password</label>
            <input
              type="password"
              className="input"
              placeholder="Current password"
              value={currentPassword}
              onChange={(e) => setCurrentPassword(e.target.value)}
              required
            />
          </div>
          <div className="field">
            <label className="field-label">New Password</label>
            <input
              type="password"
              className="input"
              placeholder="New password"
              value={newPassword}
              onChange={(e) => setNewPassword(e.target.value)}
              required
            />
          </div>
          <div className="field">
            <label className="field-label">Confirm New Password</label>
            <input
              type="password"
              className="input"
              placeholder="Confirm new password"
              value={confirmPassword}
              onChange={(e) => setConfirmPassword(e.target.value)}
              required
            />
          </div>
          <button type="submit" className="btn btn-primary">
            <KeyRound size={15} />
            <span>Change Password</span>
          </button>
        </form>
        {passwordMsg && (
          <div
            className={`alert ${passwordMsg.type === 'success' ? 'alert-success' : 'alert-error'}`}
            style={{ marginTop: '1rem' }}
          >
            <span>{passwordMsg.text}</span>
          </div>
        )}
      </div>
    </div>
  );
}

