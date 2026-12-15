package stan.qodat.cache.impl.displee.types

import com.displee.cache.CacheLibrary
import qodat.cache.definition.ObjectDefinition
import stan.qodat.Properties
import stan.qodat.cache.impl.oldschool.definition.ObjectDefinition as OsrsObjectDefinition
import stan.qodat.cache.impl.oldschool.loader.ObjectLoader

class ObjectManager(
    private val cacheLibrary: CacheLibrary
) {

    val objects = mutableMapOf<Int, OsrsObjectDefinition>()
    @Volatile
    private var loaded = false

    @Synchronized
    fun load() {
        if (loaded) return
        val archive = cacheLibrary.index(2).archive(6) ?: error("Object archive not found")
        val loader = ObjectLoader().also { it.configureForRevision(archive.revision) }
        archive.files.forEach { (fileId, file) ->
            val data = file.data ?: return@forEach
            objects[fileId] = loader.load(fileId, data)
        }
        loaded = true
    }

    fun getObjects(): Array<ObjectDefinition> {
        load()
        // Re-attached on every list load so a rescan's matches are picked up.
        val matchesDir = Properties.osrsCachePath.get().resolve("object_anims").toFile()
        for ((id, definition) in objects) {
            definition.useMatchedAnimations { NpcManager.readAnimationIds(matchesDir.resolve("$id.json")) }
        }
        return objects.values.toTypedArray()
    }

    companion object {
        internal fun mapObject(definition: OsrsObjectDefinition): ObjectDefinition = definition
    }
}
