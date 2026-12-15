package stan.qodat

import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertFalse

class GraphicsCheckTest {

    private val failure = RuntimeException(
        "No toolkit found",
        RuntimeException("Error initializing QuantumRenderer: no suitable pipeline found"),
    )

    @Test
    fun linuxMessageNamesRootCauseAndPackages() {
        val message = GraphicsCheck.failureMessage(failure, "Linux")
        assertContains(message, "no suitable pipeline found")
        assertContains(message, "libgtk-3-0")
        assertContains(message, "prism.order=sw")
    }

    @Test
    fun otherSystemsGetNoAptAdvice() {
        val message = GraphicsCheck.failureMessage(failure, "Mac OS X")
        assertContains(message, "no suitable pipeline found")
        assertFalse("apt" in message)
    }
}
