package id.minion.domain.model


data class LogRequest(
    val timeStamp: String,
    val deviceId: String,
    val event: String,
    val eventSource: String,
    val success: String,
    val detail: String,
)

data class LockStateUpdate(
    val deviceId: String,
    val state: String
)

data class LockStatusUpdate(
    val deviceId: String,
    val status: String
)

data class OtpVerificationRequest(
    val userId: Int,
    val deviceId: String,
    val otp: String
)
