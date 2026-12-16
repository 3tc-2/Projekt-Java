export const priceFormatter = new Intl.NumberFormat("pl-PL", {
  style: "currency",
  currency: "PLN",
});

export function formatPrice(value) {
  return priceFormatter.format(Number(value) || 0);
}
