export const EUR_TO_IDR = 19900;

export function formatRupiah(valueInEuro: number): string {
  const rupiah = Math.round(valueInEuro * EUR_TO_IDR);
  return `Rp${rupiah.toLocaleString('id-ID')}`;
}

/** Waktu dalam ms; sangat kecil ditampilkan lebih presisi. */
export function formatMs(value: number): string {
  if (value === 0) return '0 ms';
  if (value < 0.001) return `${value.toFixed(5)} ms`;
  if (value < 1) return `${value.toFixed(4)} ms`;
  return `${value.toFixed(2)} ms`;
}
