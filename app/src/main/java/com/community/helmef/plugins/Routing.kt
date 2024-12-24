package com.community.helmef.plugins

import io.ktor.server.application.*
import io.ktor.server.routing.*
import com.community.helmef.myroutes.*

fun Application.configureRouting() {
    routing {
        with(this){
            boutiqueRoutes()
        }
        //produitRoutes()

    }
}