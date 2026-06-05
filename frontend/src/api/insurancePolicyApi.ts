import type { InsurancePolicy, PolicyFormData, PageResponse, PolicySearchParams } from '../types/InsurancePolicy';
import { getToken } from '../auth/keycloak';

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? '';

function authHeaders(): HeadersInit {
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
  };
  const token = getToken();
  /* istanbul ignore next -- requires real Keycloak token */
  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }
  return headers;
}

async function handleResponse<T>(response: Response): Promise<T> {
  if (!response.ok) {
    const error = await response.json().catch(() => ({ detail: 'Unknown error' }));
    throw new Error(error.detail || /* istanbul ignore next -- defensive */ `HTTP ${response.status}`);
  }
  return response.json();
}

export const policyApi = {
  async search(params: PolicySearchParams = {}): Promise<PageResponse<InsurancePolicy>> {
    const query = new URLSearchParams();
    if (params.name) query.set('name', params.name);
    if (params.status) query.set('status', params.status);
    if (params.page !== undefined) query.set('page', String(params.page));
    if (params.size !== undefined) query.set('size', String(params.size));
    const qs = query.toString();
    const response = await fetch(`${API_BASE}/api/insurance-policies${qs ? '?' + qs : ''}`, {
      headers: authHeaders(),
    });
    return handleResponse(response);
  },

  async getById(id: string): Promise<InsurancePolicy> {
    const response = await fetch(`${API_BASE}/api/insurance-policies/${id}`, {
      headers: authHeaders(),
    });
    return handleResponse(response);
  },

  async create(data: PolicyFormData): Promise<InsurancePolicy> {
    const response = await fetch(`${API_BASE}/api/insurance-policies`, {
      method: 'POST',
      headers: authHeaders(),
      body: JSON.stringify(data),
    });
    return handleResponse(response);
  },

  async update(id: string, data: PolicyFormData): Promise<InsurancePolicy> {
    const response = await fetch(`${API_BASE}/api/insurance-policies/${id}`, {
      method: 'PUT',
      headers: authHeaders(),
      body: JSON.stringify(data),
    });
    return handleResponse(response);
  },
};
