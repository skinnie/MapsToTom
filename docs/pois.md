# POIs and fuel prices

[← MapsToTom](../README.md) · [Contents](../README.md#documentation)

- **Fuel prices:** every fuel station in your map's countries with today's price, from official
  open data: Portugal (DGEG), Spain (MITECO), France (prix-carburants), Italy (MIMIT), Croatia
  (MINGO), Slovenia (goriva.si) and Austria (E-Control, which publishes only the cheapest stations
  of each district). The UK and Germany need a personal sign-up/key, so they aren't included. On the TomTom
  (NavCore 9): find fuel by price, cheapest nearby or on the route. The TomTom holds one fuel
  type at a time; pick it before installing (it starts on the type already there). The set is
  `FuelPrices.ov2` + `FuelPrices.fpf` in the map folder; the TomTom uses only the first fuel
  set it finds, so other fuel sets there are renamed to `*.mapstotom-old`. Restart the TomTom
  afterwards. Portugal takes several minutes and downloads only the chosen fuel type, because its
  server is slow.
- **From OpenStreetMap:** fuel stations, LPG stations, EV chargers, motorhome areas, campsites,
  supermarkets, pharmacies, public swimming pools, beaches, public toilets, drinking water,
  viewpoints, picnic sites and speed cameras, for the countries of your map. Each type becomes
  its own category with an icon; speed cameras also get a warning beep. Downloads use the
  public Overpass servers, which are often busy: MapsToTom tries several. Speed cameras can't
  be installed for France, where warning of camera positions is illegal. If you already have
  TomTom's own speed cameras, leave the OSM ones out: you'd get two warnings for most cameras.
  - **Skip places already on the TomTom's map** (on by default once a TomTom developer key is
    saved): each OSM place is compared with TomTom's places of the same kind nearby, and the
    ones already on the map are left out. The check uses TomTom's online search with your key,
    remembers the answers for 6 months (a second install is free) and stops at 2,000 searches a
    day, leaving the rest of the free 2,500 for traffic. Places it couldn't check that day are
    added anyway; install again the next day to drop them. LPG, drinking water and speed
    cameras always go in full, because TomTom has no such category to compare with. After an
    install, "Show the places left out" lists each skipped place with the TomTom entry it
    matched.
- **From Foursquare and Overture Maps:** restaurants, cafés and bakeries, bars, hotels, supermarkets,
  fuel stations, pharmacies, hospitals, campgrounds, viewpoints (Foursquare only), beaches, museums,
  monuments, parking, banks and cash machines, and car repair, for the countries above. Kinds the
  TomTom has go into its own categories (next to your own POIs, named in its language); cafés, bars
  and supermarkets get their own files. Both sources fill the same files, and a place within 150 m
  of one already there (yours, or from another source) is left out, so a café both know is added once.
  Only the parts of the data covering your countries are downloaded (about 25 MB for Portugal).
  - **Foursquare** (Open Source Places): by default the free copy of February 2025. For the newest
    monthly copy, make a free Hugging Face account, accept Foursquare's terms on
    [the dataset page](https://huggingface.co/datasets/foursquare/fsq-os-places) (they ask for an
    organisation, job title, country and purpose, and may name your organisation in their
    marketing), create a read token and paste it in the app. Closed places are left out, and
    places nobody has confirmed since the year you choose (2020 by default).
  - **Overture Maps:** monthly, no account. Closed places are left out, and places Overture isn't
    sure exist (its confidence score; "Balanced" keeps 0.6 and up).
  - The places files' indexes are kept in the app's data folder (`parquet-footers`), so a second
    install of the same release downloads less.
- **Your Google Maps lists:** export "Saved" and "Maps (your places)" at
  [Google Takeout](https://takeout.google.com) and open the .zip. Each list (and your starred
  places) becomes a category "Google <list>". Places saved without coordinates are looked up.
- **From a Garmin POI file (.gpi):** files like iOverlander or camper POI packs. Pick the
  categories you want; each becomes a TomTom category named after the file ("iOverlander Wild
  Camping") with the file's own icon. By default only places inside your map's countries are
  kept. Encrypted GPIs (some paid add-ons) can't be read. GPSBabel 1.9 can't read newer files
  like iOverlander's and no longer writes `.ov2`, so this reader is MapsToTom's own.
- **On the TomTom:** every category with its number of places, the year of the file, and a
  note when the map already has a similar built-in category (old fuel or hotel lists usually
  repeat what the map has, with older data). Open a category to rename or delete single places;
  the first change keeps the original as `<name>.ov2.mapstotom-backup`. TomTom's encrypted
  services (like Safety Cameras) are shown as protected and left alone.
- **From a folder:** `.ov2` files with a `.bmp` icon and an `.ogg` warning sound of the same name.
