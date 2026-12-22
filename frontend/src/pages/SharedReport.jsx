import { useParams } from 'react-router-dom';
import axios from 'axios';
import { useEffect, useState } from 'react';
import { API_URL } from '../services/api';
import { ErrorState, Loader } from '../components/ui';
import { SharedReportTable } from './analytics';

/** Public read-only page for a shared report link. */
export default function SharedReport() {
  const { token } = useParams();
  const [data, setData] = useState(null);
  const [error, setError] = useState(null);
  useEffect(() => {
    axios.get(`${API_URL}/reports/shared/${token}`).then((r) => setData(r.data.data)).catch(() => setError('This shared report does not exist or was removed.'));
  }, [token]);
  return (
    <div className="container py-4">
      <h4>Nexgile FactoryIQ - shared report</h4>
      {error ? <ErrorState message={error} /> : !data ? <Loader /> : (<><div className="text-muted mb-3">{data.name} ({data.resource}) - read-only snapshot</div><SharedReportTable data={data} /></>)}
    </div>
  );
}
