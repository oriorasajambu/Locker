package id.minion.security

import com.github.benmanes.caffeine.cache.Caffeine
import id.minion.constant.AppConstants
import id.minion.data.datasource.RawMqttMessage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filter
import org.slf4j.LoggerFactory
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

object MqttTrafficController {
    private val logger = LoggerFactory.getLogger(javaClass)

    // Tracks clientId -> message count over a rolling 10-second window
    private val trafficCache = Caffeine.newBuilder()
        .expireAfterWrite(10, TimeUnit.SECONDS)
        .build<String, AtomicInteger>()

    private const val MAX_MESSAGES_PER_WINDOW = 50

    /**
     * Extracts the specific client identifier from your topic structure.
     * Adjust this based on your design (e.g., "devices/{clientId}/telemetry")
     */
    private fun extractClientId(topic: String): String {
        val segments = topic.split("/")
        return segments.getOrNull(AppConstants.Topic.TOPIC_INDEX) ?: "unknown_sender"
    }

    /**
     * Custom Flow operator to drop messages from abusive publishers
     */
    fun Flow<RawMqttMessage>.filterPublishAbuse(): Flow<RawMqttMessage> = this.filter { message ->
        val clientId = extractClientId(message.topic)
        val counter = trafficCache.get(clientId) { AtomicInteger(0) }
        val currentCount = counter.incrementAndGet()

        if (currentCount > MAX_MESSAGES_PER_WINDOW) {
            logger.warn("Dropping spam packet from Client ID [$clientId] on topic [${message.topic}]")
            false // Filter out and discard the packet
        } else {
            true // Safe to propagate downstream
        }
    }
}