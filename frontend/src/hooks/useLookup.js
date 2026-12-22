import { useEffect, useState } from 'react';
import { get } from '../services/api';

// id -> label maps for foreign keys (project names, customer names ...), cached per resource.
const cache = new Map();
const LABEL_KEYS = ['name', 'title', 'woNumber', 'ncrNumber', 'rmaNumber', 'poNumber', 'shipmentNo', 'ecoNumber', 'partNumber', 'fullName', 'code'];

export const clearLookupCache = () => cache.clear();
export const labelOf = (row) => {
  const k = LABEL_KEYS.find((key) => row[key]);
  return k ? String(row[k]) : `#${row.id}`;
};

// Customer-side users may not read the customer list (the API would answer 403), so do not even ask.
const isInternal = () => { try { return !!JSON.parse(localStorage.getItem('fiq_user'))?.user?.internal; } catch { return false; } };

export function loadLookup(path) {
  if (!cache.has(path) && path === 'customers' && !isInternal()) cache.set(path, Promise.resolve([]));
  if (!cache.has(path)) {
    cache.set(path, get(`/${path}`, { size: 1000, sort: 'id,asc' })
      .then((page) => page.content.map((r) => ({ id: r.id, label: labelOf(r), row: r })))
      .catch(() => []));   // a role without access to that module simply gets an empty list
  }
  return cache.get(path);
}

/** @returns {{options: {id,label}[], labels: Record<id,string>}} */
export default function useLookup(path) {
  const [options, setOptions] = useState([]);
  useEffect(() => {
    let live = true;
    if (path) loadLookup(path).then((o) => live && setOptions(o));
    return () => { live = false; };
  }, [path]);
  const labels = Object.fromEntries(options.map((o) => [o.id, o.label]));
  return { options, labels };
}

export const invalidateLookup = (path) => cache.delete(path);

/** Several lookups at once: returns { 'projects': {1:'Name'}, ... } (empty maps until loaded). */
export function useLookups(paths) {
  const [maps, setMaps] = useState({});
  const key = paths.join('|');
  useEffect(() => {
    let live = true;
    Promise.all(paths.map((p) => loadLookup(p).then((o) => [p, o]))).then((all) => {
      if (live) setMaps(Object.fromEntries(all.map(([p, o]) => [p, { options: o, labels: Object.fromEntries(o.map((x) => [x.id, x.label])) }])));
    });
    return () => { live = false; };
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [key]);
  return maps;
}
