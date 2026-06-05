export interface InsurancePolicy {
  id: string;
  name: string;
  status: 'ACTIVE' | 'INACTIVE';
  startDate: string;
  endDate: string;
  createdAt: string;
  updatedAt: string;
}

export interface PolicyFormData {
  name: string;
  status: 'ACTIVE' | 'INACTIVE';
  startDate: string;
  endDate: string;
}

export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export interface PolicySearchParams {
  name?: string;
  status?: string;
  page?: number;
  size?: number;
}
