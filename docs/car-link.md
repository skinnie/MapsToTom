# Car link: Live services through an Android phone

[← MapsToTom](../README.md) · [Contents](../README.md#documentation)

<p>
  <img src="carlink.png" alt="Car link screen: a GO 950 online, with the log of its Live requests" width="66%">
  <img src="phone-carlink.png" alt="Car link screen on a phone" width="25%">
</p>

Once the TomTom connects, the whole app knows which device it is. Its Bluetooth helper reports the model, GPS chip and GPS program version, so the header shows it, every **Send** can use it, and QuickGPSFix is prepared for that GPS without a USB connection. MapsToTom remembers up to 8 TomToms and picks the one connected. The helper on the card must be the current version.

The phone plays the TomTom's Bluetooth mobile phone, so a NavCore 9 TomTom gets Live services in the
car with nothing to host: the app is the modem (Bluetooth Dial-up Networking, AT commands), runs the
PPP link itself, and answers the Live services on 192.168.77.1:8080 from public data:

- **Traffic:** TomTom's traffic incidents, with your own free key from developer.tomtom.com
  (Car link tab). Without a key the TomTom gets no incidents.
- **Weather:** Open-Meteo, no key.
- **Fuel prices:** today's prices for the fuel set installed from this phone (POIs tab), from the
  same open sources. The phone keeps the last prices and answers at once, and refreshes them in the
  background every hour. The first request for a fuel type has to download the prices, which can take a few
  minutes for big countries; if the TomTom gives up, ask again a little later.
- Anything else the TomTom opens goes to the internet through the phone.

**Set it up (ONE v4 and other units with the community system, NavCore 9.5xx):**

1. Connect the TomTom by USB (or its card in a card reader). Open the **Settings** tab and look under
   **Add-ons** for the row **Car link patch not installed**, and press **Install** (see the table below).
   It warns you, offers a backup, keeps the original on the card and can undo it (**Remove** on the
   same row). It also writes the discovery files that point the TomTom at `192.168.77.1:8080`, and
   turns Live services and Bluetooth on. Then do a full restart of the TomTom.
2. On the phone: **Car link** tab, paste your TomTom traffic key, press **Start**, then **Make phone visible**.
3. On the TomTom: phone menu, find phones, pick this phone. The app answers the PIN (0000) itself.
4. When the TomTom asks, set up data. Leave the link running; Android shows a notification while it is on.

### Where the patch button is, and when it shows

The button only shows with the TomTom connected by USB or card reader, in **Settings → Add-ons**. What that
row says depends on the NavCore MapsToTom finds on the card:

| The card has | Settings → Add-ons shows | What to do |
|---|---|---|
| A community 9.5xx system (`PNDNavigator` and `Config/setconfig.txt` on the card), NavCore 9.541 | **Car link patch not installed** with **Install** | Press Install |
| The same, NavCore 9.510 or 9.530 | **Car link patch: not tested on NavCore …** with **Install** | Install at your own risk |
| A 9.5xx program but no `setconfig.txt` (a plain TomTom system) | **… fits, but needs a community system** | The patch fits, but nothing on this system can turn Live services on. Install a community 9.5xx system for your model first |
| Another 8.x or 9.x NavCore | **Car link patch not ported to NavCore … yet**, with a link to the porting guide | Move to a 9.5xx NavCore, or port the patch yourself |
| 7.x or older | **Car link isn't available on NavCore …** | These have no Live code. Update NavCore first |
| Already patched | **Car link patch installed** with **Remove** | Nothing |

A GO 550/750/950 runs NavCore from its internal flash, not from a file MapsToTom can patch, so the app
has no button for it yet and may show "not ported". Use the GO steps below instead.

**GO 550/750/950 (model 37):** these have a built-in modem and run NavCore from read-only flash,
so the ONE v4 patch isn't enough. Their own patch, a start-up script and step-by-step instructions
are in [docs/car-link-other-devices.md](car-link-other-devices.md).

**Other TomToms and NavCore versions:** the patch checks 9.510, 9.530 and 9.541. Other 8.x and 9.x
versions with the Live code need a port, which you can build with the
[porting guide](navcore-survey.md#porting-the-patch). 7.x and older don't have the Live code.
First check TomTom HOME for an update. **We don't build patches for other devices.**

Good to know:
- Map licences and activation are never touched.
- Phones that already offer their own Bluetooth dial-up (some Samsungs) may be picked instead of MapsToTom.
- If the TomTom says "Traffic not available for your region", MapsToTom doesn't know your map's
  traffic key yet: see [the guide](car-link-other-devices.md#needs-adding-in-mapstotom-your-maps-traffic-key).
- If you removed the pairing on one side only and the TomTom then rejects pairing, remove it on
  both sides and restart the TomTom.

Status: the link and the services pass the tests (22 recorded TomTom requests answered byte for
byte, plus a whole dial-up session) and work in real use with an Android tablet on a ONE v4 and a
GO 950 LIVE (NavCore 9.541): traffic, weather and fuel prices, both TomToms paired to the same tablet.

MapsToTom needs Android 8 or newer. For an old rooted Android 4.0–4.1 phone kept in the car, the
separate **TT Link** app does the same job with the same services (written in Go, tested against the
same 22 recordings): see [ttlink/README.md](../ttlink/README.md).
