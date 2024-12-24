package com.community.helmef.plugins

import java.sql.Connection
import java.sql.DriverManager

object DatabaseConnection {
    private const val URL = "jdbc:postgresql://localhost:5432/helpmef"
    private const val USER = "helpmef"
    private const val PASSWORD = "helpmefmdp"

    fun getConnection(): Connection {
        return DriverManager.getConnection(URL, USER, PASSWORD)
    }
}
