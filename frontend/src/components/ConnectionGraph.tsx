import { useEffect, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { getPoliticianConnections, ConnectionGraphData, ConnectionNode } from '../services/api';
import './connection-graph.css';

const VIEW_W = 600;
const VIEW_H = 420;
const CX = VIEW_W / 2;
const CY = VIEW_H / 2;
const RADIUS = 150;
const MIN_K = 0.5;
const MAX_K = 3;

type Category = 'family' | 'donor' | 'party' | 'other';

const COLORS: Record<Category, string> = {
  family: '#1d4ed8', // blue
  donor: '#15803d', // green
  party: '#7c3aed', // purple
  other: '#6b7280',
};

const CATEGORY_LABELS: Record<Category, string> = {
  family: 'Family ties',
  donor: 'Donors',
  party: 'Party affiliation',
  other: 'Other connections',
};

/** Map a relationship type (and entity type) to its colour category. */
function categoryOf(node: ConnectionNode): Category {
  const rel = (node.relationshipType || '').toLowerCase();
  if (rel.includes('family')) return 'family';
  if (rel.includes('party') || rel.includes('affiliation')) return 'party';
  if (rel.includes('donor') || rel.includes('donation')) return 'donor';
  if (node.entityType === 'POLITICAL_PARTY') return 'party';
  return 'other';
}

function labelOf(node: ConnectionNode): string {
  switch (categoryOf(node)) {
    case 'family':
      return 'Family tie';
    case 'donor':
      return 'Donor';
    case 'party':
      return 'Party affiliation';
    default:
      return node.relationshipType || 'Connection';
  }
}

function entityLabel(entityType: string): string {
  switch (entityType) {
    case 'COMPANY':
      return 'Company';
    case 'INDIVIDUAL':
      return 'Individual';
    case 'POLITICAL_PARTY':
      return 'Political party';
    case 'LOBBYING_FIRM':
      return 'Lobbying firm';
    case 'DONOR':
      return 'Donor';
    default:
      return entityType || 'Entity';
  }
}

interface View {
  tx: number;
  ty: number;
  k: number;
}

function positionFor(index: number, count: number): { x: number; y: number } {
  if (count <= 1) return { x: CX, y: CY - RADIUS };
  const angle = -Math.PI / 2 + (index * 2 * Math.PI) / count;
  return { x: CX + RADIUS * Math.cos(angle), y: CY + RADIUS * Math.sin(angle) };
}

export function ConnectionGraph({ politicianId }: { politicianId: string }) {
  const [data, setData] = useState<ConnectionGraphData | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [selectedTypes, setSelectedTypes] = useState<string[]>([]);
  const [isMobile, setIsMobile] = useState(false);
  const [expanded, setExpanded] = useState(false);
  const [tooltipNode, setTooltipNode] = useState<ConnectionNode | null>(null);
  const [view, setView] = useState<View>({ tx: 0, ty: 0, k: 1 });
  const svgRef = useRef<SVGSVGElement | null>(null);
  const dragRef = useRef<{ x: number; y: number } | null>(null);
  const pressTimer = useRef<number | null>(null);
  // Set when a long-press fired its tooltip, so the following click event
  // does not also navigate (mobile tap opens the entity page, FR-11).
  const longPressFired = useRef(false);
  const navigate = useNavigate();

  /** Entity detail page URL for a connection node (FR-11 reachability). */
  const entityUrlFor = (node: ConnectionNode): string =>
    `/entity/${node.entityType.toLowerCase()}/${encodeURIComponent(node.entityId)}`;

  /** Navigate to a node's entity page, carrying breadcrumb context. */
  const openEntity = (node: ConnectionNode) => {
    navigate(entityUrlFor(node), {
      state: {
        fromPoliticianId: politicianId,
        fromPoliticianName: data?.centerEntityName,
      },
    });
  };

  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    setError(null);
    getPoliticianConnections(politicianId)
      .then((graph) => {
        if (cancelled) return;
        setData(graph);
        const available = [...new Set(graph.immediateConnections.map((n) => n.entityType))];
        let stored: string[] | null = null;
        try {
          const raw = sessionStorage.getItem(`connection-graph-filter:${politicianId}`);
          if (raw) {
            const parsed = JSON.parse(raw);
            if (Array.isArray(parsed)) stored = parsed.filter((t) => available.includes(t));
          }
        } catch {
          stored = null;
        }
        setSelectedTypes(stored ?? available);
        setLoading(false);
      })
      .catch(() => {
        if (!cancelled) {
          setError('Could not load connections for this politician. Please try again.');
          setLoading(false);
        }
      });
    return () => {
      cancelled = true;
    };
  }, [politicianId]);

  // Persist the filter for the session (UX-DR2).
  useEffect(() => {
    if (!data) return;
    try {
      sessionStorage.setItem(
        `connection-graph-filter:${politicianId}`,
        JSON.stringify(selectedTypes),
      );
    } catch {
      // sessionStorage may be unavailable; the in-memory filter still applies.
    }
  }, [politicianId, data, selectedTypes]);

  useEffect(() => {
    const mq = window.matchMedia('(max-width: 768px)');
    const update = () => setIsMobile(mq.matches);
    update();
    mq.addEventListener('change', update);
    return () => mq.removeEventListener('change', update);
  }, []);

  const availableTypes = data
    ? [...new Set(data.immediateConnections.map((n) => n.entityType))]
    : [];
  const filtered = data
    ? data.immediateConnections.filter((n) => selectedTypes.includes(n.entityType))
    : [];
  const activeCategories: Category[] = [...new Set(filtered.map(categoryOf))];

  const toSvgPoint = (event: React.PointerEvent | React.MouseEvent): { x: number; y: number } => {
    const rect = svgRef.current?.getBoundingClientRect();
    if (!rect) return { x: 0, y: 0 };
    return {
      x: ((event.clientX - rect.left) * VIEW_W) / rect.width,
      y: ((event.clientY - rect.top) * VIEW_H) / rect.height,
    };
  };

  const zoomAround = (anchor: { x: number; y: number }, factor: number) => {
    const newK = Math.min(MAX_K, Math.max(MIN_K, view.k * factor));
    if (newK === view.k) return;
    const wx = (anchor.x - view.tx) / view.k;
    const wy = (anchor.y - view.ty) / view.k;
    setView({ tx: anchor.x - newK * wx, ty: anchor.y - newK * wy, k: newK });
  };

  const handleWheel = (event: React.WheelEvent) => {
    event.preventDefault();
    zoomAround(toSvgPoint(event), Math.exp(-event.deltaY * 0.001));
  };

  const handlePointerDown = (event: React.PointerEvent) => {
    dragRef.current = toSvgPoint(event);
  };

  const handlePointerMove = (event: React.PointerEvent) => {
    if (!dragRef.current) return;
    const point = toSvgPoint(event);
    setView((prev) => ({
      tx: prev.tx + (point.x - dragRef.current!.x),
      ty: prev.ty + (point.y - dragRef.current!.y),
      k: prev.k,
    }));
    dragRef.current = point;
  };

  const handlePointerUp = () => {
    dragRef.current = null;
  };

  const centerOnNode = (pos: { x: number; y: number }) => {
    setView({ tx: CX - view.k * pos.x, ty: CY - view.k * pos.y, k: view.k });
  };

  const toggleType = (type: string) => {
    setSelectedTypes((prev) =>
      prev.includes(type) ? prev.filter((t) => t !== type) : [...prev, type],
    );
  };

  const handleAllTypes = () => {
    // "All Types" selects every available type; it stays checked while
    // all types are selected and unchecks when any type is unchecked.
    setSelectedTypes(availableTypes);
  };

  const handleLongPressStart = (node: ConnectionNode) => {
    // Reset any stale guard from a previous long-press that ended without a
    // click (e.g. the finger dragged off the button), so the next tap is not
    // silently swallowed.
    longPressFired.current = false;
    if (pressTimer.current) window.clearTimeout(pressTimer.current);
    pressTimer.current = window.setTimeout(() => {
      longPressFired.current = true;
      setTooltipNode(node);
    }, 500);
  };

  const handleLongPressEnd = () => {
    if (pressTimer.current) {
      window.clearTimeout(pressTimer.current);
      pressTimer.current = null;
    }
  };

  if (loading) {
    return (
      <div className="graph-section">
        <p className="status-message" role="status">Loading connections…</p>
      </div>
    );
  }

  if (error) {
    return (
      <div className="graph-section">
        <p className="status-message error" role="alert">{error}</p>
      </div>
    );
  }

  if (!data) {
    return <div className="graph-section"><p className="status-message">No connections to show.</p></div>;
  }

  if (data.immediateConnections.length === 0) {
    return (
      <div className="graph-section">
        <h2>Connections</h2>
        <div className="graph-empty">
          <p className="graph-empty-title">No connections found</p>
          <p>
            Connections will appear as data becomes available from government
            sources and community contributions.
          </p>
        </div>
      </div>
    );
  }

  const allSelected = availableTypes.length > 0 && selectedTypes.length === availableTypes.length;

  return (
    <div className="graph-section">
      <h2>Connections</h2>

      <fieldset className="graph-filter">
        <legend className="visually-hidden">Filter connections by entity type</legend>
        <label className="graph-filter-all">
          <input
            type="checkbox"
            checked={allSelected}
            onChange={handleAllTypes}
          />
          All Types
        </label>
        {availableTypes.map((type) => (
          <label key={type} className="graph-filter-item">
            <input
              type="checkbox"
              checked={selectedTypes.includes(type)}
              onChange={() => toggleType(type)}
            />
            {entityLabel(type)}
          </label>
        ))}
      </fieldset>

      {activeCategories.length > 0 && (
        <ul className="graph-legend" aria-label="Relationship legend">
          {activeCategories.map((category) => (
            <li key={category} className="graph-legend-item">
              <span className="graph-legend-swatch" style={{ backgroundColor: COLORS[category] }} />
              {CATEGORY_LABELS[category]}
            </li>
          ))}
        </ul>
      )}

      {filtered.length === 0 ? (
        <div className="graph-empty">
          <p className="graph-empty-title">No connections match the selected types</p>
          <p>Select at least one entity type to see connections.</p>
        </div>
      ) : isMobile ? (
        <div className="graph-mobile">
          <div className="graph-mobile-centre">
            <span className="graph-mobile-centre-dot" />
            <span className="graph-mobile-centre-name">{data.centerEntityName}</span>
          </div>
          <div className="graph-mobile-top">
            {(expanded ? filtered : filtered.slice(0, 5)).map((node) => (
              <button
                key={node.entityId}
                type="button"
                className="graph-mobile-icon"
                aria-label={`${node.name} — ${labelOf(node)} (${entityLabel(node.entityType)}). Open entity profile.`}
                onClick={() => {
                  if (longPressFired.current) {
                    longPressFired.current = false;
                    return;
                  }
                  openEntity(node);
                }}
                onPointerDown={() => handleLongPressStart(node)}
                onPointerUp={handleLongPressEnd}
                onPointerLeave={handleLongPressEnd}
              >
                <span
                  className="graph-mobile-icon-dot"
                  style={{ backgroundColor: COLORS[categoryOf(node)] }}
                />
                <span className="graph-mobile-icon-name">{node.name}</span>
              </button>
            ))}
          </div>
          {tooltipNode && (
            <p className="graph-mobile-tooltip" role="status">
              {tooltipNode.name} — {labelOf(tooltipNode)} · {entityLabel(tooltipNode.entityType)}
            </p>
          )}
          {filtered.length > 5 && (
            <button
              type="button"
              className="graph-mobile-see-all"
              onClick={() => setExpanded((prev) => !prev)}
            >
              {expanded ? 'Show top five' : 'See all connections'}
            </button>
          )}
        </div>
      ) : (
        <div className="graph-desktop">
          <div className="graph-controls">
            <button type="button" aria-label="Zoom in" onClick={() => zoomAround({ x: CX, y: CY }, 1.25)}>
              +
            </button>
            <button type="button" aria-label="Zoom out" onClick={() => zoomAround({ x: CX, y: CY }, 0.8)}>
              −
            </button>
            <button type="button" onClick={() => setView({ tx: 0, ty: 0, k: 1 })}>
              Reset view
            </button>
          </div>
          <svg
            ref={svgRef}
            className="graph-svg"
            viewBox={`0 0 ${VIEW_W} ${VIEW_H}`}
            role="img"
            aria-label={`Connection graph for ${data.centerEntityName}`}
            onWheel={handleWheel}
            onPointerDown={handlePointerDown}
            onPointerMove={handlePointerMove}
            onPointerUp={handlePointerUp}
          >
            <g transform={`translate(${view.tx} ${view.ty}) scale(${view.k})`}>
              {filtered.map((node, index) => {
                const pos = positionFor(index, filtered.length);
                const mid = { x: (CX + pos.x) / 2, y: (CY + pos.y) / 2 };
                return (
                  <g key={node.entityId}>
                    <line
                      x1={CX}
                      y1={CY}
                      x2={pos.x}
                      y2={pos.y}
                      stroke={COLORS[categoryOf(node)]}
                      strokeWidth={2}
                    />
                    <text
                      x={mid.x}
                      y={mid.y - 8}
                      textAnchor="middle"
                      className="graph-edge-label"
                      fill={COLORS[categoryOf(node)]}
                    >
                      {labelOf(node)}
                    </text>
                    <circle
                      cx={pos.x}
                      cy={pos.y}
                      r={28}
                      fill={COLORS[categoryOf(node)]}
                      onClick={() => centerOnNode(pos)}
                    />
                    {/* FR-11: the node label is the link to the entity page. */}
                    <a
                      href={entityUrlFor(node)}
                      className="graph-node-link"
                      onClick={(event) => {
                        if (event.metaKey || event.ctrlKey || event.shiftKey) return;
                        event.preventDefault();
                        openEntity(node);
                      }}
                    >
                      <text
                        x={pos.x}
                        y={pos.y + 44}
                        textAnchor="middle"
                        className="graph-node-label"
                      >
                        {node.name}
                      </text>
                    </a>
                  </g>
                );
              })}
              <circle cx={CX} cy={CY} r={36} fill="#1f2937" />
              <text
                x={CX}
                y={CY + 56}
                textAnchor="middle"
                className="graph-centre-label"
              >
                {data.centerEntityName}
              </text>
            </g>
          </svg>
        </div>
      )}
    </div>
  );
}
