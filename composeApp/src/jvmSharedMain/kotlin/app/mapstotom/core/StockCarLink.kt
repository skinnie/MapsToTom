package app.mapstotom.core

/*
 * The car link on a TomTom with its own (stock) NavCore 9.5xx system whose program is on the card (PNDNavigator: ONE,
 * XL and similar). A community system turns Live services on with "model:x40" and "bton" in setconfig.txt: its start-up
 * script shows the navigation program other values in /proc/barcelona (the unit's facts, which the program reads
 * through TomTom's HAL). A stock system has no setconfig.txt, but its own start-up script runs ttntools/ttntool.sh and
 * waits for it before starting the program. MapsToTom's hook (files/navcore/stock/ttntool.sh) lays the same values
 * over /proc/barcelona there (model 24 and hands-free; bind mounts in RAM), and PNDNavigator gets the usual car link
 * patch. Nothing is flashed and ttsystem is never changed. Not run on a real TomTom yet.
 */

/** The first line of our hook after "#!/bin/sh": anything else in ttntools/ttntool.sh is someone else's. */
private const val STOCK_HOOK_MARK = "# MapsToTom start-up hook for a TomTom with its own (stock) NavCore 9.5xx system"

/** FITS: the patch fits PNDNavigator (or it's patched) and the system waits for a hook. FOREIGN: another ttntools hook. */
enum class StockCarLinkState { FITS, INSTALLED, FOREIGN }

/** [tested]: PNDNavigator is the build the patch was made on (the stock-system route itself is not run on a unit yet). */
class StockCarLink(val state: StockCarLinkState, val tested: Boolean, val switchedOff: Boolean)

/** The stock start-up script, when it runs ttntools/ttntool.sh and waits for start_ttn_after_ttntools (9.5xx systems). */
fun stockSystemWaitsForHook(fs: DeviceFs): Boolean {
    val sys = fs.read("ttsystem") ?: return false
    val rc = runCatching { TtSystem.extract(sys) { it == "etc/rc" }["etc/rc"] }.getOrNull()?.decodeToString() ?: return false
    return "ttntool.sh" in rc && "start_ttn_after_ttntools" in rc
}

/** Null when this route doesn't apply: a community system (setconfig.txt), no PNDNavigator the patch fits, or an older system. */
fun stockCarLinkState(fs: DeviceFs, patch: NavCorePatch, waits: () -> Boolean = { stockSystemWaitsForHook(fs) }): StockCarLink? {
    if (readSetConfig(fs) != null) return null
    val nc = navCoreState(fs, patch)
    if (nc != NavCoreState.ORIGINAL && nc != NavCoreState.COMPATIBLE && nc != NavCoreState.PATCHED) return null
    if (!waits()) return null
    val tested = nc == NavCoreState.ORIGINAL || (nc == NavCoreState.PATCHED && fs.read(NAVCORE_BACKUP)?.let(::md5) == NAVCORE_ORIGINAL_MD5)
    val off = fs.exists("$GO_TOOLS/off")
    if (fs.exists(GO_HOOK)) {
        val ours = fs.read(GO_HOOK)?.decodeToString()?.contains(STOCK_HOOK_MARK) == true
        return StockCarLink(if (ours && nc == NavCoreState.PATCHED) StockCarLinkState.INSTALLED else if (ours) StockCarLinkState.FITS
            else StockCarLinkState.FOREIGN, tested, off)
    }
    return StockCarLink(StockCarLinkState.FITS, tested, false)
}

/** Patches PNDNavigator, writes the discovery files, then the hook (last: until it exists, the start-up ignores the folder). */
fun installStockCarLink(fs: DeviceFs, patch: NavCorePatch, hook: String) {
    val st = stockCarLinkState(fs, patch)?.state
    require(st != null) { "This TomTom doesn't have a stock 9.5xx system with a NavCore the patch fits." }
    require(st != StockCarLinkState.FOREIGN) { "This TomTom already has another $GO_HOOK. Remove the $GO_TOOLS folder first if you don't need it." }
    require(STOCK_HOOK_MARK in hook) { "Wrong start-up script" }
    fs.delete(GO_HOOK)
    if (navCoreState(fs, patch) == NavCoreState.PATCHED) {
        for ((file, text) in CAR_LINK_DISCOVERY) fs.write(file, text.toByteArray())
    } else putPatchedNavCore(fs, patch)
    for (f in listOf("off", "boots", "start_ttn_after_ttntools")) fs.delete("$GO_TOOLS/$f")
    writeChecked(fs, GO_HOOK, hook.replace("\r\n", "\n").toByteArray())
}

/** Removes the hook first, then puts PNDNavigator and the discovery files back. */
fun removeStockCarLink(fs: DeviceFs, patch: NavCorePatch) {
    val st = stockCarLinkState(fs, patch)?.state
    require(st == StockCarLinkState.INSTALLED || st == StockCarLinkState.FITS && fs.exists(GO_HOOK)) {
        "The $GO_TOOLS folder on this TomTom wasn't made by MapsToTom, so it's left alone." }
    check(fs.delete(GO_HOOK)) { "Couldn't delete $GO_HOOK" }
    for (f in GO_HOOK_FILES) fs.delete("$GO_TOOLS/$f")
    if (fs.list(GO_TOOLS).isEmpty()) fs.delete(GO_TOOLS)
    if (fs.exists(NAVCORE_BACKUP)) removeCarLinkPatch(fs, patch)
}
