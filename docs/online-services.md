# Online services MapsToTom uses

[← MapsToTom](../README.md) · [Contents](../README.md#documentation)

- **Google:** short links are followed to the full link; for links without coordinates
  (phone shares, place IDs) the place details are read from Google Maps, with cookie consent
  set to "reject all".
- **OpenStreetMap Nominatim:** addresses, and a fallback when Google gives no answer
  (at most one request per second).
- **OSRM demo server:** only for "Follow the same roads".
- **Valhalla** (`valhalla1.openstreetmap.de`, run by FOSSGIS): "Follow the same roads" when the route
  must avoid tolls, motorways, ferries or borders.
- **Source.coop** (`data.source.coop`) and **Hugging Face** (`huggingface.co`, with your token only
  when you add one): Foursquare places. **Overture Maps** (`overturemaps-us-west-2.s3.amazonaws.com`):
  Overture places. Only byte ranges of the files are read.
- **Overpass API (OpenStreetMap):** POI downloads. Reverse lookups on Nominatim name points
  that are only coordinates.
- **Fuel prices:** DGEG (`precoscombustiveis.dgeg.gov.pt`, one request per district),
  MITECO (`sedeaplicaciones.minetur.gob.es`), `donnees.roulez-eco.fr`, `mimit.gov.it`,
  `mzoe-gor.hr`, `goriva.si` and `api.e-control.at`.
- **TomTom** (`home.tomtom.com`): QuickGPSFix. Its certificate chains to the old
  "DigiCert High Assurance EV Root CA", which current systems no longer trust; MapsToTom trusts
  that one root for tomtom.com only (SHA-256 `74:31:E5:F4:…:B1:18:CF`).
