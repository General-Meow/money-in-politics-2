import { useEffect, useMemo, useRef, useState } from 'react';
import {
  EntitySearchResult,
  ExploreGraphData,
  ExploreNode,
  findPathBetween,
  getExploreGraph,
  PathSearchResult,
  PoliticianSummary,
  searchEntities,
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

  // Story 2.3: pathfinding panel state (FR-18).
  const [pathPanelOpen, setPathPanelOpen] = useState(false);
  const [sourceQuery, setSourceQuery] = useState('');
  const [targetQuery, setTargetQuery] = useState('');
  const [sourceResults, setSourceResults] = useState<EntitySearchResult[]>([]);
  const [targetResults, setTargetResults] = useState<EntitySearchResult[]>([]);
  const [sourceEntity, setSourceEntity] = useState<EntitySearchResult | null>(null);
  const [targetEntity, setTargetEntity] = useState<EntitySearchResult | null>(null);
  const [hopLimit, setHopLimit] = useState(3);
  const [pathResult, setPathResult] = useState<PathSearchResult | null>(null);
  const [pathSearching, setPathSearching] = useState(false);
  const [pathError, setPathError] = useState<string | null>(null);
  const [selectedPathIndex, setSelectedPathIndex] = useState<number | null>(null);

  // Story 2.3: advanced entity-type filter state (FR-20). Empty array means
  // "all types"; fromType highlights relationships originating from a type.
  const [typeFilter, setTypeFilter] = useState<string[]>([]);
  const [fromType, setFromType] = useState('');

  // Keyboard shortcut: Cmd/Ctrl+P opens the Find Path panel.
  useEffect(() => {
    const onKeyDown = (event: KeyboardEvent) => {
      if ((event.metaKey || event.ctrlKey) && event.key.toLowerCase() === 'p') {
        event.preventDefault();
        setPathPanelOpen(true);
      }
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, []);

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

  // Story 2.3 (FR-20): entity-type counts and the active filter. An empty
  // typeFilter means "all types".
  const typeCounts = useMemo(() => {
    const counts = new Map<string, number>();
    data?.nodes.forEach((n) => counts.set(n.entityType, (counts.get(n.entityType) ?? 0) + 1));
    return counts;
  }, [data]);
  const availableTypes = useMemo(() => [...typeCounts.keys()].sort(), [typeCounts]);
  const activeTypes = typeFilter.length === 0 ? availableTypes : typeFilter;
  const typeActive = (type: string) => activeTypes.includes(type);

  // Visible edges: timeline-visible AND both endpoint types pass the filter,
  // so exports capture the filtered view too.
  const visibleEdges = data
    ? data.edges.filter(
        (e) =>
          visibleEdgeKeys.has(`${e.source}->${e.target}`) &&
          typeActive(nodeById.get(e.source)?.entityType ?? '') &&
          typeActive(nodeById.get(e.target)?.entityType ?? ''),
      )
    : [];
  const connectedIds = new Set<string>();
  visibleEdges.forEach((e) => {
    connectedIds.add(e.source);
    connectedIds.add(e.target);
  });
  const hasVisibleConnections = visibleEdges.length > 0;

  // Story 2.3 (FR-18): the selected path drives highlighting and centring.
  const selectedPath = pathResult && selectedPathIndex != null
    ? pathResult.paths[selectedPathIndex]
    : null;
  const pathNodeIds = useMemo(
    () => new Set(selectedPath?.nodes.map((n) => n.id) ?? []),
    [selectedPath],
  );
  const pathEdgeKeys = useMemo(() => {
    const keys = new Set<string>();
    if (!selectedPath) return keys;
    for (let i = 0; i < selectedPath.edges.length; i++) {
      const a = selectedPath.nodes[i].id;
      const b = selectedPath.nodes[i + 1].id;
      keys.add(`${a}|${b}`);
      keys.add(`${b}|${a}`);
    }
    return keys;
  }, [selectedPath]);
  const minPathHops = pathResult
    ? Math.min(...pathResult.paths.map((p) => p.hops), Infinity)
    : 0;

  const searchEntityInput = async (which: 'source' | 'target', value: string) => {
    if (which === 'source') {
      setSourceQuery(value);
      setSourceEntity(null);
    } else {
      setTargetQuery(value);
      setTargetEntity(null);
    }
    if (!value.trim()) {
      if (which === 'source') setSourceResults([]);
      else setTargetResults([]);
      return;
    }
    try {
      const found = await searchEntities(value);
      if (which === 'source') setSourceResults(found);
      else setTargetResults(found);
    } catch {
      if (which === 'source') setSourceResults([]);
      else setTargetResults([]);
    }
  };

  const runPathSearch = async () => {
    if (!sourceEntity || !targetEntity) return;
    setPathSearching(true);
    setPathError(null);
    setSelectedPathIndex(null);
    try {
      setPathResult(await findPathBetween(sourceEntity.id, targetEntity.id, hopLimit));
    } catch {
      setPathError('Path search failed. Please try again.');
      setPathResult(null);
    } finally {
      setPathSearching(false);
    }
  };

  // UX-DR1: selecting a path centres the view on it.
  const selectPath = (index: number) => {
    setSelectedPathIndex(index);
    const path = pathResult?.paths[index];
    if (!path) return;
    const pts = path.nodes
      .map((n) => positions.get(n.id))
      .filter((p): p is { x: number; y: number } => p != null);
    if (pts.length === 0) return;
    const cx = pts.reduce((sum, p) => sum + p.x, 0) / pts.length;
    const cy = pts.reduce((sum, p) => sum + p.y, 0) / pts.length;
    setView((prev) => ({ tx: CX - prev.k * cx, ty: CY - prev.k * cy, k: prev.k }));
  };

  const toggleType = (type: string) => {
    setTypeFilter((prev) => {
      const base = prev.length === 0 ? availableTypes : prev;
      const next = base.includes(type) ? base.filter((t) => t !== type) : [...base, type];
      // Selecting everything again collapses back to "all types".
      return next.length === availableTypes.length ? [] : next;
    });
  };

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
          <div className="explore-tools">
            <button
              type="button"
              className="explore-find-path-btn"
              onClick={() => setPathPanelOpen((prev) => !prev)}
              aria-expanded={pathPanelOpen}
            >
              Find Path <span className="explore-kbd-hint">(Ctrl/Cmd+P)</span>
            </button>

            <fieldset className="explore-filter" aria-label="Filter by entity type">
              <legend>Filter by entity type</legend>
              <div className="explore-filter-tabs" role="group">
                {availableTypes.map((type) => (
                  <label key={type} className="explore-filter-tab">
                    <input
                      type="checkbox"
                      checked={typeActive(type)}
                      onChange={() => toggleType(type)}
                    />
                    <span className="explore-filter-tab-name">{nodeLabel(type)}</span>
                    <span className="explore-filter-badge">{typeCounts.get(type) ?? 0}</span>
                  </label>
                ))}
              </div>
              <div className="explore-filter-actions">
                <button type="button" onClick={() => setTypeFilter([])}>
                  Reset to All Types
                </button>
                <label className="explore-from-label">
                  Show Connections FROM
                  <select value={fromType} onChange={(e) => setFromType(e.target.value)}>
                    <option value="">— off —</option>
                    {availableTypes.map((type) => (
                      <option key={type} value={type}>
                        {nodeLabel(type)}
                      </option>
                    ))}
                  </select>
                </label>
              </div>
            </fieldset>
          </div>

          {pathPanelOpen && (
            <div className="explore-path-panel" aria-label="Find a path between entities">
              <h2>Find Path</h2>
              <div className="explore-path-inputs">
                <div className="explore-entity-input">
                  <label htmlFor="path-source">Source entity</label>
                  <input
                    id="path-source"
                    type="text"
                    value={sourceEntity?.label ?? sourceQuery}
                    placeholder="Name or ID"
                    onChange={(e) => searchEntityInput('source', e.target.value)}
                  />
                  {sourceResults.length > 0 && !sourceEntity && (
                    <ul className="explore-results" role="listbox" aria-label="Source results">
                      {sourceResults.map((entity) => (
                        <li key={entity.id}>
                          <button
                            type="button"
                            onClick={() => {
                              setSourceEntity(entity);
                              setSourceQuery(entity.label);
                              setSourceResults([]);
                            }}
                          >
                            {entity.label} — {nodeLabel(entity.entityType)}
                          </button>
                        </li>
                      ))}
                    </ul>
                  )}
                </div>
                <div className="explore-entity-input">
                  <label htmlFor="path-target">Target entity</label>
                  <input
                    id="path-target"
                    type="text"
                    value={targetEntity?.label ?? targetQuery}
                    placeholder="Name or ID"
                    onChange={(e) => searchEntityInput('target', e.target.value)}
                  />
                  {targetResults.length > 0 && !targetEntity && (
                    <ul className="explore-results" role="listbox" aria-label="Target results">
                      {targetResults.map((entity) => (
                        <li key={entity.id}>
                          <button
                            type="button"
                            onClick={() => {
                              setTargetEntity(entity);
                              setTargetQuery(entity.label);
                              setTargetResults([]);
                            }}
                          >
                            {entity.label} — {nodeLabel(entity.entityType)}
                          </button>
                        </li>
                      ))}
                    </ul>
                  )}
                </div>
                <div className="explore-hop-input">
                  <label htmlFor="hop-limit">Hop limit</label>
                  <select
                    id="hop-limit"
                    value={hopLimit}
                    onChange={(e) => setHopLimit(Number(e.target.value))}
                  >
                    {[1, 2, 3, 4, 5, 6, 7, 8, 9, 10].map((n) => (
                      <option key={n} value={n}>
                        {n}
                      </option>
                    ))}
                  </select>
                </div>
                <button
                  type="button"
                  disabled={!sourceEntity || !targetEntity || pathSearching}
                  onClick={runPathSearch}
                >
                  {pathSearching ? 'Searching…' : 'Search paths'}
                </button>
              </div>

              {pathError && <p className="status-message error" role="alert">{pathError}</p>}

              {pathResult && pathResult.paths.length === 0 && (
                <div className="explore-path-empty" role="status">
                  <p>
                    No paths found between {pathResult.sourceName} and {pathResult.targetName}{' '}
                    within {pathResult.hopLimit} hops
                  </p>
                  <ul>
                    {pathResult.suggestions.map((suggestion) => (
                      <li key={suggestion}>{suggestion}</li>
                    ))}
                  </ul>
                  <p className="explore-path-stats">
                    Searched {pathResult.totalEntitiesSearched} entities.
                  </p>
                </div>
              )}

              {pathResult && pathResult.paths.length > 0 && (
                <ol className="explore-path-results" aria-label="Paths found">
                  {pathResult.paths.map((path, index) => (
                    <li
                      key={`${path.nodes.map((n) => n.id).join('-')}-${index}`}
                      style={{ marginLeft: `${(path.hops - minPathHops) * 14}px` }}
                    >
                      <button
                        type="button"
                        className={index === selectedPathIndex ? 'explore-path-item selected' : 'explore-path-item'}
                        onClick={() => selectPath(index)}
                        aria-pressed={index === selectedPathIndex}
                      >
                        {path.nodes.map((node, i) => (
                          <span key={node.id}>
                            {i > 0 && (
                              <span className="explore-path-rel">
                                {' '}
                                —{path.edges[i - 1].relationshipType}
                                {path.edges[i - 1].startDate ? ` (${path.edges[i - 1].startDate})` : ''}→{' '}
                              </span>
                            )}
                            {node.name}
                          </span>
                        ))}
                        {path.hops > 6 && (
                          <span className="explore-path-indirect">
                            {' '}— indirect connection spanning multiple relationships
                          </span>
                        )}
                      </button>
                    </li>
                  ))}
                </ol>
              )}
            </div>
          )}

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
                  const onPath = pathEdgeKeys.has(`${edge.source}|${edge.target}`);
                  const fromDimmed = selectedPath != null ? !onPath : false;
                  const fromTypeDimmed =
                    selectedPath == null && fromType !== '' &&
                    nodeById.get(edge.source)?.entityType !== fromType;
                  return (
                    <line
                      key={`${edge.source}->${edge.target}`}
                      x1={from.x}
                      y1={from.y}
                      x2={to.x}
                      y2={to.y}
                      stroke={onPath ? '#f59e0b' : edge.relationshipType === 'party_affiliation' ? '#7c3aed' : '#15803d'}
                      strokeWidth={onPath ? 4 : fromType !== '' && !fromTypeDimmed ? 3 : 2}
                      opacity={fromDimmed || fromTypeDimmed ? 0.2 : 1}
                    />
                  );
                })}
                {data.nodes.map((node) => {
                  const pos = positions.get(node.id);
                  if (!pos) return null;
                  const isCentre = node.id === data.centerNodeId;
                  // FR-20: unchecked types hide their nodes; the centre stays
                  // visible (dimmed) so the view keeps its anchor.
                  if (!typeActive(node.entityType) && !isCentre) return null;
                  const typeDimmed = !typeActive(node.entityType);
                  const onPath = pathNodeIds.has(node.id);
                  const dimmed = selectedPath != null
                    ? !onPath
                    : (!isCentre && !connectedIds.has(node.id)) || typeDimmed;
                  return (
                    <g
                      key={node.id}
                      className="explore-node"
                      opacity={dimmed ? 0.3 : 1}
                      onClick={() => centerOnNode(pos)}
                    >
                      <circle
                        cx={pos.x}
                        cy={pos.y}
                        r={isCentre ? 34 : 24}
                        fill={colorOf(node)}
                        stroke={onPath ? '#f59e0b' : 'none'}
                        strokeWidth={onPath ? 4 : 0}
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
