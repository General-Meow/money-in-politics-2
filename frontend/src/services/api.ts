/**
 * API Service - REST calls to backend endpoints (Epic 1-6)
 */

const API_BASE = '/api';

export async function searchPoliticians(query: string): Promise<any[]> {
  const response = await fetch(`${API_BASE}/politicians/search?query=${encodeURIComponent(query)}`);
  return response.json();
}

export async function getPoliticianDetails(id: string): Promise<any> {
  const response = await fetch(`${API_BASE}/politicians/${id}`);
  return response.json();
}

export async function exploreGraph(centerNode: string, entityType?: string): Promise<any> {
  const url = entityType ? `${API_BASE}/graph/explore/${centerNode}?entityType=${entityType}` : `${API_BASE}/graph/explore/${centerNode}`;
  const response = await fetch(url);
  return response.json();
}

export async function exportGraphSnapshot(format: string): Promise<any> {
  const response = await fetch(`${API_BASE}/graph/export/snapshot?format=${format}`);
  return response.blob(); // Returns binary data
}

export async function exportRelationships(format: string, entityIds: string[]): Promise<string> {
  const response = await fetch(`${API_BASE}/graph/export/relationships?format=${format}&entityIds=${encodeURIComponent(entityIds.join(','))}`);
  const blob = await response.blob();
  const url = window.URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = `relationships-${Date.now()}.csv`;
  a.click();
  window.URL.revokeObjectURL(url);
}

export async function findPathBetween(source: string, target: string, hopLimit?: number): Promise<any> {
  const response = await fetch(`${API_BASE}/graph/pathfind?source=${encodeURIComponent(source)}&target=${encodeURIComponent(target)}` + (hopLimit ? `&hopLimit=${hopLimit}` : ''));
  return response.json();
}

export async function getVotingRecord(politicianId: string): Promise<any> {
  const response = await fetch(`${API_BASE}/voting/records/${politicianId}`);
  return response.json();
}

export async function getDonorAlignment(politicianId: string): Promise<any> {
  const response = await fetch(`${API_BASE}/voting/alignment/${politicianId}`);
  return response.json();
}

export async function getInfluenceRankings(): Promise<any> {
  const response = await fetch(`${API_BASE}/voting/influence`);
  return response.json();
}

export async function submitConnection(submission: any): Promise<any> {
  const response = await fetch(`${API_BASE}/community/submit`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(submission)
  });
  return response.json();
}

export async function reviewSubmission(submissionId: string, decision: any): Promise<any> {
  const response = await fetch(`${API_BASE}/community/review/${submissionId}/validate`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(decision)
  });
  return response.json();
}
