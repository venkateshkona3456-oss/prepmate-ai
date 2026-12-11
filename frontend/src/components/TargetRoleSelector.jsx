import React, { useState, useEffect } from 'react';
import { POPULAR_JOB_ROLES } from '../constants/jobRoles';

export default function TargetRoleSelector({ value, onChange, label = 'Target Role', required = true }) {
  const isKnownRole = POPULAR_JOB_ROLES.includes(value);
  const [selectedOption, setSelectedOption] = useState(
    !value || isKnownRole ? value || 'Software Engineer' : 'Other'
  );
  const [customRole, setCustomRole] = useState(isKnownRole ? '' : value || '');

  useEffect(() => {
    if (!value) return;
    if (POPULAR_JOB_ROLES.includes(value)) {
      setSelectedOption(value);
      setCustomRole('');
    } else {
      setSelectedOption('Other');
      setCustomRole(value);
    }
  }, [value]);

  const handleSelectChange = (e) => {
    const next = e.target.value;
    setSelectedOption(next);
    if (next === 'Other') {
      onChange(customRole);
    } else {
      setCustomRole('');
      onChange(next);
    }
  };

  const handleCustomChange = (e) => {
    const nextCustom = e.target.value;
    setCustomRole(nextCustom);
    onChange(nextCustom);
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
      <div className="form-group" style={{ marginBottom: 0 }}>
        {label && <label className="form-label">{label}</label>}
        <select value={selectedOption} onChange={handleSelectChange} required={required}>
          {POPULAR_JOB_ROLES.map((role) => (
            <option key={role} value={role}>
              {role}
            </option>
          ))}
          <option value="Other">Other</option>
        </select>
      </div>

      {selectedOption === 'Other' && (
        <div className="form-group" style={{ marginBottom: 0 }}>
          <label className="form-label">Custom Job Role</label>
          <input
            type="text"
            placeholder="Enter your custom job role (e.g., Embedded Systems Engineer)"
            value={customRole}
            onChange={handleCustomChange}
            required={required}
            minLength={2}
            maxLength={120}
          />
        </div>
      )}
    </div>
  );
}
