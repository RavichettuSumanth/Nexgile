// Mirrors backend RoleAccess so the UI hides what the API would refuse. The API still enforces everything.
export const EXTERNAL_WRITE = new Set([
  'rma', 'spare-part-orders', 'communications', 'comm-messages', 'documents', 'attachments', 'forecasts',
  'approvals', 'warranty', 'saved-views', 'saved-reports', 'notifications', 'reports',
]);
const EXTERNAL_DELETE = new Set(['saved-views', 'saved-reports', 'attachments', 'comm-messages']);
const ADMIN_ONLY = new Set(['users', 'roles', 'customers', 'sites']);

export function canWrite(user, path, method = 'POST') {
  if (!user) return false;
  if (user.internal) return !ADMIN_ONLY.has(path) || user.roleCode === 'ADMIN';
  return method === 'DELETE' ? EXTERNAL_DELETE.has(path) : EXTERNAL_WRITE.has(path);
}

export const hasModule = (auth, module) => !!auth?.modules?.includes(module);
