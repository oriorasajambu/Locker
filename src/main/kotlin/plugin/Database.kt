package id.minion.plugin

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import id.minion.data.table.UserTable
import io.ktor.server.application.Application
import io.ktor.server.application.log
import io.ktor.server.config.tryGetString
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.transaction

fun Application.configureDatabase() {
    val driver = environment.config.tryGetString("database.driver") ?: "sqlite"
    val database = when (driver.lowercase()) {
        "mysql"  -> connectMySQL()
        "sqlite" -> connectSQLite()
        else     -> error("Unknown DB driver: $driver. Use 'mysql' or 'sqlite'.")
    }

    // Create tables on startup (safe — Exposed skips existing tables)
    transaction(database) {
        SchemaUtils.create(
            UserTable,
            // Add other tables here
        )
    }

    log.info("Database connected [$driver] and schema ensured.")
}

private fun Application.connectMySQL(): Database {
    val config = HikariConfig().apply {
        jdbcUrl         = "jdbc:mysql://${config("database.host")}:${config("database.port")}/${config("database.name")}?useSSL=false&serverTimezone=UTC&characterEncoding=utf8"
        driverClassName = "com.mysql.cj.jdbc.Driver"
        username        = config("database.user")
        password        = config("database.password")
        maximumPoolSize = environment.config.tryGetString("database.pool_size")?.toInt() ?: 10
        isAutoCommit    = false
        transactionIsolation = "TRANSACTION_REPEATABLE_READ"
        validate()
    }
    return Database.connect(HikariDataSource(config))
}

private fun Application.connectSQLite(): Database {
    val path = environment.config.tryGetString("database.sqlite_path") ?: "./data/app.db"
    java.io.File(path).parentFile?.mkdirs()  // Create parent dirs if needed
    return Database.connect(
        url    = "jdbc:sqlite:$path",
        driver = "org.sqlite.JDBC"
    )
}

private fun Application.config(key: String): String =
    environment.config.property(key).getString()