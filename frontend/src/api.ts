import axios from 'axios';

export const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080',
  timeout: 120000,
});

export type AuthEvent = {
  eventId: string; customerId: string; branchId: string; outcome: string;
  reason?: string; duressDetected?: boolean; occurredAt?: string; matchDistance?: number;
};
export type Incident = {
  incidentId: string; eventId: string; customerId: string; branchId: string;
  reason: string; status: string; createdAt: string;
};
export type AuditEntry = { id?: number; eventId: string; toolName: string; detail?: string; createdAt: string };

export const getEvents = async () => (await api.get<AuthEvent[]>('/api/events', { params: { limit: 100 } })).data;
export const getIncidents = async () => (await api.get<Incident[]>('/api/incidents', { params: { limit: 100 } })).data;
export const getAudit = async () => (await api.get<AuditEntry[]>('/api/agent/audit', { params: { limit: 100 } })).data;
export const registerCustomer = async (customerId: string, image: File) => {
  const body = new FormData(); body.append('customerId', customerId); body.append('image', image);
  return (await api.post('/api/authentication/register', body)).data;
};
export const verifyCustomer = async (customerId: string, branchId: string, duressDetected: boolean, image: File) => {
  const body = new FormData(); body.append('customerId', customerId); body.append('branchId', branchId);
  body.append('duressDetected', String(duressDetected)); body.append('image', image);
  return (await api.post('/api/authentication/verify', body)).data;
};
export const investigateEvent = async (eventId: string) => (await api.post(`/api/agent/investigate/${encodeURIComponent(eventId)}`)).data;
