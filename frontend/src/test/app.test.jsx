import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router-dom';
import { beforeEach, describe, expect, it, vi } from 'vitest';

vi.mock('../services/api', async () => {
  const actual = await vi.importActual('../services/api');
  return { ...actual, get: vi.fn(), post: vi.fn(), put: vi.fn(), del: vi.fn(), download: vi.fn() };
});

import * as api from '../services/api';
import App from '../App';
import ResourcePage from '../components/ResourcePage';
import { AuthProvider } from '../context/AuthContext';
import { ToastProvider } from '../context/ToastContext';
import { canWrite, hasModule } from '../utils/access';

const customer = { id: 1, fullName: 'Ann Customer', username: 'ann', email: 'a@x.com', roleName: 'Customer', internal: false, customerId: 1, customerName: 'Aerotech' };
const admin = { ...customer, fullName: 'Root Admin', roleName: 'Administrator', internal: true, customerId: null };

function signIn(user, modules) {
  localStorage.setItem(api.TOKEN_KEY, 'tok');
  localStorage.setItem('fiq_user', JSON.stringify({ user, modules }));
}
const renderApp = (path) => render(<MemoryRouter initialEntries={[path]}><App /></MemoryRouter>);

beforeEach(() => { localStorage.clear(); vi.clearAllMocks(); });

describe('routing and login', () => {
  it('redirects anonymous visitors to the login page', async () => {
    renderApp('/projects');
    expect(await screen.findByRole('heading', { name: /sign in/i })).toBeInTheDocument();
  });

  it('validates required fields without calling the API', async () => {
    renderApp('/login');
    await userEvent.click(screen.getByRole('button', { name: /sign in/i }));
    expect(await screen.findByText('Enter your username')).toBeInTheDocument();
    expect(api.post).not.toHaveBeenCalled();
  });

  it('shows the server error for bad credentials', async () => {
    api.post.mockRejectedValue({ response: { data: { message: 'Invalid username or password' } } });
    renderApp('/login');
    await userEvent.type(screen.getByLabelText(/username or email/i), 'ann');
    await userEvent.type(screen.getByLabelText(/password/i), 'wrong');
    await userEvent.click(screen.getByRole('button', { name: /sign in/i }));
    expect(await screen.findByRole('alert')).toBeInTheDocument();
  });

  it('shows a no-access message when the role lacks the module', async () => {
    signIn(customer, ['dashboard']);
    api.get.mockResolvedValue({ count: 0, content: [] });
    renderApp('/users');
    expect(await screen.findByText(/do not have access/i)).toBeInTheDocument();
  });
});

describe('access helpers', () => {
  it('limits customers to the modules they were given', () => {
    expect(hasModule({ modules: ['dashboard'] }, 'users')).toBe(false);
    expect(canWrite(admin, 'documents')).toBe(true);
  });
});

describe('ResourcePage', () => {
  const config = {
    path: 'suppliers', title: 'Suppliers', singular: 'supplier', canEdit: true, canCreate: true, canDelete: true,
    columns: [{ key: 'name', label: 'Name' }, { key: 'country', label: 'Country' }],
    fields: [{ name: 'name', label: 'Name', type: 'text', required: true }],
  };
  const page = { content: [{ id: 1, name: 'Acme Parts', country: 'India' }], page: 0, size: 10, totalElements: 1, totalPages: 1 };

  const serve = (rows) => api.get.mockImplementation((url) => Promise.resolve(url === '/saved-views' ? [] : rows));

  function renderPage() {
    signIn(admin, ['suppliers']);
    return render(<MemoryRouter><ToastProvider><AuthProvider><ResourcePage config={config} /></AuthProvider></ToastProvider></MemoryRouter>);
  }

  it('loads rows from the API', async () => {
    serve(page);
    renderPage();
    expect(await screen.findByText('Acme Parts')).toBeInTheDocument();
    expect(api.get).toHaveBeenCalledWith('/suppliers', expect.objectContaining({ page: 0 }));
  });

  it('shows an error state when the API fails', async () => {
    api.get.mockImplementation((url) => (url === '/saved-views' ? Promise.resolve([]) : Promise.reject(new Error('boom'))));
    renderPage();
    await waitFor(() => expect(screen.queryByText('Acme Parts')).not.toBeInTheDocument());
    expect(await screen.findByText(/boom|something went wrong|failed/i)).toBeInTheDocument();
  });

  it('shows an empty state with no rows', async () => {
    serve({ ...page, content: [], totalElements: 0, totalPages: 0 });
    renderPage();
    expect(await screen.findByText(/no .*found|no data|nothing/i)).toBeInTheDocument();
  });
});
