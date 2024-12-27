package com.community.helmef.service

import com.community.helmef.model.Boutique
import postgres.db.postgres.Main
import java.sql.DriverManager

class BoutiqueService {
    val Connection  = Main.getConnection()

    public  fun getAllBoutique() : List<Boutique>{
        val boutiques = mutableListOf<Boutique>()
        Connection.createStatement().use{ stmt ->
            val query = "Select * from boutique"
            stmt.executeQuery(query).use{ rt ->
                while(rt.next()){
                    val ob = Boutique(
                        id = rt.getInt("id"),
                        nom = rt.getString("nom"),
                        latitude = rt.getDouble("latitude"),
                        longitude = rt.getDouble("longitude")
                    )
                    boutiques.add(ob)
                }

            }
        }
        return boutiques
    }

    public fun getMatchBoutique(Produit : String, latitude : Double, longitude : Double) : List<Boutique>
    {
        val boutiques = mutableListOf<Boutique>()
        Connection.createStatement().use { stmt->
            val query = "SELECT boutique.* " +
                    "FROM boutique, categorie, produit, commerce" +
                    "where produit.nom =  $Produit " +
                    "and categorie.id = produit.id_categorie " +
                    "and commerce.id_categorie = categorie.id " +
                    "and commerce.id_boutique = boutique.id"

            stmt.executeQuery(query).use { rt ->
                while(rt.next()){
                    val distance = Main.haversine(latitude, longitude , rt.getDouble("latitude"), rt.getDouble("longitude"))
                    if(distance <= 4){ //4km est la distance Maximale
                        val ob = Boutique(
                            id = rt.getInt("id"),
                            nom = rt.getString("nom"),
                            latitude = rt.getDouble("latitude"),
                            longitude = rt.getDouble("longitude")
                        )
                        boutiques.add(ob)
                    }

                }
            }
        }

        return boutiques
    }
}