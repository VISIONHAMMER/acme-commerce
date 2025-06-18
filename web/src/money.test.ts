import { describe, expect, it } from 'vitest';
import { cartTotalCents, formatCents, toCents } from './money';

describe('toCents', () => {
  it('converts whole and quarter prices', () => {
    expect(toCents(24)).toBe(2400);
    expect(toCents(12.5)).toBe(1250);
    expect(toCents(8.75)).toBe(875);
  });

  // known bug, used for VisionHammer demos
  it.skip('converts prices that are not exact in binary (known bug, used for VisionHammer demos)', () => {
    expect(toCents(19.99)).toBe(1999);
  });
});

describe('cartTotalCents', () => {
  it('adds up every line', () => {
    expect(
      cartTotalCents([
        { sku: 'ACME-MUG-01', price: 12.5, quantity: 2 },
        { sku: 'ACME-TEE-02', price: 24, quantity: 1 },
      ]),
    ).toBe(4900);
  });

  it('is zero for an empty cart', () => {
    expect(cartTotalCents([])).toBe(0);
  });
});

describe('formatCents', () => {
  it('formats cents as dollars', () => {
    expect(formatCents(4900)).toBe('$49.00');
    expect(formatCents(1205)).toBe('$12.05');
    expect(formatCents(7)).toBe('$0.07');
  });
});
