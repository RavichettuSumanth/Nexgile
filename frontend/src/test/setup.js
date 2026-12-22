import '@testing-library/jest-dom';

// Newer Node versions define their own (non-working) localStorage global that hides jsdom's; use a simple in-memory one.
const memory = () => {
  let s = {};
  return {
    getItem: (k) => (k in s ? s[k] : null),
    setItem: (k, v) => { s[k] = String(v); },
    removeItem: (k) => { delete s[k]; },
    clear: () => { s = {}; },
  };
};
Object.defineProperty(globalThis, 'localStorage', { value: memory(), configurable: true });

// jsdom has no IntersectionObserver (used by framer-motion scroll-triggered animations)
globalThis.IntersectionObserver = class { observe() {} unobserve() {} disconnect() {} takeRecords() { return []; } };
