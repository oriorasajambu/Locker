package id.minion.data.table

import id.minion.data.table.UserLogColumn
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime

/**
 * Exposed SQL table definition for the 'user_logs' table.
 *
 * This table stores logs of user actions.
 *
 * @property id The unique identifier of the log entry (Primary Key).
 * @property userId The ID of the user who performed the action.
 * @property action A description of the action performed.
 * @property timestamp The time when the action occurred.
 */
object UserLogTable : Table(UserLogColumn.USER_LOGS) {
    val id = integer(UserLogColumn.ID).autoIncrement()
    val userId = integer(UserLogColumn.USER_ID).references(UserTable.id)
    val action = varchar(UserLogColumn.ACTION, UserLogColumn.MAX_ACTION_LENGTH)
    val timestamp = datetime(UserLogColumn.TIMESTAMP)

    override val primaryKey = PrimaryKey(id)
}