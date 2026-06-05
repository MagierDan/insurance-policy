import { useState } from 'react';
import { Link } from 'react-router-dom';
import type { PolicyFormData } from '../types/InsurancePolicy';

interface PolicyFormProps {
  initialData?: PolicyFormData;
  onSubmit: (data: PolicyFormData) => Promise<void>;
  submitLabel: string;
}

export function PolicyForm({ initialData, onSubmit, submitLabel }: PolicyFormProps) {
  const [formData, setFormData] = useState<PolicyFormData>(
    initialData ?? { name: '', status: 'ACTIVE', startDate: '', endDate: '' }
  );
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError(null);
    setSubmitting(true);
    try {
      await onSubmit(formData);
    } catch (err) {
      setError(err instanceof Error ? err.message : /* istanbul ignore next -- defensive */ 'An error occurred');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <form onSubmit={handleSubmit} className="policy-form" data-testid="policy-form">
      {error && <div className="form-error" data-testid="form-error" role="alert">{error}</div>}

      <div className="field">
        <label htmlFor="name">Policy Name</label>
        <input
          id="name"
          type="text"
          placeholder="e.g. Home Insurance"
          value={formData.name}
          onChange={(e) => setFormData({ ...formData, name: e.target.value })}
          data-testid="input-name"
        />
      </div>

      <div className="field">
        <label htmlFor="status">Status</label>
        <select
          id="status"
          value={formData.status}
          onChange={(e) => setFormData({ ...formData, status: e.target.value as 'ACTIVE' | 'INACTIVE' })}
          data-testid="input-status"
        >
          <option value="ACTIVE">Active</option>
          <option value="INACTIVE">Inactive</option>
        </select>
      </div>

      <div className="field-row">
        <div className="field">
          <label htmlFor="startDate">Start Date</label>
          <input
            id="startDate"
            type="date"
            value={formData.startDate}
            onChange={(e) => setFormData({ ...formData, startDate: e.target.value })}
            data-testid="input-start-date"
          />
        </div>

        <div className="field">
          <label htmlFor="endDate">End Date</label>
          <input
            id="endDate"
            type="date"
            value={formData.endDate}
            onChange={(e) => setFormData({ ...formData, endDate: e.target.value })}
            data-testid="input-end-date"
          />
        </div>
      </div>

      <div className="form-actions">
        <button type="submit" className="btn btn-primary" disabled={submitting} data-testid="submit-button">
          {submitting ? 'Saving...' : submitLabel}
        </button>
        <Link to="/" className="btn btn-secondary">Cancel</Link>
      </div>
    </form>
  );
}
