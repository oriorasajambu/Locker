package id.minion.data.datasource

import id.minion.data.mapper.toUser
import id.minion.data.table.UserTable
import id.minion.domain.model.User
import id.minion.domain.model.UserRole
import id.minion.utils.PageRequest
import id.minion.utils.PagedResponse
import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import java.time.LocalDateTime
import java.time.ZoneOffset

/**
 * Data source for interacting with User data in the database.
 *
 * This class provides suspend functions to perform CRUD operations
 * on the User entity using Exposed SQL.
 */
class UserDataSource {
    /**
     * Retrieves all users from the database, ordered by ID.
     *
     * @return A list of all [User] objects.
     */
    suspend fun findAll(id: Int): List<User> = newSuspendedTransaction(Dispatchers.IO) {
        UserTable.selectAll()
            .where { UserTable.referredById eq id }
            .orderBy(UserTable.id)
            .map { it.toUser() }
    }

    /**
     * Retrieves a paginated list of users.
     *
     * Users are ordered by creation date in descending order.
     *
     * @param pageRequest Contains pagination details (limit, offset, page).
     * @return A [PagedResponse] containing the list of users and pagination metadata.
     */
    suspend fun findAll(id: Int, pageRequest: PageRequest): PagedResponse<User> =
        newSuspendedTransaction(Dispatchers.IO) {
            val total = UserTable.selectAll().where { UserTable.referredById eq id }.count()
            val data = UserTable.selectAll()
                .where { UserTable.referredById eq id }
                .orderBy(UserTable.createdAt, SortOrder.DESC)
                .limit(pageRequest.limit)
                .offset(pageRequest.offset)
                .map { it.toUser() }
            PagedResponse(data, pageRequest.page, pageRequest.limit, total)
        }

    /**
     * Finds a user by their unique ID.
     *
     * @param id The ID of the user to find.
     * @return The [User] object if found, or null otherwise.
     */
    suspend fun findById(id: Int): User? = newSuspendedTransaction(Dispatchers.IO) {
        UserTable.selectAll()
            .where { UserTable.id eq id }
            .singleOrNull()
            ?.toUser()
    }

    /**
     * Finds a user by their email address.
     *
     * @param email The email address of the user to find.
     * @return The [User] object if found, or null otherwise.
     */
    suspend fun findByEmail(email: String): User? = newSuspendedTransaction(Dispatchers.IO) {
        UserTable.selectAll()
            .where { UserTable.email eq email }
            .singleOrNull()
            ?.toUser()
    }

    /**
     * Creates a new user in the database.
     *
     * @param user The [User] object to be created.
     * @return The newly created [User] object, including the generated ID and creation timestamp.
     */
    suspend fun create(user: User): User = newSuspendedTransaction(Dispatchers.IO) {
        val userId = UserTable.selectAll()
            .where { (UserTable.referralCode eq user.referralCode) and (UserTable.role eq UserRole.ADMIN) }
            .singleOrNull()
            ?.toUser()

        val insertedId = UserTable.insert {
            it[name] = user.name
            it[email] = user.email
            it[passwordHash] = user.passwordHash
            it[referralCode] = if (userId == null) user.referralCode else null
            it[referredById] = userId?.id
            it[role] = if (userId == null) UserRole.ADMIN else user.role
            it[isActive] = true
            it[createdAt] = LocalDateTime.now(ZoneOffset.UTC)
        }[UserTable.id]

        UserTable.selectAll().where { UserTable.id eq insertedId }.single().toUser()
    }

    /**
     * Updates a child user's details, scoped to the requesting parent.
     *
     * The update only applies when [childId] belongs to a user whose `referredById`
     * matches [parentId], ensuring an admin can only modify their own children.
     * Name, email, and password hash are updated; role is intentionally left untouched.
     *
     * @param childId The ID of the child user to update.
     * @param parentId The ID of the requesting parent (admin).
     * @param user The [User] object containing the updated data.
     * @return The updated [User] object, or null if no matching child was found.
     */
    suspend fun update(childId: Int, parentId: Int, user: User): User? = newSuspendedTransaction(Dispatchers.IO) {
        val updated = UserTable.update({ (UserTable.id eq childId) and (UserTable.referredById eq parentId) }) {
            it[name] = user.name
            it[email] = user.email
            it[passwordHash] = user.passwordHash
        }
        if (updated == 0) return@newSuspendedTransaction null
        UserTable.selectAll().where { UserTable.id eq childId }.single().toUser()
    }

    /**
     * Deletes a child user, scoped to the requesting parent.
     *
     * Only removes [childId] when it belongs to a user whose `referredById` matches
     * [parentId], so an admin can only delete their own children.
     *
     * @param childId The ID of the child user to delete.
     * @param parentId The ID of the requesting parent (admin).
     * @return True if a matching child was deleted, false otherwise.
     */
    suspend fun delete(childId: Int, parentId: Int): Boolean = newSuspendedTransaction(Dispatchers.IO) {
        UserTable.deleteWhere { (UserTable.id eq childId) and (UserTable.referredById eq parentId) } > 0
    }
}