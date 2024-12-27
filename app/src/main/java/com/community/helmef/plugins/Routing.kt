package com.community.helmef.plugins

import io.ktor.server.application.*
import io.ktor.server.routing.*
import com.community.helmef.myroutes.BoutiqueRoutes

fun Application.configureRouting() {
    routing {
            BoutiqueRoutes()//produitRoutes()
    }
}