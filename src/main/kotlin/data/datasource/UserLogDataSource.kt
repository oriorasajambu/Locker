package id.minion.data.datasource

import id.minion.data.mapper.toUserLog
import id.minion.data.table.UserLogTable
import id.minion.data.table.UserTable
import id.minion.domain.model.UserLog
import id.minion.utils.PageRequest
import id.minion.utils.PagedResponse
import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import java.time.LocalDateTime
import java.time.ZoneOffset

/**
 * Data source for interacting with UserLog data in the database.
 *
 * This class provides suspend functions to perform CRUD operations
 * on the UserLog entity using Exposed SQL.
 */
class UserLogDataSource {
    /**
     * Retrieves all user logs from the database, ordered by timestamp.
     *
     * @return A list of all [UserLog] objects.
     */
    suspend fun findAll(id: Int): List<UserLog> = newSuspendedTransaction(Dispatchers.IO) {
        (UserTable innerJoin UserLogTable).selectAll()
            .where { (UserTable.id eq id) or (UserTable.referredById eq id) }
            .orderBy(UserLogTable.timestamp)
            .map { it.toUserLog() }
    }

    /**
     * Retrieves a paginated list of user logs.
     *
     * Logs are ordered by creation timestamp in descending order.
     *
     * @param pageRequest Contains pagination details (limit, offset, page).
     * @return A [PagedResponse] containing the list of user logs and pagination metadata.
     */
    suspend fun findAll(id: Int, pageRequest: PageRequest): PagedResponse<UserLog> =
        newSuspendedTransaction(Dispatchers.IO) {
            val total = (UserTable innerJoin UserLogTable).selectAll().count()
            val data = (UserTable innerJoin UserLogTable).selectAll()
                .where { (UserTable.id eq id) or (UserTable.referredById eq id) }
                .orderBy(UserLogTable.timestamp, SortOrder.DESC)
                .limit(pageRequest.limit)
                .offset(pageRequest.offset)
                .map { it.toUserLog() }
            PagedResponse(data, pageRequest.page, pageRequest.limit, total)
        }

    /**
     * Finds a user log by its unique ID.
     *
     * @param id The ID of the log to find.
     * @return The [UserLog] object if found, or null otherwise.
     */
    suspend fun findById(id: Int): UserLog? = newSuspendedTransaction(Dispatchers.IO) {
        UserLogTable.selectAll()
            .where { UserLogTable.id eq id }
            .singleOrNull()
            ?.toUserLog()
    }

    /**
     * Finds all user logs associated with a specific user ID.
     *
     * @param userId The ID of the user whose logs to find.
     * @return A list of [UserLog] objects.
     */
    suspend fun findByUserId(userId: Int): List<UserLog> = newSuspendedTransaction(Dispatchers.IO) {
        UserLogTable.selectAll()
            .where { UserLogTable.userId eq userId }
            .map { it.toUserLog() }
    }

    /**
     * Creates a new user log entry in the database.
     *
     * @param log The [UserLog] object to be created.
     * @return The newly created [UserLog] object, including the generated ID.
     */
    suspend fun create(log: UserLog): UserLog = newSuspendedTransaction(Dispatchers.IO) {
        val insertedId = UserLogTable.insert {
            it[userId] = log.userId
            it[action] = log.action
            it[timestamp] = LocalDateTime.now(ZoneOffset.UTC)
        }[UserLogTable.id]

        UserLogTable.selectAll()
            .where { UserLogTable.id eq insertedId }
            .single()
            .toUserLog()
    }

    /**
     * Deletes a user log entry by its ID.
     *
     * @param id The ID of the log to delete.
     * @return True if the log was successfully deleted, false otherwise.
     */
    suspend fun delete(id: Int): Boolean = newSuspendedTransaction(Dispatchers.IO) {
        UserLogTable.deleteWhere { UserLogTable.id eq id } > 0
    }
}