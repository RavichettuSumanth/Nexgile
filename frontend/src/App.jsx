import { AuthProvider } from './context/AuthContext';
import { ToastProvider } from './context/ToastContext';
import AppRoutes from './routes/AppRoutes';
import Cursor from './components/Cursor';
import Ripple from './components/Ripple';
import { MotionConfig } from 'framer-motion';

export default function App() {
  return (
    <MotionConfig reducedMotion="user">
    <ToastProvider>
      <AuthProvider>
        <Cursor />
        <Ripple />
        <AppRoutes />
      </AuthProvider>
    </ToastProvider>
    </MotionConfig>
  );
}
