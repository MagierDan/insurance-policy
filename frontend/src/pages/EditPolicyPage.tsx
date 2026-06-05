import { useEffect, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { PolicyForm } from '../components/PolicyForm';
import { policyApi } from '../api/insurancePolicyApi';
import { useToast } from '../components/ToastContext';
import type { InsurancePolicy, PolicyFormData } from '../types/InsurancePolicy';

export function EditPolicyPage() {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { showToast } = useToast();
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

  const handleSubmit = async (data: PolicyFormData) => {
    if (id) {
      await policyApi.update(id, data);
      showToast('Policy updated successfully', 'success');
      navigate(`/policies/${id}`);
    }
  };

  if (loading) return <p className="loading">Loading...</p>;
  if (error) return <p className="error">{error}</p>;
  if (!policy) return <p>Policy not found. <Link to="/">Back to list</Link></p>;

  const initialData: PolicyFormData = {
    name: policy.name,
    status: policy.status,
    startDate: policy.startDate,
    endDate: policy.endDate,
  };

  return (
    <div>
      <nav className="breadcrumb" aria-label="Breadcrumb">
        <Link to="/">Policies</Link>
        <span className="breadcrumb__sep">/</span>
        <Link to={`/policies/${id}`}>{policy.name}</Link>
        <span className="breadcrumb__sep">/</span>
        <span>Edit</span>
      </nav>
      <h1 className="page-title">Edit Policy</h1>
      <p className="policy-id"><strong>ID:</strong> {id}</p>
      <PolicyForm initialData={initialData} onSubmit={handleSubmit} submitLabel="Save" />
    </div>
  );
}
