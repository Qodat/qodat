package stan.qodat

import javafx.application.ConditionalFeature
import javafx.application.Platform

/**
 * Starts the JavaFX toolkit before anything else touches it, so a machine
 * that cannot render (no display, missing GTK / OpenGL) gets an actionable
 * message instead of an ExceptionInInitializerError from a static field.
 */
object GraphicsCheck {

    /** Returns null when JavaFX graphics work, otherwise a message for the user. */
    fun probe(): String? = try {
        // GRAPHICS is only a module check; SCENE3D actually starts the Prism
        // pipeline (as PhongMaterial does). Its answer is irrelevant here:
        // `false` just means software rendering, a failed pipeline throws.
        Platform.isSupported(ConditionalFeature.SCENE3D)
        null
    } catch (e: RuntimeException) {
        failureMessage(e, System.getProperty("os.name").orEmpty())
    } catch (e: LinkageError) {
        failureMessage(e, System.getProperty("os.name").orEmpty())
    }

    fun failureMessage(cause: Throwable, osName: String): String = buildString {
        appendLine("Qodat could not start its graphics (JavaFX).")
        appendLine("Cause: ${rootMessage(cause)}")
        if (osName.startsWith("Linux", ignoreCase = true)) {
            appendLine()
            appendLine("Qodat needs a desktop session with GTK 3 and OpenGL (or Mesa's software renderer).")
            appendLine("On Ubuntu / Mint / Debian:")
            appendLine("  sudo apt install libgtk-3-0 libgl1 libegl1 libgl1-mesa-dri libxxf86vm1 libxtst6")
            appendLine("Run it from a normal desktop session (DISPLAY or WAYLAND_DISPLAY must be set).")
            appendLine("To try the software renderer only: JAVA_TOOL_OPTIONS=-Dprism.order=sw qodat")
        }
    }

    private fun rootMessage(t: Throwable): String {
        var root = t
        while (root.cause != null && root.cause !== root) root = root.cause!!
        return root.message ?: root.javaClass.name
    }
}
