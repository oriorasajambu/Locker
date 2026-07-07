package id.minion.data.table

object UserColumn {
    const val USERS = "users"
    const val ID = "id"
    const val NAME = "name"
    const val EMAIL = "email"
    const val PASSWORD = "password"
    const val PASSWORD_HASH = "password_hash"
    const val REFERRAL_CODE = "referral_code"
    const val REFERRAL_CODE_LENGTH = 50
    const val REFERRED_BY_ID = "referred_by_id"
    const val MAX_PASSWORD_HASH_LENGTH  = 255
    const val ROLE = "role"
    const val IS_ACTIVE = "is_active"
    const val CREATED_AT = "created_at"
    const val UPDATED_AT = "updated_at"

    const val MAX_NAME_LENGTH = 50
    const val MAX_EMAIL_LENGTH = 255
    const val MAX_ROLE_LENGTH = 20
}