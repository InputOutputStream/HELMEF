import io.ktor.server.routing.*
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.request.*
import io.ktor.http.*
import com.community.helmef.api.ApiGlobal

fun Route.boutiqueRoutes() {
    val apiGlobal = ApiGlobal()

    route("/boutiques") {
        get {
            val boutiques = apiGlobal.getAllBoutiques()
            call.respond(boutiques)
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
    }

    route("/produits") {
        get{
            val produits = apiGlobal.getNeccessaryProducts()
            call.respond(produits)
        }
    }
}