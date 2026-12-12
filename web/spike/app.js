import { createClient } from "https://esm.sh/@supabase/supabase-js@2";
import { gapStats, median } from "./stats.js";

const $ = (id) => document.getElementById(id);
const STORE = "tailender.s5";
// Fix times and events survive a reload, so a stop while the page was hidden shows up as a gap.
const saved = JSON.parse(localStorage.getItem(STORE) || "null");
const state = saved ?? { riderId: "web-" + Math.floor(1000 + Math.random() * 9000), started: Date.now(), fixes: [], coarse: 0, events: [] };
const delays = [];
let peers = [];
let status = "not joined";
let channel = null;
let watchId = null;
let wakeLock = null;
let lastSent = 0;

const save = () => localStorage.setItem(STORE, JSON.stringify(state));
const event = (text) => { state.events.push(`${new Date().toLocaleTimeString()} ${text}`); save(); };
$("me").textContent = `me: ${state.riderId}`;

let supabase;
try {
  const { SUPABASE_URL, SUPABASE_ANON_KEY } = await import("./config.js");
  supabase = createClient(SUPABASE_URL, SUPABASE_ANON_KEY);
} catch {
  $("note").textContent = "Missing config.js: copy config.example.js and add the Supabase URL and anon key.";
}

$("join").onclick = async () => {
  if (!supabase) return;
  if (channel) await supabase.removeChannel(channel);
  const { data } = await supabase.auth.getSession();
  if (!data.session) {
    const { error } = await supabase.auth.signInAnonymously();
    if (error) { $("note").textContent = error.message; return; }
  }
  channel = supabase.channel(`ride:${$("ride").value}`, { config: { presence: { key: state.riderId } } });
  channel
    .on("broadcast", { event: "pos" }, ({ payload }) => delays.push({ from: payload.riderId, ms: Date.now() - payload.sentAtMillis }))
    .on("presence", { event: "sync" }, () => { peers = Object.keys(channel.presenceState()); })
    .subscribe((s) => {
      status = s.toLowerCase();
      event(`channel ${status}`);
      if (s === "SUBSCRIBED") channel.track({ riderId: state.riderId }); // re-announce after every reconnect
    });
  $("share").disabled = false;
};

async function keepAwake() {
  try {
    wakeLock = await navigator.wakeLock.request("screen");
    wakeLock.addEventListener("release", () => { wakeLock = null; event("screen wake lock released"); });
  } catch (e) {
    event(`wake lock unavailable: ${e.message}`);
  }
}

$("share").onclick = async () => {
  if (watchId !== null) {
    navigator.geolocation.clearWatch(watchId);
    watchId = null;
    wakeLock?.release();
    event("STOPPED");
  } else {
    watchId = navigator.geolocation.watchPosition(onFix, (e) => { $("note").textContent = `Location: ${e.message}`; event(`location error ${e.code}`); },
      { enableHighAccuracy: true, maximumAge: 0 });
    await keepAwake();
    event("sharing started");
  }
  $("share").textContent = watchId !== null ? "Stop sharing" : "Share my location while open";
  $("share").className = watchId !== null ? "" : "off";
};

function onFix(pos) {
  state.fixes.push(pos.timestamp);
  if (pos.coords.accuracy > 100) state.coarse++;
  save();
  if (pos.timestamp - lastSent < 4_500 || !channel) return; // send every 5 s like the app
  lastSent = pos.timestamp;
  channel.send({ type: "broadcast", event: "pos",
    payload: { riderId: state.riderId, lat: pos.coords.latitude, lng: pos.coords.longitude, sentAtMillis: Date.now() } });
}

document.addEventListener("visibilitychange", async () => {
  event(`page ${document.visibilityState}`);
  // Safari drops the wake lock when the page is hidden; take it back on return.
  if (document.visibilityState === "visible" && watchId !== null && !wakeLock) await keepAwake();
});

function results() {
  const g = gapStats(state.fixes);
  const last = state.fixes.length ? Math.round((Date.now() - Math.max(...state.fixes)) / 1000) : null;
  const med = median(delays.map((d) => d.ms));
  return [
    `status: ${status} · peers: ${peers.join(", ") || "–"}`,
    `median delay (all messages): ${med === null ? "–" : Math.round(med) + " ms"} over ${delays.length}`,
    `fixes ${g.count} over ${Math.round((Date.now() - state.started) / 60_000)} min · last fix ${last === null ? "–" : last + " s ago"}`,
    `longest gap ${Math.round(g.longestGapMs / 1000)} s · gaps > 30 s: ${g.gapsOver30s} · coarse (> 100 m): ${state.coarse}`,
    `screen kept awake: ${wakeLock ? "yes" : "no"} · ${navigator.userAgent.match(/(iPhone OS|Android) [\d_.]+/)?.[0] ?? ""}`,
    "", ...state.events.slice(-12),
  ].join("\n");
}

setInterval(() => { $("out").textContent = results(); }, 1_000);
$("copy").onclick = () => navigator.clipboard.writeText(results() + "\n\nall events:\n" + state.events.join("\n"));
$("reset").onclick = () => { if (confirm("Clear this test's log?")) { localStorage.removeItem(STORE); location.reload(); } };
