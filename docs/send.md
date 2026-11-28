# Send places and routes

[← MapsToTom](../README.md) · [Contents](../README.md#documentation)

<img src="send.png" alt="Itinerary screen: a Google Maps route as a list of stops ready to save to the TomTom" width="66%">

1. In Google Maps, make a route or open a place, then **Share**.
   - **Android:** choose **MapsToTom** in the share menu.
   - **Computer:** choose *Copy link*. With "Add Google Maps and ViaMichelin links as soon as I copy
     them" ticked, the link is added at once. Or paste it into the box and press **Add**.
   - **ViaMichelin:** plan the route on the website, then copy the whole address from the browser's
     address bar and paste it. Its stops come in order, and its route option (such as *avoid tolls*)
     is kept: see "Same roads" below.
2. Edit the list: reorder, rename (tap the name), switch Stop/Via, remove.
3. Send. Each **Send** uses USB when the TomTom is plugged in, and Bluetooth through the car link when it isn't:
   - **Send** on the **Itinerary** tab writes `itn/<name>.itn`.
     On the TomTom: *Itinerary planning → Options → Load itinerary*.
   - **Send** in **Add places** on the **POIs** tab adds the stops to a POI category (default "Google Maps") in the active map,
     with a pin icon. Points already in it are skipped.
     On the TomTom: *Navigate to → Point of Interest*.
   - **Export .itn…** saves the itinerary anywhere.

| Input | Example |
|---|---|
| Short link (also from the phone app) | `https://maps.app.goo.gl/…` |
| Directions, with stops and dragged via points | `https://www.google.com/maps/dir/Lisbon/Sintra/…/data=…` |
| Place | `https://www.google.com/maps/place/Torre+de+Belém/…` |
| Place ID, API and old-style links | `?cid=…`, `…/dir/?api=1&origin=…&destination=…`, `?q=38.7,-9.1` |
| Coordinates | `38.6916, -9.2160` or `38°41'29.8"N 9°12'57.6"W` |
| Address | `Praça do Comércio, Lisboa` (looked up on OpenStreetMap) |
| ViaMichelin route (the address bar) | `https://www.viamichelin.pt/routes/results?…&itinerary=…&tripConstraint=NO_TOLL` |

**Same roads:** Google and ViaMichelin links hold only the stops (and Google's dragged points), not
the road shape, so the TomTom plans its own route between them. Tick **Follow the same roads** to
add pass-through points along the road (from the public OSRM router, OpenStreetMap data).
When a ViaMichelin route avoids tolls, motorways, ferries or border crossings, MapsToTom ticks it
for you and takes the road from the Valhalla router instead, which can avoid them; the pass-through
points then keep the TomTom off those roads too. Low-emission zones can't be avoided this way.
Older TomToms may not load more than 48 points.

## Routes from GPX

**Open .itn or .gpx** on the Itinerary tab loads a route from Komoot, Strava, RideWithGPS or any
GPX file. The line is cut down to the 48 points older TomToms load, keeping the points that
shape it most (tested on real rides: at most about 200 m off the original line). Start and
finish are stops; the rest are pass-through points the TomTom follows without announcing.
