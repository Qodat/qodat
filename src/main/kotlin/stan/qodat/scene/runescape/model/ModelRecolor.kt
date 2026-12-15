package stan.qodat.scene.runescape.model

/**
 * Applies an entity's find/replace pairs to face colours or face textures the way the client
 * does: each pair rewrites every matching face in order, so pairs chain (`24→61, 61→99` turns
 * a 24 face into 99).
 */
object ModelRecolor {

    /**
     * Returns [source] with the pairs applied. Returns [source] itself when there is nothing to
     * apply, otherwise a copy; [source] is never modified (model definitions are shared).
     */
    fun apply(source: ShortArray, find: ShortArray?, replace: ShortArray?): ShortArray {
        if (find == null || replace == null) return source
        val pairs = minOf(find.size, replace.size)
        if (pairs == 0) return source
        val out = source.copyOf()
        for (i in 0 until pairs) {
            val from = find[i]
            val to = replace[i]
            for (face in out.indices) {
                if (out[face] == from) out[face] = to
            }
        }
        return out
    }
}
