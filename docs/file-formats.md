# File formats

[← MapsToTom](../README.md) · [Contents](../README.md#documentation)

- **`.itn`**: one line per point, `lon|lat|name|flag|`, coordinates ×100000, Windows-1252 text.
  Flag 4 = departure, 2 = stop or destination, 0 = pass-through.
- **`.ov2`**: type-2 records: type byte, record length, longitude and latitude ×100000
  (little-endian), zero-terminated name.
- **Fuel set `.ov2`**: a 21-byte `d` header (byte 0x0d = 0x08 marks fuel prices, a set id at
  0x09, a checksum at 0x10), then per station a type-0x1d record: payload length, lon, lat, flags
  0x06, a 24-bit id `0x800000 | index`, and the name as 2-byte units (Latin-1 is the byte plus `!`).
- **`.fpf`** (FPF0): fuel type at 0x08, update time, the area, then one u16 price in cents per
  station index (0 = not sold).
- **`.gpi`** (read only): a tree of records `u16 type, u16 flags, u32 size` (+ `u32` own-data
  size when flags & 8). Group 9 → areas 8 → places 2 (lat/lon in semicircles, name, category
  ref 6); categories 7 and bitmaps 5 hang off the group. Text is a list of language-tagged
  strings; the code page is in record 1.
