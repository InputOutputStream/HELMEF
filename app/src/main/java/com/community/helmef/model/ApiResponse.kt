package com.community.helmef.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName


// Nous créons des classes spécifiques pour chaque type de réponse plutôt qu'une classe générique
@Serializable
data class BoutiqueResponse(
    @SerialName("data")
    val boutiques: List<Boutique>,
    val count: Int,
    val status: String = "success"
)

@Serializable
data class ProduitResponse(
    @SerialName("data")
    val produits: List<Produit>,
    val count: Int,
    val status: String = "success"
)
