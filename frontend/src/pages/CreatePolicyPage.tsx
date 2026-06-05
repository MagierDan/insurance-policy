import { Link, useNavigate } from 'react-router-dom';
import { PolicyForm } from '../components/PolicyForm';
import { policyApi } from '../api/insurancePolicyApi';
import { useToast } from '../components/ToastContext';
import type { PolicyFormData } from '../types/InsurancePolicy';

export function CreatePolicyPage() {
  const navigate = useNavigate();
  const { showToast } = useToast();

  const handleSubmit = async (data: PolicyFormData) => {
    await policyApi.create(data);
    showToast('Policy created successfully', 'success');
    navigate('/');
  };

  return (
    <div>
      <nav className="breadcrumb" aria-label="Breadcrumb">
        <Link to="/">Policies</Link>
        <span className="breadcrumb__sep">/</span>
        <span>Create</span>
      </nav>
      <h1 className="page-title">Create Policy</h1>
      <PolicyForm onSubmit={handleSubmit} submitLabel="Create" />
    </div>
  );
}
