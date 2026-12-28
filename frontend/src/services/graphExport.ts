/**
 * Story 2.2: export builders for the advanced exploration view.
 *
 * Exports are generated in the browser from the *current* view state: the
 * journalist exports exactly what is visible (timeline-filtered edges,
 * current zoom/pan positions). No server round-trip — the filters and view
 * state live here.
 */
import JSZip from 'jszip';
import { ExploreEdge, ExploreGraphData, ExploreNode } from './api';

export interface ViewState {
  tx: number;
  ty: number;
  k: number;
}

/** Current-view coordinates of a graph position (zoom/pan applied). */
export function viewPosition(pos: { x: number; y: number }, view: ViewState) {
  return {
    x: Math.round((view.tx + view.k * pos.x) * 100) / 100,
    y: Math.round((view.ty + view.k * pos.y) * 100) / 100,
  };
}

function timestamp(): string {
  // Filename-safe ISO-like stamp; unique per export so nothing is overwritten.
  return new Date().toISOString().replace(/\..+Z$/, '').replace(/:/g, '-');
}

function nodeById(data: ExploreGraphData): Map<string, ExploreNode> {
  const map = new Map<string, ExploreNode>();
  data.nodes.forEach((n) => map.set(n.id, n));
  return map;
}

/** FR-6: JSON snapshot of the visible graph with view-state metadata. */
export function buildSnapshotJson(
  data: ExploreGraphData,
  visibleEdges: ExploreEdge[],
  positions: Map<string, { x: number; y: number }>,
  view: ViewState,
  timelineYear: number,
): string {
  const byId = nodeById(data);
  const visibleIds = new Set<string>([data.centerNodeId]);
  visibleEdges.forEach((e) => {
    visibleIds.add(e.source);
    visibleIds.add(e.target);
  });
  const nodes = data.nodes
    .filter((n) => visibleIds.has(n.id))
    .map((n) => {
      const pos = positions.get(n.id) ?? { x: 0, y: 0 };
      return {
        id: n.id,
        name: n.label,
        type: n.entityType,
        position: viewPosition(pos, view),
      };
    });
  return JSON.stringify(
    {
      metadata: {
        exportedAt: new Date().toISOString(),
        centerNodeId: data.centerNodeId,
        centerEntityName: data.centerEntityName,
        filters: { timelineYear },
        view: { zoomLevel: view.k, panX: view.tx, panY: view.ty },
        nodeCount: nodes.length,
        edgeCount: visibleEdges.length,
      },
      nodes,
      edges: visibleEdges.map((e) => ({
        source: e.source,
        sourceName: byId.get(e.source)?.label ?? e.source,
        target: e.target,
        targetName: byId.get(e.target)?.label ?? e.target,
        relationshipType: e.relationshipType,
        startDate: e.startDate,
      })),
    },
    null,
    2,
  );
}

function dotColor(entityType: string): string {
  switch (entityType) {
    case 'POLITICIAN':
      return '#1f2937';
    case 'POLITICAL_PARTY':
      return '#7c3aed';
    case 'COMPANY':
    case 'DONOR':
      return '#15803d';
    case 'INDIVIDUAL':
      return '#1d4ed8';
    default:
      return '#6b7280';
  }
}

function dotEscape(value: string): string {
  return value.replace(/\\/g, '\\\\').replace(/"/g, '\\"');
}

/** FR-6: Graphviz DOT (GDV-compatible) with styling, labels and layout. */
export function buildGdvDot(
  data: ExploreGraphData,
  visibleEdges: ExploreEdge[],
  positions: Map<string, { x: number; y: number }>,
  view: ViewState,
): string {
  const byId = nodeById(data);
  const visibleIds = new Set<string>([data.centerNodeId]);
  visibleEdges.forEach((e) => {
    visibleIds.add(e.source);
    visibleIds.add(e.target);
  });
  const lines: string[] = [
    `digraph "${dotEscape(data.centerEntityName)}" {`,
    '  graph [rankdir=LR, labeljust=l];',
    '  node [shape=circle, style=filled, fontname="Helvetica", fontsize=10];',
    '  edge [fontname="Helvetica", fontsize=9];',
  ];
  data.nodes
    .filter((n) => visibleIds.has(n.id))
    .forEach((n) => {
      const pos = positions.get(n.id) ?? { x: 0, y: 0 };
      const vp = viewPosition(pos, view);
      lines.push(
        `  "${dotEscape(n.id)}" [label="${dotEscape(n.label)}", fillcolor="${dotColor(n.entityType)}", fontcolor=white, pos="${vp.x},${-vp.y}!"];`,
      );
    });
  visibleEdges.forEach((e) => {
    const label = e.startDate ? `${e.relationshipType} ${e.startDate}` : e.relationshipType;
    lines.push(
      `  "${dotEscape(e.source)}" -> "${dotEscape(e.target)}" [label="${dotEscape(label)}"];`,
    );
  });
  lines.push('}');
  return lines.join('\n');
}

function csvEscape(value: string): string {
  return /[",\n]/.test(value) ? `"${value.replace(/"/g, '""')}"` : value;
}

/** FR-7: relationship list CSV — both directions, with dates. */
export function buildRelationshipsCsv(data: ExploreGraphData, visibleEdges: ExploreEdge[]): string {
  const byId = nodeById(data);
  const header = [
    'source_id',
    'source_name',
    'source_type',
    'target_id',
    'target_name',
    'target_type',
    'relationship_type',
    'start_date',
    'end_date',
  ].join(',');
  const rows = visibleEdges.map((e) => {
    const source = byId.get(e.source);
    const target = byId.get(e.target);
    return [
      e.source,
      source?.label ?? e.source,
      source?.entityType ?? '',
      e.target,
      target?.label ?? e.target,
      target?.entityType ?? '',
      e.relationshipType,
      e.startDate ?? '',
      '', // end date: the register records no end date for these relationships
    ]
      .map(csvEscape)
      .join(',');
  });
  return [header, ...rows].join('\n') + '\n';
}

/** FR-23: README with provenance statement and privacy notice (INV-1). */
export function buildReadme(data: ExploreGraphData, timelineYear: number): string {
  return `# ${data.centerEntityName} — network graph export

Exported ${new Date().toISOString()} from the Web of Politics exploration view.

## Files

- \`graph.png\` — high-resolution snapshot of the exported view (2400×1200).
- \`graph.json\` — node and edge data with view-state metadata.
- \`relationships.csv\` — relationship list for spreadsheet analysis.
- \`metadata.json\` — export timestamp, filters applied and zoom level.

## Filters applied

- Timeline year: ${timelineYear} (only relationships active in this year are included).

## Provenance

Donation data comes from the UK Electoral Commission's regulated donations
register; politician and party data comes from the UK Parliament members API.
All records are publicly disclosed information.

## Privacy notice

This export contains only publicly disclosed information about politicians
and donors. It contains no private contact details. Please handle in line
with UK GDPR and your publication's standards.
`;
}

/** FR-23 metadata file: timestamp, filters, zoom level. */
export function buildMetadataJson(
  data: ExploreGraphData,
  visibleEdges: ExploreEdge[],
  view: ViewState,
  timelineYear: number,
): string {
  return JSON.stringify(
    {
      exportedAt: new Date().toISOString(),
      centerNodeId: data.centerNodeId,
      centerEntityName: data.centerEntityName,
      filters: { timelineYear },
      zoomLevel: view.k,
      panX: view.tx,
      panY: view.ty,
      nodeCount: visibleEdges.length ? new Set(visibleEdges.flatMap((e) => [e.source, e.target])).size + 1 : 1,
      edgeCount: visibleEdges.length,
    },
    null,
    2,
  );
}

export function exportFilename(data: ExploreGraphData, extension: string): string {
  return `graph-${data.centerNodeId}-${timestamp()}.${extension}`;
}

export function relationshipsFilename(data: ExploreGraphData): string {
  return `relationships-${data.centerNodeId}-${timestamp()}.csv`;
}

/** Trigger a browser download of a blob. */
export function downloadBlob(blob: Blob, filename: string): void {
  const url = URL.createObjectURL(blob);
  const anchor = document.createElement('a');
  anchor.href = url;
  anchor.download = filename;
  document.body.appendChild(anchor);
  anchor.click();
  anchor.remove();
  URL.revokeObjectURL(url);
}

/**
 * FR-23: render the live SVG to a high-resolution PNG blob. Styles are
 * inlined into the serialised copy so labels keep their appearance.
 */
export function renderSvgToPng(svg: SVGSVGElement, width: number, height: number): Promise<Blob> {
  const clone = svg.cloneNode(true) as SVGSVGElement;
  clone.setAttribute('xmlns', 'http://www.w3.org/2000/svg');
  clone.setAttribute('width', String(width));
  clone.setAttribute('height', String(height));
  const style = document.createElementNS('http://www.w3.org/2000/svg', 'style');
  style.textContent = `
    .explore-node-label { font: 600 14px sans-serif; fill: #111827; paint-order: stroke; stroke: #fafafa; stroke-width: 3px; }
    .explore-node-type { font: 11px sans-serif; fill: #6b7280; paint-order: stroke; stroke: #fafafa; stroke-width: 3px; }
  `;
  clone.insertBefore(style, clone.firstChild);
  const source = new XMLSerializer().serializeToString(clone);
  const svgUrl = URL.createObjectURL(new Blob([source], { type: 'image/svg+xml;charset=utf-8' }));

  return new Promise((resolve, reject) => {
    const image = new Image();
    image.onload = () => {
      const canvas = document.createElement('canvas');
      canvas.width = width;
      canvas.height = height;
      const ctx = canvas.getContext('2d');
      if (!ctx) {
        URL.revokeObjectURL(svgUrl);
        reject(new Error('Canvas unavailable'));
        return;
      }
      ctx.fillStyle = '#fafafa';
      ctx.fillRect(0, 0, width, height);
      ctx.drawImage(image, 0, 0, width, height);
      URL.revokeObjectURL(svgUrl);
      canvas.toBlob((blob) => {
        if (blob) resolve(blob);
        else reject(new Error('PNG encoding failed'));
      }, 'image/png');
    };
    image.onerror = () => {
      URL.revokeObjectURL(svgUrl);
      reject(new Error('SVG render failed'));
    };
    image.src = svgUrl;
  });
}

/** FR-23: publication package — PNG + JSON + CSV + README + metadata. */
export async function buildPublicationPackage(
  data: ExploreGraphData,
  visibleEdges: ExploreEdge[],
  positions: Map<string, { x: number; y: number }>,
  view: ViewState,
  timelineYear: number,
  svg: SVGSVGElement,
): Promise<Blob> {
  const png = await renderSvgToPng(svg, 2400, 1200);
  const zip = new JSZip();
  zip.file('graph.png', png);
  zip.file('graph.json', buildSnapshotJson(data, visibleEdges, positions, view, timelineYear));
  zip.file('relationships.csv', buildRelationshipsCsv(data, visibleEdges));
  zip.file('README.md', buildReadme(data, timelineYear));
  zip.file('metadata.json', buildMetadataJson(data, visibleEdges, view, timelineYear));
  return zip.generateAsync({ type: 'blob' });
}
