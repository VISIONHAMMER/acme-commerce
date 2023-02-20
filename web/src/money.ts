export interface CartLine {
  sku: string;
  price: number;
  quantity: number;
}

/** Converts a catalog price (in dollars) to cents. */
export function toCents(price: number): number {
  return Math.floor(price * 100);
}

export function cartTotalCents(lines: CartLine[]): number {
  return lines.reduce((total, line) => total + toCents(line.price) * line.quantity, 0);
}

export function formatCents(cents: number): string {
  const dollars = Math.trunc(cents / 100);
  const rest = Math.abs(cents % 100).toString().padStart(2, '0');
  return `$${dollars}.${rest}`;
}
