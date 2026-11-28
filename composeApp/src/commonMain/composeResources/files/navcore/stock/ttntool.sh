#!/bin/sh
# MapsToTom start-up hook for a TomTom with its own (stock) NavCore 9.5xx system whose program is on
# the card (ONE, XL and similar). /etc/rc runs this file before the navigation program (also after
# every USB connection) and waits for start_ttn_after_ttntools.
# It does what "model:x40" and "bton" in a community system's setconfig.txt do: the navigation program
# reads the unit's facts from /proc/barcelona, and this script lays other values over three of them
# (bind mounts in RAM; nothing is flashed, and the system file is never changed):
#   modelid 24 (a Live model, so the Live services menu shows) and handsfree 1.
# A unit that reports no Bluetooth hardware is left alone (TomTom's rc has removed its Bluetooth tools).
# The car link patch itself is in PNDNavigator on the card, put there by MapsToTom.
#   Undo for good: delete the ttntools folder (and use Remove in MapsToTom to put PNDNavigator back).
#   Skip: create a file named "off" in this folder (made automatically after 3 failed power-ups).
# Safety: a timer sets the start flag after 90 s whatever happens, so the unit cannot stay on the logo
# because of this script. 3 quick restarts (< 2 min apart) or 3 power-ups in a row that end within
# 90 s -> the unit's own values (TomTom's own menus) until the next power-up / until "off" is deleted.

D=${1:-/mnt/sdcard/ttntools/}
D=${D%/}
B=${M2T_ROOT:-}/proc/barcelona   # M2T_ROOT: only for MapsToTom's tests on a PC
FLAG=$D/start_ttn_after_ttntools
LOG=$D/log.txt
RUN=${M2T_ROOT:-}/var/run/m2t
MOUNTS=${M2T_ROOT:+$M2T_ROOT/mounts}; MOUNTS=${MOUNTS:-/proc/mounts}
mkdir -p $RUN
CLAIM=$RUN/claim.$$
T=90; [ -n "${M2T_ROOT:-}" ] && T=${M2T_T:-1}   # the safety timers (seconds; shorter only in tests)

log() { read u x < /proc/uptime; echo "$u $*" >> "$LOG"; return 0; }
late() { [ -d $CLAIM ]; }

STALE=; [ -f "$FLAG" ] && { rm -f "$FLAG"; STALE=1; }
( cd /; sleep $T; mkdir $CLAIM 2>/dev/null && { touch "$FLAG"; echo "guard: started the navigator after 90 s" >> "$LOG"; } ) </dev/null >/dev/null 2>&1 &

go() {
  if mkdir $CLAIM 2>/dev/null; then touch "$FLAG"; log "flagged"; else log "done (the guard had already flagged)"; fi
  exit 0
}

log "start"
[ -n "$STALE" ] && log "old start flag found and removed (this start may not have waited)"
if [ "$(wc -c < "$LOG")" -gt 65536 ]; then tail -n 200 "$LOG" > "$LOG.new" && mv "$LOG.new" "$LOG"; fi

read now x < /proc/uptime; now=${now%.*}
last=$(cat $RUN/last 2>/dev/null); last=${last:--1000}
quick=$(cat $RUN/quick 2>/dev/null); quick=${quick:-0}
if [ $((now - last)) -lt 120 ]; then quick=$((quick + 1)); else quick=0; fi
echo $now > $RUN/last
echo $quick > $RUN/quick

if [ ! -f $RUN/booted ]; then
  touch $RUN/booted
  boots=$(cat "$D/boots" 2>/dev/null); boots=${boots:-0}; boots=$((boots + 1))
  echo $boots > "$D/boots"
  ( cd /; sleep $T; rm -f "$D/boots" ) </dev/null >/dev/null 2>&1 &
  if [ $boots -ge 3 ] && [ ! -f "$D/off" ]; then
    touch "$D/off"; rm -f "$D/boots"; log "3 power-ups in a row ended within 90 s: off file made (delete it to try again)"
  fi
else
  rm -f "$D/boots"
fi

# lay $2 over /proc/barcelona/$1, once per power-up (a second run after USB finds it already there)
fake() {
  late && return 0
  if grep -q "barcelona/$1 " $MOUNTS 2>/dev/null; then log "$1 already $(cat $B/$1)"; return 0; fi
  [ -e "$B/$1" ] || { log "$1: not on this unit, left alone"; return 0; }
  echo "$2" > $RUN/$1 && mount -o bind $RUN/$1 $B/$1 2>> "$LOG"
  log "$1 now $(cat $B/$1)"
}
real() {
  for k in modelid handsfree; do
    grep -q "barcelona/$k " $MOUNTS 2>/dev/null && umount $B/$k && log "$k back to the unit's own"
  done
  go
}

[ -f "$D/off" ] && { log "off file: the unit's own values"; real; }
[ -f $RUN/fellback ] && { log "fell back earlier in this power-up"; real; }
[ $quick -ge 3 ] && { touch $RUN/fellback; log "3 quick restarts: the unit's own values"; real; }

log "unit reports model $(cat $B/modelid 2>/dev/null), bluetooth $(cat $B/bluetooth 2>/dev/null)"
# without Bluetooth hardware TomTom's rc has already removed the Bluetooth tools: nothing to link with
[ "$(cat $B/bluetooth 2>/dev/null)" = "0" ] && { log "this unit reports no Bluetooth: the unit's own values"; real; }
fake modelid 24
fake handsfree 1
go
