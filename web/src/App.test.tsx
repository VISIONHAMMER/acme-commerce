import { cleanup, fireEvent, render, screen } from '@testing-library/react';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import App from './App';

const products = [
  { sku: 'ACME-MUG-01', name: 'Enamel mug', price: 12.5, stock: 40 },
  { sku: 'ACME-TEE-02', name: 'Logo t-shirt', price: 24, stock: 120 },
];

function jsonResponse(body: unknown, status = 200): Response {
  return new Response(JSON.stringify(body), {
    status,
    headers: { 'Content-Type': 'application/json' },
  });
}

describe('App', () => {
  beforeEach(() => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (input: RequestInfo | URL) => {
        const url = input.toString();
        if (url === '/api/inventory') {
          return jsonResponse(products);
        }
        if (url === '/api/auth/login') {
          return jsonResponse({ token: 'token-1', tokenType: 'Bearer' });
        }
        if (url === '/api/orders') {
          return jsonResponse({ id: '0f8e2a4c-1111-2222-3333-444455556666', amountCents: 2500, status: 'PAID' }, 201);
        }
        return jsonResponse({}, 404);
      }),
    );
  });

  afterEach(() => {
    cleanup();
    vi.unstubAllGlobals();
  });

  it('lists the catalog', async () => {
    render(<App />);

    expect(await screen.findByText('Enamel mug')).toBeTruthy();
    expect(screen.getByText('$24.00')).toBeTruthy();
  });

  it('keeps a running cart total', async () => {
    render(<App />);

    fireEvent.click(await screen.findByRole('button', { name: 'Add Enamel mug' }));
    fireEvent.click(screen.getByRole('button', { name: 'Add Enamel mug' }));
    fireEvent.click(screen.getByRole('button', { name: 'Add Logo t-shirt' }));

    expect(screen.getByText('2 x Enamel mug')).toBeTruthy();
    expect(screen.getByText('Total: $49.00')).toBeTruthy();
  });

  it('signs in and places an order', async () => {
    render(<App />);

    fireEvent.click(await screen.findByRole('button', { name: 'Add Enamel mug' }));
    fireEvent.change(screen.getByLabelText('Password'), { target: { value: 'secret' } });
    fireEvent.click(screen.getByRole('button', { name: 'Sign in to check out' }));
    fireEvent.click(await screen.findByRole('button', { name: 'Place order' }));

    expect(await screen.findByText('Order 0f8e2a4c is paid ($25.00).')).toBeTruthy();
  });

  it('shows an error when the catalog is unavailable', async () => {
    vi.stubGlobal('fetch', vi.fn(async () => jsonResponse({}, 503)));

    render(<App />);

    expect(await screen.findByRole('alert')).toBeTruthy();
  });
});
