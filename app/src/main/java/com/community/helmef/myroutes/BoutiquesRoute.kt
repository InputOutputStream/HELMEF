package com.community.helmef.myroutes

import io.ktor.server.routing.*
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.request.*
import io.ktor.http.*
import com.community.helmef.api.ApiGlobal
import com.community.helmef.model.BoutiqueResponse
import com.community.helmef.model.Boutique

fun Route.BoutiqueRoutes() {
    val apiGlobal = ApiGlobal()


    get ("/boutiques"){
        try {
            val boutiques = apiGlobal.getAllBoutiques()
            call.respond(
                BoutiqueResponse(
                    boutiques = boutiques,
                    count = boutiques.size
                )
            )
        }catch (e: Exception) {
            call.respond(
                HttpStatusCode.InternalServerError,
                BoutiqueResponse(
                    boutiques = emptyList(),
                    count = 0,
                    status = "error"
                )
            )
        }
    }

    get("/val-product/{productSelected}") {
        val productName = call.parameters["productSelected"]

        // Validation du paramètre
        if (productName.isNullOrBlank()) {
            call.respond(
                HttpStatusCode.BadRequest,
                "Le nom du produit ne peut pas être vide"
            )
            return@get
        }
        //val listeBoutique = ApiGlobal.GetMatchBoutique(productName)
            try {
                val boutiques = apiGlobal.GetMatchBoutique(productName)
                if (boutiques.isEmpty()) {
                    call.respond(
                        HttpStatusCode.NotFound,
                        "Aucune boutique trouvée pour le produit '$productName'"
                    )
                } else {
                    call.respond(boutiques)
                }
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.InternalServerError,
                    "Une erreur est survenue lors de la recherche des boutiques"
                )
            }
    }

    get("/produits"){
        val produits = apiGlobal.getNeccessaryProducts()
        call.respond(produits)
    }
}
