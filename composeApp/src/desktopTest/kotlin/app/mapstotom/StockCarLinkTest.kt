package app.mapstotom

import app.mapstotom.core.*
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.file.Files
import java.util.concurrent.TimeUnit
import java.util.zip.GZIPOutputStream
import kotlin.test.*

class StockCarLinkTest {
    private val program = ByteArray(1_200_000) { (it * 7).toByte() }.also { it[1000] = 1; it[2000] = 2 }
    private val patch = NavCorePatch("test", "", "", listOf(
        NavCorePatch.Spot(1000, byteArrayOf(1), byteArrayOf(9)),
        NavCorePatch.Spot(2000, byteArrayOf(2), byteArrayOf(8)),
    ))
    private val hookFile = File("src/commonMain/composeResources/files/navcore/stock/ttntool.sh")
    private val waitingRc = "#!/bin/sh\nttntool=\"ttntool.sh\"\nwhile [ ! -f \${sdmnt}/\${ttntooldir}/start_ttn_after_ttntools ]; do sleep 1; done\n"
    private val oldRc = "#!/bin/sh\nttntool=\"ttntool.sh\"\nstart_ttntool\n"

    private fun ttsystem(rc: String): ByteArray {
        val cpio = ByteArrayOutputStream()
        fun entry(name: String, data: ByteArray) {
            val n = name.toByteArray() + 0
            val h = "070701" + listOf(0, 0x81ed, 0, 0, 1, 0, data.size, 0, 0, 0, 0, n.size, 0).joinToString("") { "%08x".format(it) }
            cpio.write(h.toByteArray()); cpio.write(n)
            while (cpio.size() % 4 != 0) cpio.write(0)
            cpio.write(data)
            while (cpio.size() % 4 != 0) cpio.write(0)
        }
        entry("bin/ttn", "/mnt/sdcard/PNDNavigator".toByteArray()); entry("etc/rc", rc.toByteArray()); entry("TRAILER!!!", ByteArray(0))
        val gz = ByteArrayOutputStream().also { GZIPOutputStream(it).use { z -> z.write(cpio.toByteArray()) } }
        return ByteArray(4096) { 0x55 } + gz.toByteArray()
    }

    private fun card(rc: String = waitingRc): LocalFs {
        val d = Files.createTempDirectory("one").toFile()
        File(d, "ttsystem").writeBytes(ttsystem(rc))
        File(d, "ttgo.bif").writeText("[TomTomGo]\n")
        File(d, NAVCORE_PATH).writeBytes(program)
        return LocalFs(d)
    }

    @Test fun installsAndRemovesCleanly() {
        val fs = card()
        File(fs.root, "servicediscovery.txt").writeText("old\n")
        assertEquals(StockCarLinkState.FITS, stockCarLinkState(fs, patch)?.state)
        installStockCarLink(fs, patch, hookFile.readText())
        assertTrue(patch.isApplied(fs.read(NAVCORE_PATH)!!))
        assertContentEquals(program, fs.read(NAVCORE_BACKUP))
        assertEquals(hookFile.readText(), fs.read("ttntools/ttntool.sh")!!.decodeToString())
        assertEquals(CAR_LINK_DISCOVERY["servicediscovery.txt"], fs.read("servicediscovery.txt")!!.decodeToString())
        assertEquals(StockCarLinkState.INSTALLED, stockCarLinkState(fs, patch)?.state)
        assertContentEquals(ttsystem(waitingRc), fs.read("ttsystem"))

        installStockCarLink(fs, patch, hookFile.readText())   // again: no harm, still installed
        assertEquals(StockCarLinkState.INSTALLED, stockCarLinkState(fs, patch)?.state)
        assertContentEquals(program, fs.read(NAVCORE_BACKUP))

        File(fs.root, "ttntools/log.txt").writeText("1 flagged\n")
        removeStockCarLink(fs, patch)
        assertFalse(fs.exists("ttntools"))
        assertContentEquals(program, fs.read(NAVCORE_PATH))
        assertFalse(fs.exists(NAVCORE_BACKUP))
        assertEquals("old\n", fs.read("servicediscovery.txt")!!.decodeToString())
        assertEquals(StockCarLinkState.FITS, stockCarLinkState(fs, patch)?.state)
    }

    @Test fun communitySystemOlderSystemAndOtherToolsAreLeftAlone() {
        val community = card().also { it.write("Config/setconfig.txt", "model:x40\r\nbton\r\n".toByteArray()) }
        assertNull(stockCarLinkState(community, patch))
        assertNull(stockCarLinkState(card(oldRc), patch))   // its start-up doesn't wait for a hook
        val other = card().also { it.write(NAVCORE_PATH, program.copyOf().also { p -> p[1000] = 5 }) }
        assertNull(stockCarLinkState(other, patch))

        val foreign = card().also { it.write("ttntools/ttntool.sh", "#!/bin/sh\n# someone else's\n".toByteArray()) }
        assertEquals(StockCarLinkState.FOREIGN, stockCarLinkState(foreign, patch)?.state)
        assertFails { installStockCarLink(foreign, patch, hookFile.readText()) }
        assertFails { removeStockCarLink(foreign, patch) }
        assertContentEquals(program, foreign.read(NAVCORE_PATH))
    }

    // ---------------------------------------------------------------- the hook itself, run with sh on a fake root

    private class Unit(val root: File) {
        val tools = File(root, "card/ttntools").also { it.mkdirs() }
        val proc = File(root, "proc/barcelona").also { it.mkdirs() }
        val bin = File(root, "fakebin").also { it.mkdirs() }
        init {
            // mount -o bind SRC DST / umount DST, as busybox does them on the TomTom: lay a file over another and back
            File(bin, "mount").writeText("#!/bin/sh\ncp \"\$4\" \"\$4.real\" && cp \"\$3\" \"\$4\" && echo \"none \${4#\$M2T_ROOT} none bind 0 0\" >> \$M2T_ROOT/mounts\n")
            File(bin, "umount").writeText("#!/bin/sh\nmv \"\$1.real\" \"\$1\" && grep -v \" \${1#\$M2T_ROOT} \" \$M2T_ROOT/mounts > \$M2T_ROOT/m.new; mv \$M2T_ROOT/m.new \$M2T_ROOT/mounts\n")
            bin.listFiles()!!.forEach { it.setExecutable(true) }
            File(root, "mounts").writeText("")
        }
        fun facts(modelid: String, bluetooth: String, handsfree: String) {
            File(proc, "modelid").writeText("$modelid\n"); File(proc, "bluetooth").writeText("$bluetooth\n"); File(proc, "handsfree").writeText("$handsfree\n")
        }
        fun value(k: String) = File(proc, k).readText().trim()
        fun run(script: File, timer: Int = 1) {
            File(tools, "start_ttn_after_ttntools").delete()
            val p = ProcessBuilder("sh", script.path, tools.path + "/").redirectErrorStream(true)
            p.environment()["M2T_ROOT"] = root.path
            p.environment()["M2T_T"] = "$timer"
            p.environment()["PATH"] = bin.path + ":" + System.getenv("PATH")
            val proc = p.start()
            assertTrue(proc.waitFor(20, TimeUnit.SECONDS))
            assertEquals(0, proc.exitValue(), proc.inputStream.readBytes().decodeToString())
            assertTrue(File(tools, "start_ttn_after_ttntools").exists(), "the hook must always let the navigator start")
        }
        fun log() = File(tools, "log.txt").readText()
    }

    private fun unit() = Unit(Files.createTempDirectory("unit").toFile())

    @Test fun hookShowsALiveModelAndCanStepBack() {
        val u = unit()
        u.facts("34", "1", "0")
        u.run(hookFile)
        assertEquals("24", u.value("modelid")); assertEquals("1", u.value("handsfree")); assertEquals("1", u.value("bluetooth"))
        assertTrue("unit reports model 34, bluetooth 1" in u.log(), u.log())

        u.run(hookFile)                       // a second run in the same power-up (after USB): nothing laid twice
        assertEquals(2, File(u.root, "mounts").readLines().size)
        assertTrue("modelid already 24" in u.log())

        File(u.tools, "off").writeText("")    // off file: the unit's own values back
        u.run(hookFile)
        assertEquals("34", u.value("modelid")); assertEquals("0", u.value("handsfree"))
        assertEquals("", File(u.root, "mounts").readText())
    }

    @Test fun hookLeavesAUnitWithoutBluetoothAlone() {
        val u = unit()
        u.facts("34", "0", "0")
        u.run(hookFile)
        assertEquals("34", u.value("modelid"))
        assertTrue("reports no Bluetooth" in u.log(), u.log())
    }

    @Test fun hookSwitchesItselfOffAfterThreeFailedPowerUps() {
        val u = unit()
        u.facts("34", "1", "0")
        repeat(3) { File(u.root, "var/run/m2t").deleteRecursively(); u.run(hookFile, timer = 10) }   // each run a new power-up, no 90 s survived
        assertTrue(File(u.tools, "off").exists(), u.log())
    }

    /** With -Pm2t.stockTtsystem=<a stock 9.5xx system for a ONE/XL>: its start-up waits for the hook. */
    @Test fun realStockSystemWaitsForTheHook() {
        val sys = System.getProperty("m2t.stockTtsystem")?.let(::File)?.takeIf { it.isFile } ?: return
        val d = Files.createTempDirectory("one").toFile()
        sys.copyTo(File(d, "ttsystem"))
        assertTrue(stockSystemWaitsForHook(LocalFs(d)))
        d.deleteRecursively()
    }
}
