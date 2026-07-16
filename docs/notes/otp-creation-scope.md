# Note: OTP creation is not scoped to the requesting user

Status: **Fixed 2026-07-16** · Created: 2026-07-16

## Context

`POST /api/v1/users/otp` lets an admin mint a one-time unlock code for a device. The use case
only checks that the device is paired to **someone**, not that it is paired to the requesting
user. The `userId` argument is passed through but never used for an ownership check, so an admin
can generate a working unlock OTP for a device that belongs to a different user.

## Where

`src/main/kotlin/domain/usecase/CreateOtpUseCase.kt`:

```kotlin
suspend operator fun invoke(userId: Int, deviceId: String): OtpResponse {
    val devices = devicePairRepository.findAllByDeviceId(deviceId)   // any pairing, any owner
    if (devices.isEmpty()) throw AppException.NotFound("device not found")
    return repository.createOtp(userId, deviceId)
}
```

`DevicePairingRepository.findByUserAndDevice(userId, deviceId)` already exists and returns the
pairing only when it belongs to that user.

## Fix applied

`CreateOtpUseCase` now scopes the device check to the requesting user:

```kotlin
devicePairRepository.findByUserAndDevice(userId, deviceId)
    ?: throw AppException.NotFound("device not found")
return repository.createOtp(userId, deviceId)
```

Authorization model: OTP creation is **ADMIN-only** (enforced at the route via `call.role`), and
an admin can only issue OTPs for devices paired to **themselves**. Since only admins can pair
devices (`POST /devices/pair/initiate` is ADMIN-only), every device is owned by an admin, so this
fully closes the cross-user hole — an admin can no longer mint an OTP for another admin's device.

Note: children (USER role) do not own device pairings, so no "children's devices" case applies.
