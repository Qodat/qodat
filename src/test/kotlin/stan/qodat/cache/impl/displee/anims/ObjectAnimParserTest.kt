package stan.qodat.cache.impl.displee.anims

import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ObjectAnimParserTest {

    @Test
    fun barbarianAssaultLocsGetServerAnimations() {
        for (machine in intArrayOf(20241, 20242, 20243, 21250)) {
            assertContentEquals(intArrayOf(5420), ObjectAnimParser.referenceAnimations(machine, null))
        }
        for (trap in intArrayOf(20135, 20230)) {
            assertContentEquals(intArrayOf(5076), ObjectAnimParser.referenceAnimations(trap, null))
        }
    }

    @Test
    fun configAnimationComesFirstWithoutDuplicates() {
        assertContentEquals(intArrayOf(5420), ObjectAnimParser.referenceAnimations(20241, 5420))
        assertContentEquals(intArrayOf(100, 5420), ObjectAnimParser.referenceAnimations(20241, 100))
        assertContentEquals(intArrayOf(100), ObjectAnimParser.referenceAnimations(1, 100))
        assertContentEquals(intArrayOf(), ObjectAnimParser.referenceAnimations(1, null))
    }

    @Test
    fun matchesWithoutCurrentVersionAreOutdated() {
        val dir = Files.createTempDirectory("object_anims")
        assertFalse(ObjectAnimParser.isUpToDate(dir))
        Files.writeString(dir.resolve(ObjectAnimParser.VERSION_FILE), "0")
        assertFalse(ObjectAnimParser.isUpToDate(dir))
        Files.writeString(dir.resolve(ObjectAnimParser.VERSION_FILE), ObjectAnimParser.MATCHES_VERSION.toString())
        assertTrue(ObjectAnimParser.isUpToDate(dir))
        dir.toFile().deleteRecursively()
    }
}
