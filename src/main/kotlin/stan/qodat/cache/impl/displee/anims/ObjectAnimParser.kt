package stan.qodat.cache.impl.displee.anims

import com.displee.cache.CacheLibrary
import stan.qodat.Properties
import stan.qodat.cache.AnimationSkeletonIndex
import stan.qodat.cache.impl.displee.types.ObjectManager
import java.nio.file.Files
import java.nio.file.Path

class ObjectAnimParser(
    cacheLibrary: CacheLibrary,
    private val objectManager: ObjectManager
) : AnimParser(cacheLibrary) {

    override fun matchAnimationsToSkeletons(animationMap: AnimationSkeletonIndex.AnimationMap) {
        objectManager.load()
        val entities = objectManager.objects.mapNotNull { (id, definition) ->
            val configAnimation = definition.animationId.takeIf { it > 0 }
            val references = referenceAnimations(id, configAnimation)
            if (references.isEmpty()) null else id to references
        }
        val outputDir = Properties.osrsCachePath.get().resolve("object_anims")
        AnimationSkeletonIndex.writeMatchesForEntities(
            outputDir = outputDir,
            entities = entities,
            skeletonIdsByAnimationId = animationMap.skeletonIdsByAnimationId,
            animationMap = animationMap,
        ) { done, total ->
            report("Matched object ($done / $total)", done.toDouble(), total.toDouble())
        }
        Files.writeString(outputDir.resolve(VERSION_FILE), MATCHES_VERSION.toString())
    }

    companion object {

        /** Bump when [SERVER_LOC_ANIMATIONS] changes so existing caches rescan. */
        const val MATCHES_VERSION = 1
        const val VERSION_FILE = ".version"

        fun isUpToDate(objectAnimsDir: Path): Boolean = try {
            Files.readString(objectAnimsDir.resolve(VERSION_FILE)).trim() == MATCHES_VERSION.toString()
        } catch (_: Exception) {
            false
        }

        /**
         * Animations the server plays on a loc (via a loc-anim packet) that its
         * config does not name, so they cannot be found from the cache alone.
         * Ids and names are Jagex's, as published in RuneLite's gameval
         * `AnimationID` / `ObjectID`. Extend as more are identified.
         */
        val SERVER_LOC_ANIMATIONS: Map<Int, IntArray> = buildMap {
            // BARBASSAULT_LOC_VENDING_ARM_PULL
            val vendingArmPull = intArrayOf(5420)
            put(20241, vendingArmPull) // BARASSAULT_VENDING_MACHINE_ATTACKER
            put(20242, vendingArmPull) // BARASSAULT_VENDING_MACHINE_DEFENDER
            put(20243, vendingArmPull) // BARASSAULT_VENDING_MACHINE_HEALER
            put(21250, vendingArmPull) // BARASSAULT_VENDING_MACHINE_COLLECTOR
            // BARBASSAULT_TRAP_ATTACK
            val trapAttack = intArrayOf(5076)
            put(20135, trapAttack) // BARBASSAULT_TRAP
            put(20230, trapAttack) // BARBASSAULT_TRAP_1USE
        }

        fun referenceAnimations(objectId: Int, configAnimation: Int?): IntArray {
            val known = SERVER_LOC_ANIMATIONS[objectId] ?: IntArray(0)
            return if (configAnimation == null) known
            else (intArrayOf(configAnimation) + known).distinct().toIntArray()
        }
    }
}
