package app.mapstotom.core

/*
 * The car link on TomToms whose navigation program is inside the read-only system file (`ttsystem`), like the
 * GO 550/750/950 (model 37) on NavCore 9.541. The program can't be patched where it is, so MapsToTom reads it out of
 * the unit's own ttsystem, patches a copy (files/navcore/9541-go950-carlink.json) and installs a start-up hook in
 * `ttntools/`. TomTom's own start-up script runs `ttntools/ttntool.sh` before the navigation program on every start;
 * the hook swaps the patched copy into the RAM disk and hides the built-in modem. Nothing is flashed and ttsystem is
 * never changed. Deleting `ttntools/` undoes it. Map licence checks are not touched.
 */

const val GO_TOOLS = "ttntools"
const val GO_HOOK = "$GO_TOOLS/ttntool.sh"
private const val GO_PROGRAM = "$GO_TOOLS/ttn"
private const val GO_PROGRAM_MD5 = "$GO_TOOLS/ttn.md5"
private const val GO_ORIGINAL = "$GO_TOOLS/ttn.orig"
/** Files the hook makes or reads, removed with the patch. */
internal val GO_HOOK_FILES = listOf("off", "keepmodem", "ttnlog", "boots", "log.txt", "ttn.log", "ttn.log.new", "log.txt.new",
    "start_ttn_after_ttntools")

/** Program builds the GO patch was checked on: stock 9.541, and our GO 950 (which runs it). */
private val GO_TESTED_MD5 = setOf("dc4a39233a004e8303f40ffab1e2666e")
private val GO_STOCK_MD5 = setOf("45bcc403d025a38d82f26cc5f47ebba8")

/**
 * NONE: no program in a ttsystem, or one the patch doesn't fit. TESTED: the build that runs patched on a real GO 950.
 * FITS: another build with the same code at every patch site (e.g. stock 9.541: applies, not yet run on a unit).
 * INSTALLED: our hook and a patched copy of this unit's own program. FOREIGN: a ttntools folder that isn't ours.
 */
enum class GoCarLinkState { NONE, TESTED, FITS, INSTALLED, FOREIGN }

class GoCarLink(val state: GoCarLinkState, val stock: Boolean, val switchedOff: Boolean)

/** The program inside this unit's ttsystem, or null when there is no ttsystem with one. */
fun goProgram(fs: DeviceFs): ByteArray? {
    val sys = fs.read("ttsystem") ?: return null
    return runCatching { TtSystem.extract(sys) { it == "bin/ttn" }["bin/ttn"] }.getOrNull()?.takeIf { it.size > 1_000_000 }
}

fun goCarLinkState(fs: DeviceFs, patch: NavCorePatch, program: ByteArray? = goProgram(fs)): GoCarLink? {
    val ttn = program ?: return null
    val sum = md5(ttn)
    val fits = patch.fits(ttn)
    val off = fs.exists("$GO_TOOLS/off")
    if (fs.exists(GO_HOOK)) {
        val copy = fs.read(GO_PROGRAM)
        val ours = copy != null && patch.isApplied(copy) && fs.read(GO_ORIGINAL)?.let(::md5) == sum &&
            fs.read(GO_PROGRAM_MD5)?.toString(Charsets.US_ASCII)?.trim()?.take(32) == md5(copy)
        return GoCarLink(if (ours) GoCarLinkState.INSTALLED else GoCarLinkState.FOREIGN, sum in GO_STOCK_MD5, off)
    }
    if (!fits) return null
    return GoCarLink(if (sum in GO_TESTED_MD5) GoCarLinkState.TESTED else GoCarLinkState.FITS, sum in GO_STOCK_MD5, false)
}

/** The hook with this unit's original program checksum written in, as it ran on the GO 950. */
fun goHookScript(template: String, originalMd5: String): String {
    val lines = template.replace("\r\n", "\n").lines()
    val i = lines.indexOfFirst { it.startsWith("STOCK=") }
    require(i >= 0) { "The start-up script has no STOCK line" }
    val out = lines.toMutableList()
    out[i] = "STOCK=$originalMd5"
    if (i > 0 && out[i - 1].startsWith("#") && "ttn.orig" in out[i - 1]) out[i - 1] = "# the unit's own program (written in by MapsToTom)"
    return out.joinToString("\n")
}

internal fun writeChecked(fs: DeviceFs, path: String, data: ByteArray) {
    fs.write(path, data)
    check(fs.read(path)?.contentEquals(data) == true) { "The TomTom didn't store $path correctly" }
}

/**
 * Patches a copy of the unit's own program and installs the start-up hook and the discovery files.
 * The hook script is written last: until it exists, TomTom's start-up ignores the folder.
 */
fun installGoCarLink(fs: DeviceFs, patch: NavCorePatch, hookTemplate: String) {
    val ttn = goProgram(fs) ?: error("No navigation program found in this TomTom's ttsystem")
    if (fs.exists(GO_HOOK)) {
        val st = goCarLinkState(fs, patch, ttn)?.state
        require(st == GoCarLinkState.INSTALLED) { "This TomTom already has another $GO_HOOK. Remove the $GO_TOOLS folder first if you don't need it." }
    }
    val patched = patch.apply(ttn)
    val free = fs.freeSpace()
    require(free == null || free > 3L * ttn.size) { "Not enough free space on the TomTom: it needs about %.0f MB".format(3.0 * ttn.size / 1e6) }
    fs.delete(GO_HOOK) // a reinstall: no half-written folder may run
    writeChecked(fs, GO_ORIGINAL, ttn)
    writeChecked(fs, GO_PROGRAM, patched)
    writeChecked(fs, GO_PROGRAM_MD5, (md5(patched) + "\n").toByteArray())
    for (f in listOf("off", "boots", "start_ttn_after_ttntools")) fs.delete("$GO_TOOLS/$f")
    for ((file, text) in CAR_LINK_DISCOVERY) {
        val old = fs.read(file)
        if (old != null && !old.contentEquals(text.toByteArray()) && !fs.exists(file + KEPT)) fs.write(file + KEPT, old)
        fs.write(file, text.toByteArray())
    }
    writeChecked(fs, GO_HOOK, goHookScript(hookTemplate, md5(ttn)).toByteArray())
}

/** Removes the hook first (so a half-removed folder can't run), then the rest, and puts the discovery files back. */
fun removeGoCarLink(fs: DeviceFs, patch: NavCorePatch) {
    val st = goCarLinkState(fs, patch)?.state
    require(st == GoCarLinkState.INSTALLED) { "The $GO_TOOLS folder on this TomTom wasn't made by MapsToTom, so it's left alone." }
    check(fs.delete(GO_HOOK)) { "Couldn't delete $GO_HOOK" }
    for (f in listOf(GO_PROGRAM, GO_PROGRAM_MD5, GO_ORIGINAL)) fs.delete(f)
    for (f in GO_HOOK_FILES) fs.delete("$GO_TOOLS/$f")
    if (fs.list(GO_TOOLS).isEmpty()) fs.delete(GO_TOOLS)
    for (file in CAR_LINK_DISCOVERY.keys) {
        val old = fs.read(file + KEPT)
        if (old != null) { fs.write(file, old); fs.delete(file + KEPT) } else if (fs.exists(file)) fs.delete(file)
    }
}
