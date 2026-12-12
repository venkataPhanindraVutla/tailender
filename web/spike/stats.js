/** Gap stats over fix times (ms): sorted, duplicates dropped. Same rules as the app's shared summarize(). */
export function gapStats(times) {
  const t = [...new Set(times)].sort((a, b) => a - b);
  const gaps = t.slice(1).map((x, i) => x - t[i]);
  return { count: t.length, longestGapMs: gaps.length ? Math.max(...gaps) : 0, gapsOver30s: gaps.filter((g) => g > 30_000).length };
}

export function median(list) {
  if (!list.length) return null;
  const s = [...list].sort((a, b) => a - b);
  const m = Math.floor(s.length / 2);
  return s.length % 2 ? s[m] : (s[m - 1] + s[m]) / 2;
}
