package com.community.helmef
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.application.*
import com.community.helmef.plugins.configureRouting
import com.community.helmef.plugins.configureSerialization

fun main() {
    embeddedServer(Netty, port = 8080) {
        configureSerialization()
        //configureDatabase()
        configureRouting()
    }.start(wait = true)
}