package qodat.cache.definition

import java.util.*

/**
 * TODO: add documentation
 *
 * @author  Stan van der Bend (https://www.rune-server.ee/members/StanDev/)
 * @since   29/01/2021
 */
interface EntityDefinition {

    fun getOptionalId(): OptionalInt = OptionalInt.empty()

    val name: String
    val modelIds: Array<String>

    /**
     * Colour pairs the client applies to the model, in order: each find/replace pair
     * rewrites every matching face, so a later pair can recolour an earlier result.
     */
    val findColor: ShortArray?
    val replaceColor: ShortArray?

    /** Texture pairs, applied to face textures the same way as [findColor]. */
    val findTexture: ShortArray? get() = null
    val replaceTexture: ShortArray? get() = null
}