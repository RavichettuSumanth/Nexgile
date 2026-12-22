import { ChevronDown as ChevronDownIcon, ChevronUp as ChevronUpIcon } from 'lucide-react';
import { EmptyState, Loader } from './ui';

/**
 * Presentational table: sortable headers + pagination. Sorting/paging is done by the server,
 * this component only reports clicks (onSort / onPage).
 */
export default function DataTable({ columns, rows, loading, sort, onSort, page, totalPages, totalElements, onPage, size, onSize, empty, renderActions, onRowClick }) {
  if (loading && !rows?.length) return <Loader />;
  if (!rows?.length) return empty || <EmptyState title="No records found" hint="Try changing the search or filters." />;
  return (
    <>
      <div className="table-responsive">
        <table className="table table-hover align-middle mb-0 data-table">
          <thead className="table-light">
            <tr>
              {columns.map((c) => {
                const active = sort?.key === c.key;
                const sortable = c.sortable !== false && !c.noSort;
                return (
                  <th key={c.key} className={sortable ? 'sortable' : ''} onClick={() => sortable && onSort?.(c.key)} style={{ whiteSpace: 'nowrap' }}>
                    {c.label}
                    {active && (sort.dir === 'asc' ? <ChevronUpIcon className="ms-1" /> : <ChevronDownIcon className="ms-1" />)}
                  </th>
                );
              })}
              {renderActions && <th className="text-end">Actions</th>}
            </tr>
          </thead>
          <tbody className={loading ? 'opacity-50' : ''}>
            {rows.map((r, i) => (
              <tr key={r.id ?? i} onClick={() => onRowClick?.(r)} style={onRowClick ? { cursor: 'pointer' } : undefined}>
                {columns.map((c) => <td key={c.key}>{c.render ? c.render(r) : (r[c.key] ?? '-')}</td>)}
                {renderActions && <td className="text-end text-nowrap" onClick={(e) => e.stopPropagation()}>{renderActions(r)}</td>}
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      {onPage && (
        <div className="d-flex flex-wrap justify-content-between align-items-center mt-3 gap-2">
          <div className="text-muted small">{totalElements} record{totalElements === 1 ? '' : 's'}</div>
          <div className="d-flex align-items-center gap-2">
            {onSize && (
              <select className="form-select form-select-sm" style={{ width: 'auto' }} value={size} onChange={(e) => onSize(+e.target.value)} aria-label="Rows per page">
                {[10, 20, 50, 100].map((n) => <option key={n} value={n}>{n} / page</option>)}
              </select>
            )}
            <button className="btn btn-sm btn-outline-secondary" disabled={page === 0} onClick={() => onPage(page - 1)}>Previous</button>
            <span className="small">Page {page + 1} of {Math.max(totalPages, 1)}</span>
            <button className="btn btn-sm btn-outline-secondary" disabled={page + 1 >= totalPages} onClick={() => onPage(page + 1)}>Next</button>
          </div>
        </div>
      )}
    </>
  );
}
