import { useState } from 'react';
import ResourcePage from '../components/ResourcePage';
import { PageHeader, Tabs } from '../components/ui';
import { R } from '../config/resources';

/** Admin area: users + role assignment + customer segregation, customer accounts and sites. */
export default function UserManagement() {
  const [tab, setTab] = useState('users');
  const tabs = [{ key: 'users', label: 'Users & roles' }, { key: 'customers', label: 'Customer accounts' }, { key: 'sites', label: 'Sites' }];
  return (
    <div>
      <PageHeader title="User Management" subtitle="Customer-side users only ever see their own account's programs, projects and documents" />
      <Tabs tabs={tabs} active={tab} onChange={setTab} />
      <ResourcePage key={tab} config={R[tab]} embedded />
    </div>
  );
}
