import { useCallback, useEffect, useRef, useState } from 'react';
import { get, errorMessage } from '../services/api';

/**
 * Loads data from the API and exposes {data, loading, error, reload}.
 * `refreshMs` enables simple polling (live-ish dashboards; designed so WebSockets can replace it later).
 */
export default function useFetch(url, params, { refreshMs, enabled = true } = {}) {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(enabled);
  const [error, setError] = useState(null);
  const key = JSON.stringify([url, params]);
  const alive = useRef(true);

  const load = useCallback(async (silent) => {
    if (!enabled || !url) return;
    if (!silent) setLoading(true);
    try {
      const d = await get(url, params);
      if (alive.current) { setData(d); setError(null); }
    } catch (e) {
      if (alive.current) setError(errorMessage(e));
    } finally {
      if (alive.current && !silent) setLoading(false);
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [key, enabled]);

  useEffect(() => {
    alive.current = true;
    load(false);
    let timer;
    if (refreshMs) timer = setInterval(() => load(true), refreshMs);
    return () => { alive.current = false; clearInterval(timer); };
  }, [load, refreshMs]);

  return { data, loading, error, reload: () => load(false) };
}
