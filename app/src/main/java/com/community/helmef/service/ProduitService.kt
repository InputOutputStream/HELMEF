package com.community.helmef.service

import com.community.helmef.model.Produit
import postgres.db.postgres.Main
import java.sql.DriverManager

class ProduitService {
    val Connection  = Main.getConnection()

    public  fun getAllproduit() : List<Produit>{
        val produits = mutableListOf<Produit>()
        Connection.createStatement().use{ stmt ->
            val query = "Select * from produit"
            stmt.executeQuery(query).use{ rt ->
                while(rt.next()){
                    val ob = Produit(
                        id = rt.getInt("id"),
                        nom = rt.getString("nom"),
                        description = "", //rt.getString("description"),
                        id_categporie = rt.getInt("id_categorie")
                    )
                    produits.add(ob)
                }

            }
        }
        return produits
    }


    public  fun getAllproduit2() : MutableMap<Int, String> {
        val produits = mutableMapOf<Int, String>()
        Connection.createStatement().use{ stmt ->
            val query = "Select * from produit"
            stmt.executeQuery(query).use{ rt ->
                while(rt.next()){

                       val id = rt.getInt("id")
                       val nom = rt.getString("nom")
                        //description = "", //rt.getString("description"),
                        //id_categporie = rt.getInt("id_categorie")

                    produits[id] = nom
                }

            }
        }
        return produits
    }
}