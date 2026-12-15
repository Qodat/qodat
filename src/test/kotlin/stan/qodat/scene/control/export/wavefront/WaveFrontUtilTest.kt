package stan.qodat.scene.control.export.wavefront

import qodat.cache.definition.ModelDefinition
import qodat.cache.models.FaceNormal
import qodat.cache.models.VertexNormal
import stan.qodat.util.HslPalette
import java.io.PrintWriter
import java.io.StringWriter
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals

class WaveFrontUtilTest {

    @Test
    fun missingTexturesUseThePaletteColourAndDefaultAlpha() {
        val definition = ColorOnlyModelDefinition(colors = shortArrayOf(0))
        val color = assertIs<WaveFrontMaterial.Color>(definition.getFaceMaterial(0))
        assertPalette(0, color)
        assertEquals(0.0, color.alpha)
    }

    @Test
    fun textureIdMinusOneStillUsesColorPath() {
        val hsl = packedHsl(21, 7, 127)
        val definition = ColorOnlyModelDefinition(
            colors = shortArrayOf(hsl),
            textures = shortArrayOf((-1).toShort())
        )
        assertPalette(hsl.toInt(), assertIs<WaveFrontMaterial.Color>(definition.getFaceMaterial(0)))
    }

    @Test
    fun usesTheClientHslPaletteNotGenericHsb() {
        // Bow of faerdhinen base colour; generic HSB gave a different shade than the viewer.
        val hsl = (-32535).toShort()
        val material = assertIs<WaveFrontMaterial.Color>(
            ColorOnlyModelDefinition(colors = shortArrayOf(hsl)).getFaceMaterial(0)
        )
        assertPalette(hsl.toInt() and 0xFFFF, material)
    }

    @Test
    fun passedFaceColoursReplaceTheRawOnes() {
        val replacement = packedHsl(0, 0, 127)
        val definition = ColorOnlyModelDefinition(colors = shortArrayOf(10))
        val raw = assertIs<WaveFrontMaterial.Color>(definition.getFaceMaterial(0))
        val recolored = assertIs<WaveFrontMaterial.Color>(
            definition.getFaceMaterial(0, faceColors = shortArrayOf(replacement))
        )
        assertPalette(replacement.toInt(), recolored)
        assertNotEquals(raw, recolored)
    }

    @Test
    fun faceAlphaIsUnsignedAndScaledToUnitInterval() {
        val definition = ColorOnlyModelDefinition(
            colors = shortArrayOf(0, 0, 0),
            alphas = byteArrayOf(0, 0x80.toByte(), (-1).toByte())
        )
        assertEquals(0.0, (definition.getFaceMaterial(0) as WaveFrontMaterial.Color).alpha)
        assertEquals(128.0 / 255.0, (definition.getFaceMaterial(1) as WaveFrontMaterial.Color).alpha, 1e-9)
        assertEquals(1.0, (definition.getFaceMaterial(2) as WaveFrontMaterial.Color).alpha)
    }

    @Test
    fun mtlDissolveIsOpacitySoTransparencyIsInverted() {
        fun mtl(material: WaveFrontMaterial) = StringWriter().also { out ->
            PrintWriter(out).use { material.encodeMtl(it, Path.of(".")) }
        }.toString()
        assertFalse(mtl(WaveFrontMaterial.Color(1.0, 1.0, 1.0, 0.0)).lines().any { it.startsWith("d ") })
        // RuneScape alpha 204/255 is mostly see-through, so MTL opacity must be 0.2, not 0.8.
        val line = mtl(WaveFrontMaterial.Color(1.0, 1.0, 1.0, 0.8)).lines().single { it.startsWith("d ") }
        assertEquals(0.2, line.removePrefix("d ").toDouble(), 1e-9)
    }

    @Test
    fun getFaceMaterialsCoversEveryFaceAndDeduplicatesEqualColors() {
        val definition = ColorOnlyModelDefinition(
            colors = shortArrayOf(0, 0, packedHsl(10, 3, 40)),
            alphas = byteArrayOf(0, 0, 0)
        )
        val materials = definition.getFaceMaterials()
        assertEquals(3, materials.size)
        assertEquals(materials[0], materials[1])
        assertEquals(2, materials.toSet().size)
        assertEquals(0, ColorOnlyModelDefinition(colors = shortArrayOf()).getFaceMaterials().size)
    }

    private fun packedHsl(hue: Int, saturation: Int, lightness: Int): Short =
        ((hue and 0x3f shl 10) or (saturation and 0x07 shl 7) or (lightness and 0x7f)).toShort()

    private fun assertPalette(hsl: Int, material: WaveFrontMaterial.Color) {
        val rgb = HslPalette.rgb(hsl)
        assertEquals((rgb shr 16 and 0xFF) / 255.0, material.r, 1e-9)
        assertEquals((rgb shr 8 and 0xFF) / 255.0, material.g, 1e-9)
        assertEquals((rgb and 0xFF) / 255.0, material.b, 1e-9)
    }

    private class ColorOnlyModelDefinition(
        private val colors: ShortArray,
        private val alphas: ByteArray? = null,
        private val textures: ShortArray? = null,
    ) : ModelDefinition {
        override fun getName() = "color-only"
        override fun getVertexCount() = 0
        override fun getVertexPositionsX() = intArrayOf()
        override fun getVertexPositionsY() = intArrayOf()
        override fun getVertexPositionsZ() = intArrayOf()
        override fun getVertexSkins(): IntArray? = null
        override fun getVertexGroups(): Array<IntArray>? = null
        override fun getVertexNormals(): Array<VertexNormal>? = null
        override fun getFaceCount() = colors.size
        override fun getFaceVertexIndices1() = IntArray(colors.size)
        override fun getFaceVertexIndices2() = IntArray(colors.size)
        override fun getFaceVertexIndices3() = IntArray(colors.size)
        override fun getFaceSkins(): IntArray? = null
        override fun getFaceGroups(): Array<IntArray>? = null
        override fun getFaceColors() = colors
        override fun getFaceAlphas() = alphas
        override fun getFacePriorities(): ByteArray? = null
        override fun getFaceTypes(): ByteArray? = null
        override fun getFaceNormals(): Array<FaceNormal?>? = null
        override fun getPriority() = 0.toByte()
        override fun getTextureConfigCount() = 0
        override fun getTextureRenderTypes(): ByteArray? = null
        override fun getFaceTextures() = textures
        override fun getFaceTextureConfigs(): ByteArray? = null
        override fun getTextureTriangleVertexIndices1(): ShortArray? = null
        override fun getTextureTriangleVertexIndices2(): ShortArray? = null
        override fun getTextureTriangleVertexIndices3(): ShortArray? = null
        override fun getFaceTextureUCoordinates(): Array<FloatArray>? = null
        override fun getFaceTextureVCoordinates(): Array<FloatArray>? = null
        override fun computeAnimationTables() = Unit
        override fun computeTextureUVCoordinates() = Unit
        override fun computeNormals() = Unit
    }
}
