import { useEffect, useState } from 'react';
import { Link, useParams, useNavigate } from 'react-router-dom';
import type { InsurancePolicy } from '../types/InsurancePolicy';
import { policyApi } from '../api/insurancePolicyApi';
import { useAuth } from '../auth/AuthContext';
import { useToast } from '../components/ToastContext';

export function PolicyDetailPage() {
  const { canWrite } = useAuth();
  const { showToast } = useToast();
  const navigate = useNavigate();
  const { id } = useParams<{ id: string }>();
  const [policy, setPolicy] = useState<InsurancePolicy | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    if (id) {
      policyApi.getById(id)
        .then(setPolicy)
        .catch((err) => setError(err.message))
        .finally(() => setLoading(false));
    }
  }, [id]);

  const handleToggleStatus = async () => {
    /* istanbul ignore next -- guard: button only rendered when policy exists */
    if (!policy) return;
    try {
      const newStatus = policy.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE';
      await policyApi.update(policy.id, {
        name: policy.name,
        status: newStatus,
        startDate: policy.startDate,
        endDate: policy.endDate,
      });
      showToast(`"${policy.name}" ${newStatus === 'ACTIVE' ? 'activated' : 'deactivated'}`, 'success');
      navigate('/');
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'An error occurred', 'error');
    }
  };

  if (loading) return <p className="loading">Loading...</p>;
  if (error) return <p className="error">{error}</p>;
  if (!policy) return <p>Policy not found. <Link to="/">Back to list</Link></p>;

  return (
    <div>
      <nav className="breadcrumb" aria-label="Breadcrumb">
        <Link to="/">Policies</Link>
        <span className="breadcrumb__sep">/</span>
        <span>{policy.name}</span>
      </nav>

      <h1 className="page-title" data-testid="policy-name">{policy.name}</h1>

      <div className="card">
        <dl className="detail-grid">
          <div className="detail-item">
            <dt>ID</dt>
            <dd data-testid="policy-id">{policy.id}</dd>
          </div>
          <div className="detail-item">
            <dt>Status</dt>
            <dd data-testid="policy-status">
              <span className={`badge badge--${policy.status.toLowerCase()}`}>
                {policy.status}
              </span>
            </dd>
          </div>
          <div className="detail-item">
            <dt>Start Date</dt>
            <dd data-testid="policy-start-date">{policy.startDate}</dd>
          </div>
          <div className="detail-item">
            <dt>End Date</dt>
            <dd data-testid="policy-end-date">{policy.endDate}</dd>
          </div>
          <div className="detail-item">
            <dt>Created At</dt>
            <dd>{policy.createdAt}</dd>
          </div>
          <div className="detail-item">
            <dt>Updated At</dt>
            <dd>{policy.updatedAt}</dd>
          </div>
        </dl>
      </div>

      <div className="action-bar">
        {canWrite && <Link to={`/policies/${id}/edit`} className="btn btn-primary">Edit</Link>}
        {canWrite && (
          <button
            onClick={handleToggleStatus}
            className={`btn ${policy.status === 'ACTIVE' ? 'btn-danger' : 'btn-success'}`}
            data-testid="toggle-status-btn"
          >
            {policy.status === 'ACTIVE' ? 'Deactivate' : 'Activate'}
          </button>
        )}
        <Link to="/" className="btn btn-secondary">Back to list</Link>
      </div>
    </div>
  );
}
