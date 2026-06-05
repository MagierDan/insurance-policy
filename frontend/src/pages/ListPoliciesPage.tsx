import { useEffect, useState, useCallback } from 'react';
import { Link } from 'react-router-dom';
import type { InsurancePolicy, PageResponse } from '../types/InsurancePolicy';
import { policyApi } from '../api/insurancePolicyApi';
import { useAuth } from '../auth/AuthContext';
import { useToast } from '../components/ToastContext';

export function ListPoliciesPage() {
  const { canWrite } = useAuth();
  const { showToast } = useToast();
  const [pageData, setPageData] = useState<PageResponse<InsurancePolicy> | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [nameFilter, setNameFilter] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [currentPage, setCurrentPage] = useState(0);
  const pageSize = 10;

  const loadPolicies = useCallback((page: number = 0) => {
    setLoading(true);
    policyApi.search({
      name: nameFilter || undefined,
      status: statusFilter || undefined,
      page,
      size: pageSize,
    })
      .then((data) => {
        setPageData(data);
        setCurrentPage(data.page);
      })
      .catch(/* istanbul ignore next -- network error */ (err) => setError(err.message))
      .finally(() => setLoading(false));
  }, [nameFilter, statusFilter]);

  useEffect(() => { loadPolicies(0); }, [loadPolicies]);

  const handleToggleStatus = async (policy: InsurancePolicy) => {
    try {
      const newStatus = policy.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE';
      await policyApi.update(policy.id, {
        name: policy.name,
        status: newStatus,
        startDate: policy.startDate,
        endDate: policy.endDate,
      });
      showToast(`"${policy.name}" ${newStatus === 'ACTIVE' ? 'activated' : 'deactivated'}`, 'success');
      loadPolicies(currentPage);
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'An error occurred', 'error');
    }
  };

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault();
    loadPolicies(0);
  };

  if (error) return <p className="error">{error}</p>;

  const policies = pageData?.content ?? [];

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">Policies</h1>
        {canWrite && (
          <Link to="/policies/new" className="btn btn-primary" data-testid="create-link">
            + Create Policy
          </Link>
        )}
      </div>

      <form onSubmit={handleSearch} className="filter-bar" data-testid="filter-bar">
        <input
          type="text"
          placeholder="Search by name..."
          value={nameFilter}
          onChange={(e) => setNameFilter(e.target.value)}
          className="filter-input"
          data-testid="filter-name"
          aria-label="Filter by name"
        />
        <select
          value={statusFilter}
          onChange={(e) => setStatusFilter(e.target.value)}
          className="filter-select"
          data-testid="filter-status"
          aria-label="Filter by status"
        >
          <option value="">All statuses</option>
          <option value="ACTIVE">Active</option>
          <option value="INACTIVE">Inactive</option>
        </select>
        <button type="submit" className="btn btn-secondary" data-testid="filter-submit">Search</button>
      </form>

      {loading ? (
        <p className="loading">Loading...</p>
      ) : (
        <>
          <table className="policy-table" data-testid="policies-table">
            <thead>
              <tr>
                <th>Name</th>
                <th>Status</th>
                <th>Start Date</th>
                <th>End Date</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {policies.length === 0 && (
                <tr>
                  <td colSpan={5} className="empty-state">
                    No policies found.
                  </td>
                </tr>
              )}
              {policies.map((policy) => (
                <tr key={policy.id} data-testid="policy-row">
                  <td data-label="Name">{policy.name}</td>
                  <td data-label="Status">
                    <span className={`badge badge--${policy.status.toLowerCase()}`}>
                      {policy.status}
                    </span>
                  </td>
                  <td data-label="Start">{policy.startDate}</td>
                  <td data-label="End">{policy.endDate}</td>
                  <td data-label="Actions" className="actions">
                    <Link to={`/policies/${policy.id}`} className="btn btn-sm btn-secondary" data-testid="view-link">View</Link>
                    {canWrite && <Link to={`/policies/${policy.id}/edit`} className="btn btn-sm btn-secondary" data-testid="edit-link">Edit</Link>}
                    {canWrite && (
                      <button
                        onClick={() => handleToggleStatus(policy)}
                        className={`btn btn-sm ${policy.status === 'ACTIVE' ? 'btn-danger' : 'btn-success'}`}
                        data-testid="toggle-status-btn"
                      >
                        {policy.status === 'ACTIVE' ? 'Deactivate' : 'Activate'}
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>

          {/* istanbul ignore next -- requires > pageSize policies */ pageData && pageData.totalPages > 1 && (
            <div className="pagination" data-testid="pagination">
              <button
                onClick={() => loadPolicies(currentPage - 1)}
                disabled={currentPage === 0}
                className="btn btn-sm btn-secondary"
              >
                Previous
              </button>
              <span className="pagination__info">
                Page {currentPage + 1} of {pageData.totalPages} ({pageData.totalElements} total)
              </span>
              <button
                onClick={() => loadPolicies(currentPage + 1)}
                disabled={currentPage >= pageData.totalPages - 1}
                className="btn btn-sm btn-secondary"
              >
                Next
              </button>
            </div>
          )}
        </>
      )}
    </div>
  );
}
