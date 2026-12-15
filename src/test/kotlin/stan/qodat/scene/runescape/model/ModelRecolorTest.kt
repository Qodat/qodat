package stan.qodat.scene.runescape.model

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertSame

class ModelRecolorTest {

    @Test
    fun pairsChainInOrderLikeTheClient() {
        // Crystal body (item 23975): 24→61, 61→99, 41→82.
        val faces = shortArrayOf(24, 61, 41, 7)
        val out = ModelRecolor.apply(faces, shortArrayOf(24, 61, 41), shortArrayOf(61, 99, 82))
        assertContentEquals(shortArrayOf(99, 99, 82, 7), out)
    }

    @Test
    fun neverModifiesTheSharedSource() {
        val faces = shortArrayOf(1, 2)
        ModelRecolor.apply(faces, shortArrayOf(1), shortArrayOf(9))
        assertContentEquals(shortArrayOf(1, 2), faces)
    }

    @Test
    fun returnsSourceWhenThereIsNothingToApply() {
        val faces = shortArrayOf(1, 2)
        assertSame(faces, ModelRecolor.apply(faces, null, null))
        assertSame(faces, ModelRecolor.apply(faces, shortArrayOf(), shortArrayOf()))
    }

    @Test
    fun ignoresUnpairedTrailingEntries() {
        val out = ModelRecolor.apply(shortArrayOf(1, 2), shortArrayOf(1, 2), shortArrayOf(5))
        assertContentEquals(shortArrayOf(5, 2), out)
    }
}
