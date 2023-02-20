import { FormEvent, useEffect, useState } from 'react';
import { listProducts, login, Order, placeOrder, Product } from './api';
import { CartLine, cartTotalCents, formatCents, toCents } from './money';

export default function App() {
  const [products, setProducts] = useState<Product[]>([]);
  const [cart, setCart] = useState<CartLine[]>([]);
  const [token, setToken] = useState<string | null>(null);
  const [email, setEmail] = useState('shopper@example.com');
  const [password, setPassword] = useState('');
  const [order, setOrder] = useState<Order | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    listProducts()
      .then(setProducts)
      .catch(() => setError('The catalog is not available right now.'));
  }, []);

  function addToCart(product: Product) {
    setOrder(null);
    setCart((current) => {
      const existing = current.find((line) => line.sku === product.sku);
      if (existing) {
        return current.map((line) =>
          line.sku === product.sku ? { ...line, quantity: line.quantity + 1 } : line,
        );
      }
      return [...current, { sku: product.sku, price: product.price, quantity: 1 }];
    });
  }

  async function handleLogin(event: FormEvent) {
    event.preventDefault();
    setError(null);
    try {
      setToken(await login(email, password));
    } catch {
      setError('Login failed. Check your email and password.');
    }
  }

  async function checkout() {
    if (!token) {
      return;
    }
    setError(null);
    try {
      const placed = await placeOrder(
        token,
        cart.map(({ sku, quantity }) => ({ sku, quantity })),
      );
      setOrder(placed);
      setCart([]);
    } catch {
      setError('We could not place your order. Please try again.');
    }
  }

  const nameOf = (sku: string) => products.find((p) => p.sku === sku)?.name ?? sku;

  return (
    <main className="page">
      <header className="header">
        <h1>Acme Commerce</h1>
        {token ? <span className="signed-in">Signed in as {email}</span> : null}
      </header>

      {error ? (
        <p role="alert" className="error">
          {error}
        </p>
      ) : null}

      <section aria-label="Products" className="products">
        {products.map((product) => (
          <article key={product.sku} className="product">
            <h2>{product.name}</h2>
            <p className="price">{formatCents(toCents(product.price))}</p>
            <button type="button" onClick={() => addToCart(product)}>
              Add {product.name}
            </button>
          </article>
        ))}
      </section>

      <aside aria-label="Cart" className="cart">
        <h2>Cart</h2>
        {cart.length === 0 ? <p>Your cart is empty.</p> : null}
        <ul>
          {cart.map((line) => (
            <li key={line.sku}>
              {line.quantity} x {nameOf(line.sku)}
            </li>
          ))}
        </ul>
        <p className="total">Total: {formatCents(cartTotalCents(cart))}</p>

        {token ? (
          <button type="button" onClick={checkout} disabled={cart.length === 0}>
            Place order
          </button>
        ) : (
          <form onSubmit={handleLogin} className="login">
            <label>
              Email
              <input value={email} onChange={(e) => setEmail(e.target.value)} type="email" />
            </label>
            <label>
              Password
              <input value={password} onChange={(e) => setPassword(e.target.value)} type="password" />
            </label>
            <button type="submit">Sign in to check out</button>
          </form>
        )}

        {order ? (
          <p className="confirmation">
            Order {order.id.slice(0, 8)} is {order.status.toLowerCase()} ({formatCents(order.amountCents)}).
          </p>
        ) : null}
      </aside>
    </main>
  );
}
