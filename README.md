# MapsToTom

MapsToTom started as a way to send places and routes from Google Maps or ViaMichelin to old TomTom
navigators. It now also:

- updates QuickGPSFix and fixes the 2019 GPS date bug, for faster fixes with more satellites
- adds POIs from OpenStreetMap, Overture, Foursquare, Garmin .gpi files, .ov2 files and your Google Maps lists
- installs fuel prices from official open data
- gives the TomTom Live traffic, weather and fuel prices through an Android phone over Bluetooth (the car link)

For TomTom ONE, XL, GO and Rider models that show up as a USB drive with a `ttgo.bif` file
(NavCore 8 and 9). Built and tested with a TomTom ONE v4 and a GO 950 LIVE, both running NavCore 9.541.

One app for **Windows, macOS, Linux and Android**, with the same screens everywhere.
<p>
  <img src="docs/send.png" alt="Itinerary screen: a Google Maps route as a list of stops ready to save to the TomTom" width="49%">
  <img src="docs/gps.png" alt="GPS health screen: QuickGPSFix and the 2019 date fix both in place" width="49%">
</p>
<p>
  <img src="docs/carlink.png" alt="Car link screen: a GO 950 online, with the log of its Live requests" width="49%">
  <img src="docs/photos/go950-weather.jpg" alt="GO 950 LIVE showing weather from the car link" width="49%">
</p>

## What needs a patched NavCore?

Only the car link. Everything else works with the TomTom's own software.

| Feature | Patched NavCore? | Tested on |
|---|---|---|
| Send places and routes (Google Maps, ViaMichelin, GPX) | No | ONE v4 |
| QuickGPSFix (faster fix, more satellites) | No | ONE v4 (GL1), GO 950 (GL2) |
| 2019 GPS date fix (TTconv, glgps, clock fix) | No: these change the GPS programs, not NavCore | ONE v4 (TTconv) |
| POIs and fuel prices installed by cable | No | ONE v4; fuel prices also GO 950 |
| Live traffic, weather and fuel prices in the car (car link) | **Yes** | ONE v4, GO 950 LIVE |

The car link patch was made and tested on NavCore **9.541 (build 3145439.2)**. On the ONE v4 and similar
units with the community system, MapsToTom applies it: connect the TomTom by USB, then **Settings → Add-ons →
Car link patch → Install** ([what that row shows on each NavCore](docs/car-link.md#where-the-patch-button-is-and-when-it-shows)).
It also accepts other 9.5xx builds whose code matches at every place it writes. The GO 550/750/950 on 9.541 gets
its own **Set up** button in the same place. Other TomToms and NavCore versions need a port, and
**we don't build patches for other devices**: see
[Car link on other TomToms](docs/car-link-other-devices.md) for what needs patching and what
doesn't, and how the GO 950 version works.

## Get it

Download the latest version from the [Releases page](https://github.com/skinnie/MapsToTom/releases)
(GitHub builds these files when a version is tagged; until the first one, [build it yourself](docs/build.md)):

| System | File | Notes |
|---|---|---|
| Windows | `MapsToTom-x.y.z.msi` | Windows may warn about an unknown publisher: *More info → Run anyway*. |
| macOS | `MapsToTom-x.y.z.dmg` | Not signed: the first time, right-click the app → *Open*. |
| Linux | `mapstotom_x.y.z_amd64.deb` | `sudo apt install ./mapstotom_*.deb` |
| Android 8+ | `MapsToTom-android.apk` | Allow "install unknown apps" for your browser or file manager. From 1.0.4 on, updates install over the old app. If you have 1.0.3 or older, uninstall it first. |

The desktop versions include their own Java runtime; nothing else is needed.

## Quick start

1. Install MapsToTom (above) and connect the TomTom by USB, or by USB OTG on Android ([details](docs/connect.md)).
2. **Itinerary** tab: paste a Google Maps link or share it to MapsToTom, then **Send** ([details](docs/send.md)).
3. **GPS** tab: install QuickGPSFix and the date fix your GPS chip needs ([details](docs/gps.md)).
4. **POIs** tab: add places and fuel prices for your map's countries ([details](docs/pois.md)).
5. Optional: Live traffic, weather and fuel prices in the car. Patch NavCore once by USB (**Settings → Add-ons**),
   then use the **Car link** tab on an Android phone ([details](docs/car-link.md)).

Always eject the TomTom (or switch it off) before unplugging it.

## Documentation

| Page | What's in it |
|---|---|
| [Connect the TomTom](docs/connect.md) | USB, card reader and USB OTG on Android; when root is needed |
| [Send places and routes](docs/send.md) | Google Maps and ViaMichelin links, GPX routes from Komoot, Strava and others |
| [GPS tools](docs/gps.md) | QuickGPSFix, the 2019 week rollover fixes per GPS chip, clock fix |
| [POIs and fuel prices](docs/pois.md) | OpenStreetMap, Foursquare, Overture, Google Maps lists, Garmin .gpi, fuel prices |
| [Car link](docs/car-link.md) | Live traffic, weather and fuel prices through an Android phone over Bluetooth |
| [Car link on other TomToms](docs/car-link-other-devices.md) | What needs patching and what doesn't, map traffic keys, the GO 950 patch |
| [Device tools](docs/device-tools.md) | Add-on switches, power button, car power, backup and restore, NavCore kitchen |
| [On real TomToms](docs/photos.md) | Photos of the ONE v4 and GO 950 using the car link |
| [Online services](docs/online-services.md) | Every server MapsToTom talks to, and why |
| [File formats](docs/file-formats.md) | .itn, .ov2, .fpf, .gpi as MapsToTom reads and writes them |
| [Build it yourself](docs/build.md) | Building, tests and off-screen screenshots |
| [NavCore survey and porting](docs/navcore-survey.md) | Which NavCores have the Live code, how to port the patch |

## Credits and licences

- MapsToTom: MIT licence (see `LICENSE`).
- [TTconv](https://github.com/treysis/TTconv) by treysis: GPL-3.0. Included unchanged, except the
  two start scripts described in `composeApp/src/commonMain/composeResources/files/ttconv/NOTICE.txt`.
- Map data lookups and routing: © OpenStreetMap contributors (Nominatim, OSRM, Valhalla).
- Fuel prices: open data of DGEG (Portugal), MITECO (Spain), the French Ministry of the Economy
  (prix-carburants), MIMIT (Italy, IODL 2.0), the Croatian Ministry of Economy, goriva.si (Slovenia)
  and E-Control (Austria).
- Places: [Foursquare Open Source Places](https://opensource.foursquare.com/os-places/) (Apache 2.0)
  and [Overture Maps](https://overturemaps.org) places (CDLA Permissive 2.0). Country areas: Natural
  Earth (public domain). Zstandard decompression: [zstd-jni](https://github.com/luben/zstd-jni) (BSD).
- GPS almanac: [CelesTrak](https://celestrak.org/GPS/almanac/Yuma/), downloaded when you ask for it.
- MapsToTom does not activate or unlock maps.
