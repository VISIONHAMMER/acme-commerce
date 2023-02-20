export interface Product {
  sku: string;
  name: string;
  price: number;
  stock: number;
}

export interface Order {
  id: string;
  amountCents: number;
  status: string;
}

export interface OrderItem {
  sku: string;
  quantity: number;
}

async function request<T>(path: string, init?: RequestInit): Promise<T> {
  const response = await fetch(path, init);
  if (!response.ok) {
    throw new Error(`Request to ${path} failed with status ${response.status}`);
  }
  return (await response.json()) as T;
}

export function listProducts(): Promise<Product[]> {
  return request<Product[]>('/api/inventory');
}

export async function login(email: string, password: string): Promise<string> {
  const body = await request<{ token: string }>('/api/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email, password }),
  });
  return body.token;
}

export function placeOrder(token: string, items: OrderItem[]): Promise<Order> {
  return request<Order>('/api/orders', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${token}` },
    body: JSON.stringify({ items }),
  });
}
