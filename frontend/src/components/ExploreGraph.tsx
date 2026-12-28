import { useEffect, useMemo, useRef, useState } from 'react';
import {
  ExploreGraphData,
  ExploreNode,
  getExploreGraph,
  PoliticianSummary,
  searchPoliticians,
} from '../services/api';
import {
  buildGdvDot,
  buildPublicationPackage,
  buildRelationshipsCsv,
  buildSnapshotJson,
  downloadBlob,
  exportFilename,
  relationshipsFilename,
} from '../services/graphExport';
import './explore-graph.css';

const VIEW_W = 900;
const VIEW_H = 620;
const CX = VIEW_W / 2;
const CY = VIEW_H / 2;
const RADIUS = 220;
/** FR-4: zoom is clamped between 25% and 400%. */
const MIN_K = 0.25;
const MAX_K = 4;

/** FR-5: the timeline spans 2005 to the present year. */
const TIMELINE_START_YEAR = 2005;
const CURRENT_YEAR = new Date().getFullYear();

const TYPE_COLORS: Record<string, string> = {
  POLITICIAN: '#1f2937',
  POLITICAL_PARTY: '#7c3aed',
  COMPANY: '#15803d',
  INDIVIDUAL: '#1d4ed8',
  DONOR: '#15803d',
};

function colorOf(node: ExploreNode): string {
  return TYPE_COLORS[node.entityType] ?? '#6b7280';
}

function nodeLabel(entityType: string): string {
  switch (entityType) {
    case 'POLITICAL_PARTY':
      return 'Party';
    case 'COMPANY':
      return 'Company';
    case 'INDIVIDUAL':
      return 'Individual';
    case 'POLITICIAN':
      return 'Politician';
    default:
      return entityType || 'Entity';
  }
}

interface View {
  tx: number;
  ty: number;
  k: number;
}

export function ExploreGraph() {
  const [query, setQuery] = useState('');
  const [results, setResults] = useState<PoliticianSummary[]>([]);
  const [data, setData] = useState<ExploreGraphData | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [selectedYear, setSelectedYear] = useState(CURRENT_YEAR);
  const [view, setView] = useState<View>({ tx: 0, ty: 0, k: 1 });
  const [exportStatus, setExportStatus] = useState<string | null>(null);
  const [exporting, setExporting] = useState(false);
  const svgRef = useRef<SVGSVGElement | null>(null);
  const dragRef = useRef<{ x: number; y: number } | null>(null);

  // FR-5: the timeline starts at the present so the full graph is visible.
  useEffect(() => {
    setSelectedYear(CURRENT_YEAR);
  }, []);

  const runSearch = async (term: string) => {
    const trimmed = term.trim();
    if (!trimmed) {
      setResults([]);
      return;
    }
    try {
      setResults(await searchPoliticians(trimmed));
    } catch {
      setResults([]);
    }
  };

  const loadGraph = async (politician: PoliticianSummary) => {
    setLoading(true);
    setError(null);
    setResults([]);
    setQuery(politician.name);
    try {
      const graph = await getExploreGraph(politician.id);
      setData(graph);
      setView({ tx: 0, ty: 0, k: 1 });
    } catch {
      setError('Could not load the graph for this entity. Please try again.');
      setData(null);
    } finally {
      setLoading(false);
    }
  };

  // FR-5: dated edges show when the selected year is on or after the year the
  // relationship started. Undated edges (e.g. party affiliation) describe a
  // current relationship with no recorded start; showing them as active in a
  // historical year would assert history the data does not support, so they
  // are visible only at the present position of the slider.
  const visibleEdgeKeys = useMemo(() => {
    if (!data) return new Set<string>();
    const keys = new Set<string>();
    for (const edge of data.edges) {
      const visible = edge.startDate == null
        ? selectedYear === CURRENT_YEAR
        : Number(edge.startDate.slice(0, 4)) <= selectedYear;
      if (visible) keys.add(`${edge.source}->${edge.target}`);
    }
    return keys;
  }, [data, selectedYear]);

  const positions = useMemo(() => {
    if (!data) return new Map<string, { x: number; y: number }>();
    const neighbours = data.nodes.filter((n) => n.id !== data.centerNodeId);
    const map = new Map<string, { x: number; y: number }>();
    map.set(data.centerNodeId, { x: CX, y: CY });
    neighbours.forEach((node, index) => {
      const angle = -Math.PI / 2 + (index * 2 * Math.PI) / Math.max(neighbours.length, 1);
      map.set(node.id, {
        x: CX + RADIUS * Math.cos(angle),
        y: CY + RADIUS * Math.sin(angle),
      });
    });
    return map;
  }, [data]);

  const toSvgPoint = (event: React.PointerEvent | React.WheelEvent): { x: number; y: number } => {
    const rect = svgRef.current?.getBoundingClientRect();
    if (!rect) return { x: 0, y: 0 };
    return {
      x: ((event.clientX - rect.left) * VIEW_W) / rect.width,
      y: ((event.clientY - rect.top) * VIEW_H) / rect.height,
    };
  };

  const zoomAround = (anchor: { x: number; y: number }, factor: number) => {
    setView((prev) => {
      const newK = Math.min(MAX_K, Math.max(MIN_K, prev.k * factor));
      if (newK === prev.k) return prev;
      const wx = (anchor.x - prev.tx) / prev.k;
      const wy = (anchor.y - prev.ty) / prev.k;
      return { tx: anchor.x - newK * wx, ty: anchor.y - newK * wy, k: newK };
    });
  };

  const handleWheel = (event: React.WheelEvent) => {
    event.preventDefault();
    zoomAround(toSvgPoint(event), Math.exp(-event.deltaY * 0.001));
  };

  // UX-DR4: single-finger drag pans; two-finger pinch zooms. Pointers are
  // tracked by id so a second finger switches from pan to pinch without a
  // stray zoom on tap.
  const pointersRef = useRef<Map<number, { x: number; y: number }>>(new Map());
  const pinchDistRef = useRef<number | null>(null);

  const pointerDistance = () => {
    const pts = [...pointersRef.current.values()];
    if (pts.length < 2) return null;
    return Math.hypot(pts[0].x - pts[1].x, pts[0].y - pts[1].y);
  };

  const handlePointerDown = (event: React.PointerEvent) => {
    const point = toSvgPoint(event);
    pointersRef.current.set(event.pointerId, point);
    if (pointersRef.current.size === 1) {
      dragRef.current = point;
    } else if (pointersRef.current.size === 2) {
      dragRef.current = null;
      pinchDistRef.current = pointerDistance();
    }
  };

  const handlePointerMove = (event: React.PointerEvent) => {
    if (!pointersRef.current.has(event.pointerId)) return;
    const point = toSvgPoint(event);
    pointersRef.current.set(event.pointerId, point);

    if (pointersRef.current.size >= 2) {
      const dist = pointerDistance();
      const prevDist = pinchDistRef.current;
      if (dist != null && prevDist != null && prevDist > 0) {
        const centre = {
          x: ([...pointersRef.current.values()][0].x + [...pointersRef.current.values()][1].x) / 2,
          y: ([...pointersRef.current.values()][0].y + [...pointersRef.current.values()][1].y) / 2,
        };
        zoomAround(centre, dist / prevDist);
      }
      pinchDistRef.current = dist;
      return;
    }

    if (!dragRef.current) return;
    setView((prev) => ({
      tx: prev.tx + (point.x - dragRef.current!.x),
      ty: prev.ty + (point.y - dragRef.current!.y),
      k: prev.k,
    }));
    dragRef.current = point;
  };

  const handlePointerUp = (event: React.PointerEvent) => {
    pointersRef.current.delete(event.pointerId);
    if (pointersRef.current.size < 2) {
      pinchDistRef.current = null;
    }
    if (pointersRef.current.size === 0) {
      dragRef.current = null;
    } else if (pointersRef.current.size === 1) {
      // Remaining finger resumes panning from its current position.
      dragRef.current = [...pointersRef.current.values()][0];
    }
  };

  // FR-4 / UX-DR1: clicking a node centres the view on that entity.
  const centerOnNode = (pos: { x: number; y: number }) => {
    setView((prev) => ({ tx: CX - prev.k * pos.x, ty: CY - prev.k * pos.y, k: prev.k }));
  };

  const zoomPercent = Math.round(view.k * 100);
  const nodeById = useMemo(() => {
    const map = new Map<string, ExploreNode>();
    data?.nodes.forEach((n) => map.set(n.id, n));
    return map;
  }, [data]);

  const visibleEdges = data ? data.edges.filter((e) => visibleEdgeKeys.has(`${e.source}->${e.target}`)) : [];
  const connectedIds = new Set<string>();
  visibleEdges.forEach((e) => {
    connectedIds.add(e.source);
    connectedIds.add(e.target);
  });
  const hasVisibleConnections = visibleEdges.length > 0;

  // Story 2.2: exports capture the current view state (visible edges, zoom/pan,
  // timeline year) — filters applied are recorded in the export metadata.
  const runExport = async (kind: 'json' | 'gdv' | 'csv' | 'package') => {
    if (!data) return;
    setExporting(true);
    setExportStatus(null);
    try {
      if (kind === 'json') {
        const json = buildSnapshotJson(data, visibleEdges, positions, view, selectedYear);
        const name = exportFilename(data, 'json');
        downloadBlob(new Blob([json], { type: 'application/json' }), name);
        setExportStatus(`Exported ${name}`);
      } else if (kind === 'gdv') {
        const dot = buildGdvDot(data, visibleEdges, positions, view);
        const name = exportFilename(data, 'gv');
        downloadBlob(new Blob([dot], { type: 'text/vnd.graphviz' }), name);
        setExportStatus(`Exported ${name}`);
      } else if (kind === 'csv') {
        const csv = buildRelationshipsCsv(data, visibleEdges);
        const name = relationshipsFilename(data);
        downloadBlob(new Blob([csv], { type: 'text/csv' }), name);
        setExportStatus(`Exported ${name}`);
      } else {
        if (!svgRef.current) throw new Error('Graph not rendered');
        const blob = await buildPublicationPackage(
          data,
          visibleEdges,
          positions,
          view,
          selectedYear,
          svgRef.current,
        );
        const name = `publication-${data.centerNodeId}-${new Date()
          .toISOString()
          .replace(/\..+Z$/, '')
          .replace(/:/g, '-')}.zip`;
        downloadBlob(blob, name);
        setExportStatus(`Exported ${name}`);
      }
    } catch {
      setExportStatus('Could not prepare the export. Please try again.');
    } finally {
      setExporting(false);
    }
  };

  return (
    <div className="explore-graph">
      <div className="explore-toolbar">
        <form
          className="explore-search"
          onSubmit={(e) => {
            e.preventDefault();
            if (results.length > 0) loadGraph(results[0]);
          }}
        >
          <label htmlFor="explore-search">Centre the graph on:</label>
          <input
            id="explore-search"
            type="text"
            value={query}
            placeholder="Politician name"
            onChange={(e) => {
              setQuery(e.target.value);
              runSearch(e.target.value);
            }}
          />
          {results.length > 0 && (
            <ul className="explore-results" role="listbox" aria-label="Search results">
              {results.map((politician) => (
                <li key={politician.id}>
                  <button type="button" onClick={() => loadGraph(politician)}>
                    {politician.name} — {politician.constituency}
                  </button>
                </li>
              ))}
            </ul>
          )}
        </form>
        {data && (
          <div className="explore-zoom-indicator" role="status" aria-label="Zoom level">
            {zoomPercent}%
          </div>
        )}
      </div>

      {error && <p className="status-message error" role="alert">{error}</p>}
      {loading && <p className="status-message" role="status">Loading graph…</p>}

      {!data && !loading && !error && (
        <p className="status-message">Search for a politician to load the exploration graph.</p>
      )}

      {data && (
        <>
          <div className="explore-canvas-wrap">
            <svg
              ref={svgRef}
              className="explore-svg"
              viewBox={`0 0 ${VIEW_W} ${VIEW_H}`}
              role="img"
              aria-label={`Exploration graph centred on ${data.centerEntityName}`}
              onWheel={handleWheel}
              onPointerDown={handlePointerDown}
              onPointerMove={handlePointerMove}
              onPointerUp={handlePointerUp}
              onPointerCancel={handlePointerUp}
              onPointerLeave={handlePointerUp}
            >
              <g transform={`translate(${view.tx} ${view.ty}) scale(${view.k})`}>
                {visibleEdges.map((edge) => {
                  const from = positions.get(edge.source);
                  const to = positions.get(edge.target);
                  if (!from || !to) return null;
                  return (
                    <line
                      key={`${edge.source}->${edge.target}`}
                      x1={from.x}
                      y1={from.y}
                      x2={to.x}
                      y2={to.y}
                      stroke={edge.relationshipType === 'party_affiliation' ? '#7c3aed' : '#15803d'}
                      strokeWidth={2}
                    />
                  );
                })}
                {data.nodes.map((node) => {
                  const pos = positions.get(node.id);
                  if (!pos) return null;
                  const isCentre = node.id === data.centerNodeId;
                  const dimmed = !isCentre && !connectedIds.has(node.id);
                  return (
                    <g
                      key={node.id}
                      className="explore-node"
                      opacity={dimmed ? 0.35 : 1}
                      onClick={() => centerOnNode(pos)}
                    >
                      <circle
                        cx={pos.x}
                        cy={pos.y}
                        r={isCentre ? 34 : 24}
                        fill={colorOf(node)}
                      />
                      <text
                        x={pos.x}
                        y={pos.y + (isCentre ? 52 : 40)}
                        textAnchor="middle"
                        className="explore-node-label"
                      >
                        {node.label}
                      </text>
                      <text
                        x={pos.x}
                        y={pos.y + (isCentre ? 68 : 56)}
                        textAnchor="middle"
                        className="explore-node-type"
                      >
                        {nodeLabel(node.entityType)}
                      </text>
                    </g>
                  );
                })}
              </g>
            </svg>

            {!hasVisibleConnections && (
              <div className="explore-empty" role="status">
                <p className="explore-empty-title">No connections found for this time period</p>
                <p>Try sliding forward or backward, or select a different year.</p>
              </div>
            )}
          </div>

          <div className="explore-export" aria-label="Export options">
            <h2>Export</h2>
            <div className="explore-export-buttons">
              <button
                type="button"
                disabled={exporting}
                onClick={() => runExport('json')}
              >
                Export JSON
              </button>
              <button
                type="button"
                disabled={exporting}
                onClick={() => runExport('gdv')}
              >
                Export GDV
              </button>
              <button
                type="button"
                disabled={exporting}
                onClick={() => runExport('csv')}
              >
                Download relationships (CSV)
              </button>
              <button
                type="button"
                disabled={exporting}
                onClick={() => runExport('package')}
              >
                Export for Publication
              </button>
            </div>
            {exporting && <p className="status-message" role="status">Preparing export…</p>}
            {exportStatus && (
              <p className={exportStatus.startsWith('Could not') ? 'status-message error' : 'status-message'} role="status">
                {exportStatus}
              </p>
            )}
          </div>

          <div className="explore-timeline" aria-label="Historical timeline">
            <label htmlFor="timeline-slider">
              Viewing data from: <strong>{selectedYear}</strong>
            </label>
            <input
              id="timeline-slider"
              type="range"
              min={TIMELINE_START_YEAR}
              max={CURRENT_YEAR}
              value={selectedYear}
              onChange={(e) => setSelectedYear(Number(e.target.value))}
            />
            <div className="explore-timeline-scale" aria-hidden="true">
              <span>{TIMELINE_START_YEAR}</span>
              <span>{CURRENT_YEAR}</span>
            </div>
          </div>
        </>
      )}
    </div>
  );
}
