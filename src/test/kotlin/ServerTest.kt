package id.minion

import id.minion.plugin.configureKoin
import id.minion.plugin.configureRouting
import id.minion.plugin.configureSecurity
import id.minion.plugin.configureSerialization
import io.ktor.client.request.*
import io.ktor.http.HttpStatusCode
import io.ktor.server.config.MapApplicationConfig
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.testing.*
import org.junit.Test
import kotlin.test.assertEquals

class ServerTest {

    @Test
    fun testRootEndpoint() = testApplication {
        // 1. Force Ktor to ignore application.conf / application.yaml
        environment {
            config = MapApplicationConfig().apply {
                put("jwt.secret", "test-secret-built-for-testing-purposes-only")
                put("jwt.issuer", "id.minion")
                put("jwt.audience", "id.minion-users")
                put("jwt.realm", "id.minion API")
                // configureKoin() loads mqttModule, which resolves MqttConfig from these keys
                // when routes pull MQTT-backed use cases. No broker connection is made here.
                put("mqtt.brokerUrl", "tcp://localhost:1883")
                put("mqtt.clientId", "test-client")
                put("mqtt.username", "test")
                put("mqtt.password", "test")
            }
        }

        // 2. Load ONLY your routing setup
        application {
            configureKoin()          // Initializes DI so your injects don't crash
            configureSerialization() // Keeps content negotiation happy
            configureSecurity()
            configureRouting()
        }

        // 3. Verify server root returns 200
        val response = client.get("/")
        assertEquals(HttpStatusCode.OK, response.status)
    }

    @Test
    fun testAbsoluteBaseline() = testApplication {
        environment {
            config = MapApplicationConfig()
        }

        routing {
            get("/health-check") {
                call.respondText("Bypassed Config!")
            }
        }

        val response = client.get("/health-check")
        assertEquals(HttpStatusCode.OK, response.status)
    }
}
