import { createContext, useCallback, useContext, useState } from 'react';
import { AnimatePresence, motion } from 'framer-motion';
import { CircleCheck, Info, TriangleAlert, X } from 'lucide-react';

const ToastContext = createContext(null);
let nextId = 1;
const ICON = { success: CircleCheck, danger: TriangleAlert, primary: Info };

/** Toast notifications: toast.success('Saved'), toast.error('Failed'). */
export function ToastProvider({ children }) {
  const [items, setItems] = useState([]);
  const remove = (id) => setItems((x) => x.filter((t) => t.id !== id));

  const push = useCallback((kind, text) => {
    const id = nextId++;
    setItems((x) => [...x, { id, kind, text }]);
    setTimeout(() => setItems((x) => x.filter((t) => t.id !== id)), kind === 'danger' ? 7000 : 3500);
  }, []);

  const toast = { success: (t) => push('success', t), error: (t) => push('danger', t), info: (t) => push('primary', t) };

  return (
    <ToastContext.Provider value={toast}>
      {children}
      <div className="toast-stack" role="status" aria-live="polite">
        <AnimatePresence initial={false}>
          {items.map((t) => {
            const Icon = ICON[t.kind];
            return (
              <motion.div key={t.id} layout className={`toast-card kind-${t.kind}`} initial={{ opacity: 0, x: 60, scale: .95 }} animate={{ opacity: 1, x: 0, scale: 1 }} exit={{ opacity: 0, x: 60, scale: .95 }} transition={{ type: 'spring', stiffness: 420, damping: 32 }}>
                <Icon size={20} className="toast-ico" />
                <div className="toast-text">{t.text}</div>
                <button type="button" aria-label="Close" className="toast-x" onClick={() => remove(t.id)}><X size={16} /></button>
                <motion.span className="toast-bar" initial={{ scaleX: 1 }} animate={{ scaleX: 0 }} transition={{ duration: t.kind === 'danger' ? 7 : 3.5, ease: 'linear' }} />
              </motion.div>
            );
          })}
        </AnimatePresence>
      </div>
    </ToastContext.Provider>
  );
}

export const useToast = () => useContext(ToastContext);
