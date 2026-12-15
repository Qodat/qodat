package stan.qodat.scene.control.export.wavefront

import qodat.cache.definition.ModelDefinition
import stan.qodat.cache.impl.displee.DispleeCache
import stan.qodat.util.HslPalette

/**
 * [faceColors] and [faceTextures] default to the raw model; pass a model's render arrays
 * (`Model.renderFaceColors` / `renderFaceTextures`) to export the entity's recolours and retextures.
 */
fun ModelDefinition.getFaceMaterial(
    face: Int,
    faceColors: ShortArray = getFaceColors(),
    faceTextures: ShortArray? = getFaceTextures(),
): WaveFrontMaterial {
    val a = getFaceAlphas()?.get(face)?.let { it.toInt() and 0xFF }?.div(255.0) ?: 0.0
    val textureId = faceTextures?.getOrNull(face)?.toInt() ?: -1
    return if (textureId == -1) {
        val rgb = HslPalette.rgb(faceColors[face].toInt() and 0xFFFF)
        val r = (rgb shr 16 and 0xFF) / 255.0
        val g = (rgb shr 8 and 0xFF) / 255.0
        val b = (rgb and 0xFF) / 255.0
        WaveFrontMaterial.Color(r, g, b, a)
    } else {
        val texture = DispleeCache.getTexture(textureId)
        val spriteFileId = texture.fileIds[0]
        WaveFrontMaterial.Texture(spriteFileId, a)
    }
}

fun ModelDefinition.getFaceMaterials(
    faceColors: ShortArray = getFaceColors(),
    faceTextures: ShortArray? = getFaceTextures(),
) = Array(getFaceCount()) { face ->
    getFaceMaterial(face, faceColors, faceTextures)
}
