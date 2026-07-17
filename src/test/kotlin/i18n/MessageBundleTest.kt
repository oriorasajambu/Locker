package id.minion.i18n

import java.util.Properties
import kotlin.reflect.full.primaryConstructor
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Bundle-completeness safety net (the analog of the compiler catching a missing string resource):
 *
 * - **Parity:** the `en` and `id` bundles define exactly the same keys (no missing/extra translation).
 * - **Coverage:** every [Msg] in the catalog points at a key that actually exists in the bundle.
 */
class MessageBundleTest {

    private fun loadKeys(lang: String): Set<String> {
        val props = Properties()
        MessageBundleTest::class.java.classLoader
            .getResourceAsStream("i18n/messages_$lang.properties")!!
            .reader(Charsets.UTF_8).use(props::load)
        return props.stringPropertyNames()
    }

    private val enKeys = loadKeys("en")
    private val idKeys = loadKeys("id")

    @Test
    fun `en and id bundles define the same keys`() {
        assertEquals(
            enKeys.sorted(), idKeys.sorted(),
            "en/id key sets differ — missing in id: ${enKeys - idKeys}; extra in id: ${idKeys - enKeys}"
        )
    }

    @Test
    fun `every Msg maps to a key present in the bundle`() {
        val missing = allMsgInstances()
            .map { it.key }
            .filter { it !in enKeys }
        assertTrue(missing.isEmpty(), "Msg entries reference keys absent from the bundle: $missing")
    }

    /** Instantiates every [Msg] subclass (objects directly; parameterized via placeholder args). */
    private fun allMsgInstances(): List<Msg> = Msg::class.sealedSubclasses.map { sub ->
        sub.objectInstance ?: run {
            val ctor = sub.primaryConstructor!!
            val args: List<Any> = ctor.parameters.map { p ->
                when (p.type.classifier) {
                    Int::class -> 1
                    Long::class -> 1L
                    else -> "x"
                }
            }
            ctor.call(*args.toTypedArray())
        }
    }
}
