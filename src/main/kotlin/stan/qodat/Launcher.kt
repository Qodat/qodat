package stan.qodat

import stan.qodat.javafx.NativeWindowTheme
import java.awt.GraphicsEnvironment
import java.awt.Toolkit
import javax.swing.JOptionPane
import kotlin.system.exitProcess

object Launcher {
    @JvmStatic
    fun main(args: Array<String>) {
        NativeWindowTheme.applyEarly()
        Toolkit.getDefaultToolkit()
        GraphicsCheck.probe()?.let { message ->
            System.err.println(message)
            showErrorDialog(message)
            exitProcess(1)
        }
        Qodat.main(args)
    }

    /** Best effort: users who start Qodat from a menu never see stderr. */
    private fun showErrorDialog(message: String) {
        if (GraphicsEnvironment.isHeadless()) return
        runCatching {
            JOptionPane.showMessageDialog(null, message, "Qodat", JOptionPane.ERROR_MESSAGE)
        }
    }
}
