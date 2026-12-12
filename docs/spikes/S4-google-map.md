# S4: Google map, our styles, and a dead zone

**Verdict: NOT RUN YET.** Needs a Google Cloud project with the Maps SDK for Android, Maps SDK for iOS and Routes API turned on, and app-restricted keys.

## Setup
- Android key: restrict to package `app.tailender` + the debug SHA-1 (`./gradlew :androidApp:signingReport`). Put it in `local.properties` as `MAPS_API_KEY`.
- iOS key: restrict to bundle id `app.tailender`. Put it in `iosApp/Configuration/Secrets.xcconfig` as `MAPS_API_KEY`.
- Both keys need the Routes API allowed too: the app calls it directly with the app-id headers.

## Checks
| Check | Result |
|---|---|
| Night style renders, close to the canvas (screenshot) | |
| Day style renders, close to the canvas (screenshot) | |
| Route Hyderabad → Srisailam draws, 8 rider dots move along it | |
| Dead zone, zoom 12: which tiles render / go blank | |
| Dead zone, zoom 15: which tiles render / go blank | |
| Dead zone: route line and rider dots still draw | |
| Next day, Cloud billing: Maps SDK loads at ₹0, Routes under the free cap | |

**Pass:** styles work without a map ID, and in a dead zone the route line and rider dots stay visible. Blank tiles are expected and accepted.
If the dots or route don't draw offline, plan a "no map" offline view for Milestone 3.

## Known limits
- JSON styling can't single out fuel and food, so all business points of interest show (icons only, no labels).
- The test uses the default travel mode (car) to stay on the Routes Essentials price; two-wheeler routing is checked later.
