import { api } from './api';
import type {
  ExaminationListItem,
  ExaminationDetail,
  ExaminationMotive,
  ExaminationResult,
  ExaminationStatus,
  ExaminationType,
  ToxicologicalExamCreate,
  ToxicologicalExamData,
  ToxicologicalConsent,
  BreathalyzerExamCreate,
  BreathalyzerExamData,
  BreathalyzerConsent,
  RespiratorFitTestCreate,
  RespiratorFitTestData,
  RespiratorFitTestAdaptation,
  RespiratorFitTestMedicalEvaluation,
} from '../types/examination';

const API_BASE = `${api.baseUrl}/api/examinations`;

async function fetchJson<T>(url: string, options?: RequestInit): Promise<T> {
  const response = await fetch(url, {
    headers: { 'Content-Type': 'application/json', ...options?.headers },
    ...options,
  });
  if (!response.ok) {
    const error = await response.text().catch(() => '');
    throw new Error(`Erro ${response.status}: ${error || response.statusText}`);
  }
  if (response.status === 204) return null as T;
  return response.json();
}

export async function listExaminations(params?: {
  employeeId?: string;
  companyId?: string;
  technicianId?: string;
  type?: ExaminationType;
  status?: ExaminationStatus;
  motive?: ExaminationMotive;
  result?: ExaminationResult;
  startDate?: string;
  endDate?: string;
  page?: number;
  size?: number;
}): Promise<{ content: ExaminationListItem[]; totalElements: number }> {
  const searchParams = new URLSearchParams();
  if (params) {
    Object.entries(params).forEach(([key, value]) => {
      if (value !== undefined && value !== null && value !== '') {
        searchParams.append(key, String(value));
      }
    });
  }
  const url = `${API_BASE}/filter?${searchParams.toString()}`;
  const response = await fetchJson<{ content: ExaminationListItem[]; totalElements: number }>(url);
  return response;
}

export async function getExamination(id: string): Promise<ExaminationDetail> {
  return fetchJson(`${API_BASE}/${id}`);
}

export async function createExamination(data: {
  employeeId: string;
  companyId: string;
  technicianId: string;
  type: ExaminationType;
  motive: ExaminationMotive;
  examinationDate: string;
  examinationTime: string;
  result: ExaminationResult;
  observations: string;
}): Promise<ExaminationDetail> {
  return fetchJson(`${API_BASE}`, {
    method: 'POST',
    body: JSON.stringify(data),
  });
}

export async function updateExamination(id: string, data: {
  motive: ExaminationMotive;
  examinationDate: string;
  examinationTime: string;
  result: ExaminationResult;
  observations: string;
}): Promise<ExaminationDetail> {
  return fetchJson(`${API_BASE}/${id}`, {
    method: 'PUT',
    body: JSON.stringify(data),
  });
}

export async function finalizeExamination(id: string, finalizedBy: string): Promise<ExaminationDetail> {
  return fetchJson(`${API_BASE}/${id}/finalize`, {
    method: 'POST',
    body: JSON.stringify({ finalizedBy }),
  });
}

export async function deleteExamination(id: string): Promise<void> {
  await fetch(`${API_BASE}/${id}`, { method: 'DELETE' });
}

// Toxicological
export async function createToxicologicalExam(data: ToxicologicalExamCreate): Promise<any> {
  return fetchJson(`${API_BASE}/toxicological`, {
    method: 'POST',
    body: JSON.stringify(data),
  });
}

export async function updateToxicologicalExam(id: string, data: Partial<ToxicologicalExamCreate>): Promise<any> {
  return fetchJson(`${API_BASE}/toxicological/${id}`, {
    method: 'PUT',
    body: JSON.stringify(data),
  });
}

export async function getToxicologicalExamData(id: string): Promise<ToxicologicalExamData> {
  return fetchJson(`${API_BASE}/toxicological/${id}/data`);
}

export async function createToxicologicalConsent(id: string, data: {
  employeeFullName: string;
  employeeBirthDate: string;
  employeeCompany: string;
  employeeRegistration: string;
  employeeContact: string;
  consentText: string;
  employeeSignature: string;
  signatureDate: string;
}): Promise<ToxicologicalConsent> {
  return fetchJson(`${API_BASE}/toxicological/${id}/consent`, {
    method: 'POST',
    body: JSON.stringify(data),
  });
}

export async function getToxicologicalConsent(id: string): Promise<ToxicologicalConsent> {
  return fetchJson(`${API_BASE}/toxicological/${id}/consent`);
}

export async function downloadToxicologicalExamPdf(id: string): Promise<Blob> {
  const response = await fetch(`${API_BASE}/toxicological/${id}/pdf/exam`);
  if (!response.ok) throw new Error('Erro ao gerar PDF');
  return response.blob();
}

export async function downloadToxicologicalConsentPdf(id: string): Promise<Blob> {
  const response = await fetch(`${API_BASE}/toxicological/${id}/pdf/consent`);
  if (!response.ok) throw new Error('Erro ao gerar PDF');
  return response.blob();
}

// Breathalyzer
export async function createBreathalyzerExam(data: BreathalyzerExamCreate): Promise<any> {
  return fetchJson(`${API_BASE}/breathalyzer`, {
    method: 'POST',
    body: JSON.stringify(data),
  });
}

export async function updateBreathalyzerExam(id: string, data: Partial<BreathalyzerExamCreate>): Promise<any> {
  return fetchJson(`${API_BASE}/breathalyzer/${id}`, {
    method: 'PUT',
    body: JSON.stringify(data),
  });
}

export async function getBreathalyzerExamData(id: string): Promise<BreathalyzerExamData> {
  return fetchJson(`${API_BASE}/breathalyzer/${id}/data`);
}

export async function createBreathalyzerConsent(id: string, data: {
  employeeFullName: string;
  employeeBirthDate: string;
  employeeCompany: string;
  employeeRegistration: string;
  employeeContact: string;
  consentText: string;
  employeeSignature: string;
  signatureDate: string;
}): Promise<BreathalyzerConsent> {
  return fetchJson(`${API_BASE}/breathalyzer/${id}/consent`, {
    method: 'POST',
    body: JSON.stringify(data),
  });
}

export async function getBreathalyzerConsent(id: string): Promise<BreathalyzerConsent> {
  return fetchJson(`${API_BASE}/breathalyzer/${id}/consent`);
}

export async function downloadBreathalyzerExamPdf(id: string): Promise<Blob> {
  const response = await fetch(`${API_BASE}/breathalyzer/${id}/pdf/exam`);
  if (!response.ok) throw new Error('Erro ao gerar PDF');
  return response.blob();
}

export async function downloadBreathalyzerConsentPdf(id: string): Promise<Blob> {
  const response = await fetch(`${API_BASE}/breathalyzer/${id}/pdf/consent`);
  if (!response.ok) throw new Error('Erro ao gerar PDF');
  return response.blob();
}

// Respirator Fit Test
export async function createRespiratorFitTest(data: RespiratorFitTestCreate): Promise<any> {
  return fetchJson(`${API_BASE}/respirator-fit-test`, {
    method: 'POST',
    body: JSON.stringify(data),
  });
}

export async function updateRespiratorFitTest(id: string, data: Partial<RespiratorFitTestCreate>): Promise<any> {
  return fetchJson(`${API_BASE}/respirator-fit-test/${id}`, {
    method: 'PUT',
    body: JSON.stringify(data),
  });
}

export async function getRespiratorFitTestData(id: string): Promise<RespiratorFitTestData> {
  return fetchJson(`${API_BASE}/respirator-fit-test/${id}/data`);
}

export async function updateRespiratorFitTestAdaptation(id: string, data: RespiratorFitTestAdaptation): Promise<any> {
  return fetchJson(`${API_BASE}/respirator-fit-test/${id}/adaptation`, {
    method: 'POST',
    body: JSON.stringify(data),
  });
}

export async function updateRespiratorFitTestMedicalEvaluation(id: string, data: RespiratorFitTestMedicalEvaluation): Promise<any> {
  return fetchJson(`${API_BASE}/respirator-fit-test/${id}/medical-evaluation`, {
    method: 'POST',
    body: JSON.stringify(data),
  });
}

export async function downloadRespiratorFitTestPdf(id: string): Promise<Blob> {
  const response = await fetch(`${API_BASE}/respirator-fit-test/${id}/pdf/exam`);
  if (!response.ok) throw new Error('Erro ao gerar PDF');
  return response.blob();
}