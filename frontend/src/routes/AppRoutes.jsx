import { Navigate, Route, Routes } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import MainLayout from '../layouts/MainLayout';
import Login from '../pages/Login';
import Register from '../pages/Register';
import Dashboard from '../pages/Dashboard';
import { ProjectsModule, ProductionModule, QualityModule, SupplyModule, AfterSalesModule, CollaborationModule, AnalyticsModule } from '../pages/modules';
import Notifications from '../pages/Notifications';
import UserManagement from '../pages/UserManagement';
import Settings from '../pages/Settings';
import SharedReport from '../pages/SharedReport';
import { EmptyState } from '../components/ui';

/** Redirects to /login when not signed in, and shows "no access" when the role may not open the module. */
function Protected({ module, children }) {
  const { auth } = useAuth();
  if (!auth) return <Navigate to="/login" replace />;
  if (module && !auth.modules.includes(module)) {
    return <EmptyState title="You do not have access to this area" hint="Ask an administrator if you need it." />;
  }
  return children;
}

function Shell() {
  const { auth } = useAuth();
  return auth ? <MainLayout /> : <Navigate to="/login" replace />;
}

export default function AppRoutes() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />
      <Route path="/shared/:token" element={<SharedReport />} />
      <Route element={<Shell />}>
        <Route index element={<Protected module="dashboard"><Dashboard /></Protected>} />
        <Route path="projects" element={<Protected module="projects"><ProjectsModule /></Protected>} />
        <Route path="production" element={<Protected module="production"><ProductionModule /></Protected>} />
        <Route path="quality" element={<Protected module="quality"><QualityModule /></Protected>} />
        <Route path="supply" element={<Protected module="supply"><SupplyModule /></Protected>} />
        <Route path="aftersales" element={<Protected module="aftersales"><AfterSalesModule /></Protected>} />
        <Route path="collaboration" element={<Protected module="collab"><CollaborationModule /></Protected>} />
        <Route path="analytics" element={<Protected module="analytics"><AnalyticsModule /></Protected>} />
        <Route path="notifications" element={<Protected module="notifications"><Notifications /></Protected>} />
        <Route path="users" element={<Protected module="users"><UserManagement /></Protected>} />
        <Route path="settings" element={<Protected module="settings"><Settings /></Protected>} />
        <Route path="*" element={<EmptyState title="Page not found" />} />
      </Route>
    </Routes>
  );
}
