# GPS tools

[← MapsToTom](../README.md) · [Contents](../README.md#documentation)

<p>
  <img src="gps.png" alt="GPS health screen: QuickGPSFix and the 2019 date fix both in place" width="66%">
  <img src="phone-gps-dark.png" alt="GPS health screen on a phone in dark mode" width="25%">
</p>

The **GPS** tab works out which GPS chip the TomTom has and offers what that chip needs.

| Chip | Typical models | QuickGPSFix | 2019 date fix |
|---|---|---|---|
| Global Locate GL1 (Hammerhead) | ONE v4, ONE 3rd ed., XL | `lto.dat` | **TTconv** (installed by MapsToTom) |
| Broadcom BCM4750 / GL2 (Barracuda) | GO x50, GO 950 | `lto.dat` | **glgps from NavCore 9.541** (you supply it) + **clock fix** |
| SiRFstarIII | GO x10–x40, older ONE | `packedephemeris.ee` | Not affected itself: **NavCore 9.541 SE** is reported to fix it |
| Atheros AR1520 | Rider 2013 | — | TTconv |

- **QuickGPSFix** downloads the 7-day satellite orbit prediction from TomTom's own server (the
  same file TomTom HOME uses) and installs it. MapsToTom updates it by itself when the TomTom is
  connected and it expires within a day (can be switched off), and on Android reminds you the
  day before it runs out.
- **QuickGPSFix on GL1**: the GL1 GPS program (gltt, 2007-08) also has the 2019 week bug inside:
  it thinks it is 1024 weeks (19.6 years) earlier, so it rejected TomTom's file as not valid yet
  and searched the sky with an almanac from 2008. MapsToTom moves the file's dates back by the
  same amount (the orbit data itself is untouched) for GPS program versions it has tested:
  GLL 185.5001.041 (NavCore 8.x/9.x and the community packs, tested on a ONE v4) and GLL 185.5.039
  (NavCore 7.x, tested in an emulator: same week code). On a ONE v4 that took the fix from always 4
  satellites to 9-10, and the first fix after switching on from a minute to a few seconds. Untested
  GL1 versions and SiRF get TomTom's file as it is.
- **QuickGPSFix on GL2**: the Broadcom GPS program (glgps 2.16.201, the NavCore 9.541 driver) keeps
  crashing on today's file: grey satellites, no fix, restarts. The file now lists 12 SBAS
  (EGNOS/WAAS) satellites where 2019 files listed 4. MapsToTom keeps only those 4 and leaves out
  the parts added since 2019; the orbit data is untouched. Tested on a GO 950 Live: a fix with 10
  satellites in seconds instead of none.
- **TTconv** (by treysis) corrects the date the GPS reports after the April 2019 week rollover.
  MapsToTom's version restarts the converter by itself when it stops, which is when the TomTom
  seems to lose the satellites, and logs each restart to `gl/log/ttconv.log`.
- **glgps 9.541**: Broadcom units are fixed by NavCore 9.541's GPS driver
  (Broadcom GLL 2.16.201). MapsToTom can't include it; choose it from your own NavCore files and
  MapsToTom checks it before installing. The old one is kept as `bin/glgps.orig`.
- **Fuel prices and petrol POIs**: NavCore keeps a fuel price set in its petrol station category, and a
  `PA7311.ov2` file there makes the prices disappear ("no information available"). While a fuel set
  is on, MapsToTom keeps that category's places aside as `PA7311.ov2.mapstotom-parked` and puts them
  back if the fuel set is switched off.
- **Clock fix** (Broadcom units): old TomToms lose their internal clock, and this GPS engine
  starts from it. With QuickGPSFix it then looks for satellites in the wrong place and never
  gets a fix (deleting QuickGPSFix "fixes" it). The clock fix tells the engine to take the time
  from the satellites first. It is built from the TomTom's own system files and written to
  `gl/cfg/glconfig.xml`; remove it to undo.
- **Almanac** (GL1, GLL 185.5001.041, experimental and not offered in the app yet): see
  [docs/gps-almanac.md](gps-almanac.md).

### The GPS week rollover patches

GPS counts weeks in 10 bits, so the count wraps every 19.6 years. The last wrap, in April 2019, is
why these old units show wrong dates and lose satellites. These are the community fixes MapsToTom
uses or points to:

- **[TTconv](https://github.com/treysis/TTconv)** by treysis, for GL1 and Rider 2013 units. MapsToTom
  installs it. In its author's words:
  > After April 7, 2019 the Rider 2013 and devices with GL1 GPS chip (e.g. ONE 3rd) aren't able to
  > display the correct time anymore and lose some functions because of this.

  > Use of this patch is at your own risk!
- **[glgps fix for the Urban Rider K3](https://www.rima-lock.com/tomtom-urban-rider-K3-WNRO-fix.htm)**
  (rima-lock.com), for Broadcom GL2 units. It replaces `bin/glgps` by hand, the same kind of fix as
  MapsToTom's **glgps 9.541** step. MapsToTom doesn't download or include that file.

If your TomTom isn't fixed, try these in order:

1. Check TomTom HOME for a NavCore update. If your TomTom can get 9.501 or 9.541, that will most likely fix it.
2. If it doesn't, or you can't or don't want to update, you can look for a custom 9.5xx NavCore for your model
   on GPS and navigation device forums. Those files are unofficial, so use them at your
   own risk.
3. Or apply the fix for your GPS chip, which MapsToTom detects:

| GPS chip | Devices (community list) | Fix |
|---|---|---|
| Broadcom BCM4750 (GL2) | XXL Classic, ONE IQ Routes, XL IQ Routes, XL IQR2 / XL Classic, GO 750, GO 950, GO 540 / 740 / 940 LIVE, GO 750 / 950 LIVE | `glgps` from 9.541 in `bin` ([guide](https://www.rima-lock.com/tomtom-urban-rider-K3-WNRO-fix.htm#and_here_is_the_fix)) |
| Global Locate Hammerhead (GL1) | ONE XL, XL HDT, XL-S, ONE v4, XL, ONE 140, XL340, ONE 2nd Edition (Z1 to Z3), ONE 3rd Edition (Y2, Y4 to Y8) | [TTconv](https://github.com/treysis/TTconv) |
| SiRFstarIII | GO 510 to 930, GO 7000 Truck, ONE v1 to v3, ONE 3rd (v7, Y1, Y3), Rider 1 and 2 | The chip isn't affected: older NavCores misread its NMEA date. **NavCore 9.541 SE** is reported to fix it. Some flash unofficial firmware GSW 3.2.5tt3 or 3.6.0 instead. All unofficial: you'll have to find it yourself, and MapsToTom doesn't include or flash it |

The GPS fix (QuickGPSFix) doesn't need a patched NavCore. MapsToTom asks before changing the
TomTom's GPS software and offers to back up the files first.
