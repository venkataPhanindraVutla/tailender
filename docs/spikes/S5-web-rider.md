# S5: iPhone rider on the web page

**Verdict: NOT RUN YET.** Tests the owner's Android-first decision: can an iPhone rider share location from Safari while the page stays open?

## Setup
1. Copy `web/spike/config.example.js` to `config.js` and add the Supabase URL and anon key (same project as S1).
2. Browser location needs **HTTPS**. Put the `web/spike/` folder on a free static host (Cloudflare Pages, Netlify drop, or GitHub Pages) and open that link on the iPhone in Safari. For a quick try, "Add to Home Screen" too and compare.
3. An Android phone runs the app's Live tab on the same ride id, so each side sees the other.

## Checks
| Check | Pass if | Result |
|---|---|---|
| Web page and Android app see each other in Peers and get messages | yes | |
| Median delay, averaged across both phones | ≤ 2 s | |
| 60 min mounted, page open, screen kept awake: longest gap | ≤ 60 s while moving | |
| Battery used in that hour (read Settings → Battery) | measure; flag > 25 %/h | |
| Lock the screen for 2 min, then unlock | expected: gap of 2 min, sharing resumes by itself. Record what really happens | |
| Switch to WhatsApp for 2 min, then back | same as above | |
| Airplane mode 60 s, then off | messages resume within 10 s | |
| Does the screen stay on for the whole hour (Screen Wake Lock)? | yes | |

**Pass:** the page shares reliably while open and on screen, and resumes on its own after a lock or app switch. A gap while locked is expected and accepted (owner decision).
**If it fails:** if sharing doesn't resume after unlock, the page must say so loudly and offer one tap to restart. If the wake lock doesn't hold, tell riders to set Auto-Lock to Never during the ride.

The page's **Copy results** button copies the numbers and the event log (page hidden/visible, wake lock released, channel status) to paste here.
