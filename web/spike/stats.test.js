import { test } from "node:test";
import assert from "node:assert/strict";
import { gapStats, median } from "./stats.js";

test("gaps are measured after sorting and dedup", () => {
  assert.deepEqual(gapStats([0, 10_000, 10_000, 5_000, 50_000]), { count: 4, longestGapMs: 40_000, gapsOver30s: 1 });
});

test("no fixes gives zeros", () => {
  assert.deepEqual(gapStats([]), { count: 0, longestGapMs: 0, gapsOver30s: 0 });
});

test("median of odd, even and empty lists", () => {
  assert.equal(median([900, 100, 300]), 300);
  assert.equal(median([400, 100, 200, 300]), 250);
  assert.equal(median([]), null);
});
