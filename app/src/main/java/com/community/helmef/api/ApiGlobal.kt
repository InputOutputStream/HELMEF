package com.community.helmef.api
import com.community.helmef.service.ProduitService
import com.community.helmef.service.BoutiqueService
import com.community.helmef.model.Boutique
import com.community.helmef.model.Produit


class ApiGlobal {

    private val boutiqueservice = BoutiqueService()
    private val produitService = ProduitService()

    fun getAllBoutiques(): List<Boutique> = boutiqueservice.getAllBoutique()
    fun getNeccessaryProducts() : List<Produit> = produitService.getAllproduit()
    fun GetMatchBoutique(ProductName : String) : List<Boutique> = boutiqueservice.getMatchBoutique(ProductName, latitude = 3.4999, longitude = 11.53333)

}