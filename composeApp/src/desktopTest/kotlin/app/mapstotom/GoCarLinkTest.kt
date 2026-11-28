package app.mapstotom

import app.mapstotom.core.*
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.file.Files
import java.util.zip.GZIPOutputStream
import kotlin.test.*

class GoCarLinkTest {
    /** A made-up program and a two-place patch for it: no TomTom file needed. */
    private val program = ByteArray(1_200_000) { (it * 7).toByte() }.also { it[1000] = 1; it[2000] = 2 }
    private val patch = NavCorePatch("test", "", "", listOf(
        NavCorePatch.Spot(1000, byteArrayOf(1), byteArrayOf(9)),
        NavCorePatch.Spot(2000, byteArrayOf(2), byteArrayOf(8)),
    ))
    private val template = "#!/bin/sh\nD=\${1:-x}\n# your unit's own program; empty when ttn.orig is missing\nSTOCK=\$(md5sum \"\$D/ttn.orig\")\necho go\n"

    /** kernel bytes, then a gzip'd newc cpio with bin/ttn, like a GO's ttsystem. */
    private fun ttsystem(ttn: ByteArray): ByteArray {
        val cpio = ByteArrayOutputStream()
        fun entry(name: String, data: ByteArray) {
            val n = name.toByteArray() + 0
            val h = "070701" + listOf(0, 0x81ed, 0, 0, 1, 0, data.size, 0, 0, 0, 0, n.size, 0).joinToString("") { "%08x".format(it) }
            cpio.write(h.toByteArray()); cpio.write(n)
            while (cpio.size() % 4 != 0) cpio.write(0)
            cpio.write(data)
            while (cpio.size() % 4 != 0) cpio.write(0)
        }
        entry("bin/ttn", ttn); entry("TRAILER!!!", ByteArray(0))
        val gz = ByteArrayOutputStream().also { GZIPOutputStream(it).use { z -> z.write(cpio.toByteArray()) } }
        return ByteArray(4096) { 0x55 } + gz.toByteArray()
    }

    private fun go(ttn: ByteArray = program): LocalFs {
        val d = Files.createTempDirectory("go").toFile()
        File(d, "ttsystem").writeBytes(ttsystem(ttn))
        File(d, "ttgo.bif").writeText("[TomTomGo]\n")
        return LocalFs(d)
    }

    @Test fun installsAndRemovesCleanly() {
        val fs = go()
        File(fs.root, "servicediscovery.txt").writeText("old\n")
        assertEquals(GoCarLinkState.FITS, goCarLinkState(fs, patch)?.state)
        installGoCarLink(fs, patch, template)

        val patched = fs.read("ttntools/ttn")!!
        assertTrue(patch.isApplied(patched))
        assertContentEquals(program, fs.read("ttntools/ttn.orig"))
        assertEquals(md5(patched), fs.read("ttntools/ttn.md5")!!.decodeToString().trim())
        val hook = fs.read("ttntools/ttntool.sh")!!.decodeToString()
        assertTrue("STOCK=${md5(program)}\n" in hook, hook)
        assertFalse("md5sum" in hook)
        assertEquals(CAR_LINK_DISCOVERY["servicediscovery.txt"], fs.read("servicediscovery.txt")!!.decodeToString())
        assertEquals(GoCarLinkState.INSTALLED, goCarLinkState(fs, patch)?.state)
        assertContentEquals(ttsystem(program), fs.read("ttsystem"))   // the system file is never changed

        File(fs.root, "ttntools/log.txt").writeText("1 flagged\n")
        File(fs.root, "ttntools/off").writeText("")
        assertTrue(goCarLinkState(fs, patch)!!.switchedOff)
        removeGoCarLink(fs, patch)
        assertFalse(fs.exists("ttntools"))
        assertEquals("old\n", fs.read("servicediscovery.txt")!!.decodeToString())
        assertFalse(fs.exists("herculesdiscovery.txt"))
        assertEquals(GoCarLinkState.FITS, goCarLinkState(fs, patch)?.state)
    }

    @Test fun leavesOtherToolsAlone() {
        val fs = go()
        fs.write("ttntools/ttntool.sh", "#!/bin/sh\n# someone else's\n".toByteArray())
        assertEquals(GoCarLinkState.FOREIGN, goCarLinkState(fs, patch)?.state)
        assertFails { installGoCarLink(fs, patch, template) }
        assertFails { removeGoCarLink(fs, patch) }
        assertEquals("#!/bin/sh\n# someone else's\n", fs.read("ttntools/ttntool.sh")!!.decodeToString())
    }

    @Test fun otherProgramGetsNoOffer() {
        val other = program.copyOf().also { it[1000] = 5 }
        val fs = go(other)
        assertNull(goCarLinkState(fs, patch))
        assertFails { installGoCarLink(fs, patch, template) }
        assertFalse(fs.exists("ttntools"))
    }

    @Test fun shippedHookHasStockLine() {
        val shipped = File("src/commonMain/composeResources/files/navcore/go950/ttntool.sh").readText()
        val out = goHookScript(shipped, "0123456789abcdef0123456789abcdef")
        assertTrue("\nSTOCK=0123456789abcdef0123456789abcdef\n" in out)
        assertFalse("md5sum \"\$D/ttn.orig\"" in out)
    }

    /** With -Pm2t.goTtsystem=<a GO 950's ttsystem>: the shipped patch gives the program that runs on our GO. */
    @Test fun realGo950Program() {
        val sys = System.getProperty("m2t.goTtsystem")?.let(::File)?.takeIf { it.isFile } ?: return
        val real = NavCorePatch.parse(File("src/commonMain/composeResources/files/navcore/9541-go950-carlink.json").readText())
        val d = Files.createTempDirectory("go").toFile()
        sys.copyTo(File(d, "ttsystem"))
        val fs = LocalFs(d)
        assertEquals(GoCarLinkState.TESTED, goCarLinkState(fs, real)?.state)
        installGoCarLink(fs, real, File("src/commonMain/composeResources/files/navcore/go950/ttntool.sh").readText())
        assertEquals("2eb7ffbc5629576a4055e739ddd7a54e", md5(fs.read("ttntools/ttn")!!))
        val hook = fs.read("ttntools/ttntool.sh")!!.decodeToString()
        assertTrue("STOCK=dc4a39233a004e8303f40ffab1e2666e\n" in hook)
        d.deleteRecursively()
    }
}
