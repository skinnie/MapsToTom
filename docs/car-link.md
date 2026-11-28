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
| A 9.5xx program but no `setconfig.txt` (TomTom's own system), and a 9.5xx system that waits for a start-up script | **Car link not set up (stock system)** with **Set up** | Set up at your own risk: built and checked on copies, not run on a real TomTom yet ([how it works](car-link-other-devices.md#stock-95xx-systems-one-xl-without-a-community-system)) |
| The same, on an older system that doesn't wait for a start-up script | **… fits, but needs a community system** | Nothing on this system can turn Live services on. Update the system, or install a community 9.5xx system for your model |
| Another 8.x or 9.x NavCore | **Car link patch not ported to NavCore … yet**, with a link to the porting guide | Move to a 9.5xx NavCore, or port the patch yourself |
| 7.x or older | **Car link isn't available on NavCore …** | These have no Live code. Update NavCore first |
| Already patched | **Car link patch installed** with **Remove** | Nothing |

A GO 550/750/950 keeps NavCore inside its system file, so it gets its own row in the same place:
**Car link not set up** with **Set up** (see the GO section below).

**GO 550/750/950 (model 37), NavCore 9.541:** connect the GO by USB, then **Settings → Add-ons → Car link not
set up → Set up**. These GOs have a built-in modem and keep NavCore inside the read-only system file, so MapsToTom
patches a copy and installs a start-up script instead; nothing is flashed. How it works and how to do it by hand:
[Car link on other TomToms](car-link-other-devices.md#go-550750950-model-37-navcore-9541-step-by-step).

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
