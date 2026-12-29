/**
 * API Service - REST calls to backend endpoints (Epic 1-6)
 */

const API_BASE = '/api';

export interface PoliticianSummary {
  id: string;
  name: string;
  role: string;
  constituency: string;
  party: string;
  jurisdiction: string;
}

export interface TopDonor {
  donorId: string;
  donorName: string;
  /** Mapped entity type: COMPANY, INDIVIDUAL, POLITICAL_PARTY or DONOR. */
  entityType: string;
  /** Raw Electoral Commission donor status, e.g. "Company", "Trade Union". */
  donorStatus: string;
  totalAmount: number;
  donationCount: number;
  lastDonationDate: string | null;
}

export interface PoliticianDetail {
  id: string;
  summary: PoliticianSummary;
  totalDonationsReceived: number;
  uniqueDonorCount: number;
  firstDonationDate: string | null;
  lastDonationDate: string | null;
  /** Date the Electoral Commission data was fetched during seeding. */
  dataFetchedAt: string | null;
  topDonors: TopDonor[];
}

export interface DonationRecord {
  donationId: string;
  donorId: string;
  donorName: string;
  entityType: string;
  donorStatus: string;
  amount: number;
  date: string | null;
  accountingUnit: string;
  viaParty: string | null;
  /** "politician" when direct, "party" when via an affiliated party. */
  recipientType: string;
  source: string;
}

export interface DonationsPage {
  donations: DonationRecord[];
  total: number;
  page: number;
  size: number;
  totalPages: number;
}

export async function searchPoliticians(query: string): Promise<PoliticianSummary[]> {
  const response = await fetch(`${API_BASE}/politicians/search?query=${encodeURIComponent(query)}`);
  if (!response.ok) {
    throw new Error(`Search failed (HTTP ${response.status})`);
  }
  return response.json();
}

export async function getPoliticianDetails(id: string): Promise<PoliticianDetail> {
  const response = await fetch(`${API_BASE}/politicians/${encodeURIComponent(id)}`);
  if (!response.ok) {
    throw new Error(`Politician lookup failed (HTTP ${response.status})`);
  }
  return response.json();
}

/** FR-2: one page (10-20 items) of a politician's full donation list. */
export interface ConnectionNode {
  entityId: string;
  name: string;
  entityType: string;
  relationshipType: string;
  priority: number | null;
}

export interface ConnectionGraphData {
  centerNodeId: string;
  centerEntityName: string;
  immediateConnections: ConnectionNode[];
}

/** FR-3: quick connection graph — centre node plus all immediate connections. */
export async function getPoliticianConnections(id: string): Promise<ConnectionGraphData> {
  const response = await fetch(`${API_BASE}/politicians/${encodeURIComponent(id)}/connections`);
  if (!response.ok) {
    throw new Error(`Connection graph lookup failed (HTTP ${response.status})`);
  }
  return response.json();
}

/** Story 4.1 (FR-11): one external resource linked from an entity profile. */
export interface ExternalLink {
  label: string;
  url: string;
}

/** Story 4.1 (FR-11): a connection from an entity to another entity. */
export interface EntityConnectionInfo {
  entityId: string;
  entityName: string | null;
  /** POLITICIAN or POLITICAL_PARTY. */
  entityType: string;
  /** "donation" or "party_affiliation". */
  relationshipType: string;
}

/** Story 4.1 (FR-11): the entity detail page profile surface. */
export interface EntityProfile {
  entityId: string;
  name: string;
  /** Badge code: COMPANY, INDIVIDUAL, POLITICAL_PARTY, LOBBYING_FIRM or DONOR. */
  entityType: string;
  /** Raw Electoral Commission donor status, when present. */
  donorStatus: string | null;
  /** Source attribution for the displayed information. */
  source: string | null;
  /** When the attributed source data was fetched (ISO timestamp). */
  sourceFetchedAt: string | null;
  externalLinks: ExternalLink[];
  connections: EntityConnectionInfo[];
}

/**
 * Story 4.1 (FR-11): fetch one connected entity's profile. Resolves to null
 * when the entity does not exist (the page shows a not-found state).
 */
export async function getEntityProfile(
  entityType: string,
  id: string,
): Promise<EntityProfile | null> {
  const response = await fetch(
    `${API_BASE}/entities/profile/${encodeURIComponent(entityType)}/${encodeURIComponent(id)}`,
  );
  if (response.status === 404) {
    return null;
  }
  if (!response.ok) {
    throw new Error(`Entity profile lookup failed (HTTP ${response.status})`);
  }
  return response.json();
}

export async function getPoliticianDonations(id: string, page: number, size: number): Promise<DonationsPage> {
  const response = await fetch(
    `${API_BASE}/politicians/${encodeURIComponent(id)}/donations?page=${page}&size=${size}`
  );
  if (!response.ok) {
    throw new Error(`Donations lookup failed (HTTP ${response.status})`);
  }
  return response.json();
}

/** Story 2.1: advanced exploration graph — centre node plus immediate neighbours. */
export interface ExploreNode {
  id: string;
  label: string;
  entityType: string;
}

export interface ExploreEdge {
  source: string;
  target: string;
  relationshipType: string;
  /** ISO date the relationship started; null when undated (e.g. party affiliation). */
  startDate: string | null;
}

export interface ExploreGraphData {
  centerNodeId: string;
  centerEntityName: string;
  nodes: ExploreNode[];
  edges: ExploreEdge[];
}

export async function getExploreGraph(centerNodeId: string): Promise<ExploreGraphData> {
  const response = await fetch(`${API_BASE}/graph/explore/${encodeURIComponent(centerNodeId)}`);
  if (!response.ok) {
    throw new Error(`Graph exploration lookup failed (HTTP ${response.status})`);
  }
  return response.json();
}

export async function exportGraphSnapshot(format: string): Promise<any> {
  const response = await fetch(`${API_BASE}/graph/export/snapshot?format=${format}`);
  return response.blob(); // Returns binary data
}

export async function exportRelationships(format: string, entityIds: string[]): Promise<void> {
  const response = await fetch(`${API_BASE}/graph/export/relationships?format=${format}&entityIds=${encodeURIComponent(entityIds.join(','))}`);
  const blob = await response.blob();
  const url = window.URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = `relationships-${Date.now()}.csv`;
  a.click();
  window.URL.revokeObjectURL(url);
}

/** Story 2.3: entity search for the pathfinding inputs (GraphData.NodeData). */
export interface EntitySearchResult {
  id: string;
  label: string;
  entityType: string;
}

export async function searchEntities(query: string): Promise<EntitySearchResult[]> {
  const response = await fetch(`${API_BASE}/graph/entities/search?q=${encodeURIComponent(query)}`);
  if (!response.ok) {
    throw new Error(`Entity search failed (HTTP ${response.status})`);
  }
  return response.json();
}

/** Story 2.3: pathfinding result shapes (FR-18). */
export interface PathNode {
  id: string;
  name: string;
  entityType: string;
}

export interface PathEdge {
  relationshipType: string;
  startDate: string | null;
}

export interface PathResultItem {
  nodes: PathNode[];
  edges: PathEdge[];
  hops: number;
}

export interface PathSearchResult {
  sourceId: string;
  sourceName: string;
  targetId: string;
  targetName: string;
  hopLimit: number;
  totalEntitiesSearched: number;
  suggestions: string[];
  paths: PathResultItem[];
}

export async function findPathBetween(
  source: string,
  target: string,
  hopLimit: number,
): Promise<PathSearchResult> {
  const response = await fetch(
    `${API_BASE}/graph/pathfind?source=${encodeURIComponent(source)}&target=${encodeURIComponent(target)}&hopLimit=${hopLimit}`,
  );
  if (!response.ok) {
    throw new Error(`Path search failed (HTTP ${response.status})`);
  }
  return response.json();
}

/** Story 3.1: one division vote (FR-9). */
export interface VotingRecordItem {
  divisionId: number;
  title: string;
  /** Topic category classified at seed time from the division title. */
  topic: string;
  /** AYE, NO or ABSENT — the API's two booleans cannot distinguish No from Absent. */
  outcome: 'AYE' | 'NO' | 'ABSENT';
  voteDate: string | null;
}

/** Story 3.1: a politician's voting record with filter topics and provenance. */
export interface VotingRecordResponse {
  politicianId: string;
  politicianName: string;
  records: VotingRecordItem[];
  /** Distinct topic categories present, for the filter dropdown. */
  topics: string[];
  total: number;
  /** Date the Commons Votes API data was fetched during seeding (provenance). */
  dataFetchedAt: string | null;
}

export async function getVotingRecords(politicianId: string): Promise<VotingRecordResponse> {
  const response = await fetch(`${API_BASE}/voting/records/${encodeURIComponent(politicianId)}`);
  if (!response.ok) {
    throw new Error(`Voting record lookup failed (HTTP ${response.status})`);
  }
  return response.json();
}

/** Story 3.2 (FR-10): donor alignment analysis — a labelled proxy. */
export interface DonorAlignmentRow {
  donorId: string;
  donorName: string;
  /** Attributed party name; null when attribution could not be resolved. */
  partyName: string | null;
  totalAmount: number | null;
  /** True when no recorded position exists (unattributed or no shared vote). */
  noRecordedPosition: boolean;
  alignmentPercentage: number | null;
  sharedVotes: number;
  matchedVotes: number;
}

export interface DonorAlignmentTopic {
  topic: string;
  alignmentPercentage: number;
  sharedVotes: number;
}

export interface DonorAlignmentResponse {
  politicianId: string;
  politicianName: string;
  /** False when the politician has no voting data. */
  computable: boolean;
  overallAlignmentPercentage: number | null;
  divisionsAnalysed: number;
  divisionsExcluded: number;
  exclusionReason: string | null;
  periodStart: string | null;
  periodEnd: string | null;
  donorsWithoutRecordedPosition: number;
  /** Positioned donors first (alignment desc), no-position donors last. */
  donors: DonorAlignmentRow[];
  topics: DonorAlignmentTopic[];
}

/**
 * Story 3.2 (FR-10): donor alignment for one politician. `minDonationAmount`
 * implements the threshold filter: 0 (All), 5000 (Significant), 20000 (Major).
 */
export async function getDonorAlignment(
  politicianId: string,
  minDonationAmount: number
): Promise<DonorAlignmentResponse> {
  const response = await fetch(
    `${API_BASE}/voting/alignment/${encodeURIComponent(politicianId)}` +
      `?minDonationAmount=${minDonationAmount}`
  );
  if (!response.ok) {
    throw new Error(`Donor alignment lookup failed (HTTP ${response.status})`);
  }
  return response.json();
}

/** Story 3.2 (FR-21): side-by-side voting comparison of 2-5 politicians. */
export interface ComparisonPolitician {
  id: string;
  name: string;
  party: string | null;
  constituency: string | null;
}

export interface ComparisonRow {
  divisionId: number;
  title: string;
  topic: string | null;
  voteDate: string | null;
  /** Politician id -> AYE/NO/ABSENT; absent when that MP has no vote here. */
  outcomes: Record<string, string>;
  /** True when two or more selected votes disagree. */
  divergent: boolean;
}

export interface ComparisonBloc {
  politicianIdA: string;
  politicianNameA: string;
  politicianIdB: string;
  politicianNameB: string;
  identicalPercentage: number;
}

export interface ComparisonOutlier {
  politicianId: string;
  politicianName: string;
  differingPercentage: number;
}

export interface VotingComparisonResponse {
  politicians: ComparisonPolitician[];
  issueCategory: string | null;
  rows: ComparisonRow[];
  blocs: ComparisonBloc[];
  outliers: ComparisonOutlier[];
}

export async function getVotingComparison(
  politicianIds: string[],
  issueCategory: string | null
): Promise<VotingComparisonResponse> {
  const params = new URLSearchParams();
  politicianIds.forEach((id) => params.append('politicianIds', id));
  if (issueCategory) {
    params.set('issueCategory', issueCategory);
  }
  const response = await fetch(`${API_BASE}/voting/compare?${params.toString()}`);
  if (!response.ok) {
    throw new Error(`Vote comparison failed (HTTP ${response.status})`);
  }
  return response.json();
}

/** Story 3.3 (FR-13): influence score for one politician, with breakdown. */
export interface InfluenceDonorShare {
  donorId: string;
  donorName: string;
  /** Mapped entity type: COMPANY, INDIVIDUAL, POLITICAL_PARTY or DONOR. */
  entityType: string;
  totalAmount: number | null;
  /** Share of the politician's total donations, 0–100. */
  percentage: number;
}

export interface InfluenceRelationshipCount {
  /** Relationship category: "donor", "party" or "family". */
  relationshipType: string;
  count: number;
}

export interface PoliticianInfluenceScore {
  id: string;
  name: string;
  party: string | null;
  constituency: string | null;
  /** Null when insufficientData is true. */
  donorConcentrationScore: number | null;
  /** Null when insufficientData is true. */
  connectionDiversityScore: number | null;
  /** Null when insufficientData is true. */
  combinedInfluenceScore: number | null;
  /** True when the politician has no donations or no connections. */
  insufficientData: boolean;
  /** Top 5 donors with their share of total donations (breakdown). */
  topDonors: InfluenceDonorShare[] | null;
  /** Distinct-entity count per relationship type (breakdown). */
  relationshipTypeCounts: InfluenceRelationshipCount[] | null;
  totalDonationsReceived: number | null;
  uniqueDonorCount: number | null;
}

/** Story 3.3 (FR-13): every politician ranked by combined influence score. */
export async function getInfluenceRankings(): Promise<PoliticianInfluenceScore[]> {
  const response = await fetch(`${API_BASE}/voting/influence`);
  if (!response.ok) {
    throw new Error(`Influence rankings lookup failed (HTTP ${response.status})`);
  }
  return response.json();
}

/** Story 3.3 (FR-13): one politician's influence score with breakdown. */
export async function getInfluenceScore(politicianId: string): Promise<PoliticianInfluenceScore> {
  const response = await fetch(`${API_BASE}/voting/influence/${encodeURIComponent(politicianId)}`);
  if (!response.ok) {
    throw new Error(`Influence score lookup failed (HTTP ${response.status})`);
  }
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