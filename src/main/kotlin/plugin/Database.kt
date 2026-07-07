package id.minion.plugin

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import id.minion.data.table.DevicePairingRequestTable
import id.minion.data.table.DevicePairingTable
import id.minion.data.table.LockEventLogTable
import id.minion.data.table.RevokedTokenTable
import id.minion.data.table.UserTable
import io.ktor.server.application.Application
import io.ktor.server.application.log
import io.ktor.server.config.tryGetString
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction
import java.io.File

/**
 * Extension function on Ktor's Application to configure the database connection.
 *
 * This function initializes the database connection based on configuration
 * (MySQL or SQLite) and ensures that the necessary tables (like {@link UserTable})
 * are created on startup.
 */
fun Application.configureDatabase() {
    val driver = environment.config.tryGetString("database.driver") ?: "sqlite"
    val database = when (driver.lowercase()) {
        "mysql" -> connectMySQL()
        "sqlite" -> connectSQLite()
        else -> error("Unknown DB driver: $driver. Use 'mysql' or 'sqlite'.")
    }

    // Create tables on startup (safe — Exposed skips existing tables)
    transaction(database) {
        SchemaUtils.createMissingTablesAndColumns(
            RevokedTokenTable,
            UserTable,
            LockEventLogTable,
            DevicePairingTable,
            DevicePairingRequestTable,
            // Add other tables here
        )
    }

    log.info("Database connected [$driver] and schema ensured.")
}

private const val JDBC_URL = "jdbc:mysql://%s:%s/%s?useSSL=false&serverTimezone=UTC&characterEncoding=utf8"
private const val DEFAULT_POOL_SIZE = 10

/**
 * Configures and returns a {@link Database} connection using HikariCP for MySQL.
 *
 * @return The configured Exposed {@link Database} instance.
 */
private fun Application.connectMySQL(): Database {
    val config = HikariConfig().apply {
        jdbcUrl = JDBC_URL.format(config("database.host"), config("database.port"), config("database.name"))
        driverClassName = "com.mysql.cj.jdbc.Driver"
        username = config("database.user")
        password = config("database.password")
        maximumPoolSize = environment.config.tryGetString("database.pool_size")?.toIntOrNull() ?: DEFAULT_POOL_SIZE
        isAutoCommit = false
        transactionIsolation = "TRANSACTION_REPEATABLE_READ"
        validate()
    }
    return Database.connect(HikariDataSource(config))
}

private const val DEFAULT_PATH = "./data/app.db"

/**
 * Configures and returns a {@link Database} connection using SQLite.
 *
 * It ensures the parent directory for the SQLite database file exists.
 *
 * @return The configured Exposed {@link Database} instance.
 */
private fun Application.connectSQLite(): Database {
    val path = environment.config.tryGetString("database.sqlite_path") ?: DEFAULT_PATH
    File(path).parentFile?.mkdirs()  // Create parent dirs if needed
    return Database.connect(
        url = "jdbc:sqlite:$path",
        driver = "org.sqlite.JDBC"
    )
}

/**
 * Helper function to retrieve a configuration property value.
 *
 * @param key The configuration key.
 * @return The string value of the configuration property.
 */
private fun Application.config(key: String): String =
    environment.config.property(key).getString()