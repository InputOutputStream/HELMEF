package com.community.helmef.service
 import com.community.helmef.ui.home.Boutiques
import com.community.helmef.model.Boutique
 import com.community.helmef.service.ProduitService
import postgres.db.postgres.Main
import java.sql.DriverManager

import kotlin.random.Random

class BoutiqueService {



    public  fun getAllBoutique() : List<Boutique>{
        val Connection  = Main.getConnection()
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
        val Connection  = Main.getConnection()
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

    public fun chargeBdBoutique() : List<Boutiques>{
        val Connection  = Main.getConnection()
        val produits = ProduitService().getAllproduit2()
        val taille = produits.size
        val boutiques = mutableListOf<Boutiques>()
        Connection.createStatement().use { stmt ->
            val query ="SELECT b.nom AS boutique, c.nom AS categorie " +
                    " FROM commerce AS co " +
                    " JOIN boutique AS b ON co.id_boutique = b.id " +
                    " JOIN categorie AS c ON co.id_categorie = c.id " +
                    " WHERE co.id_boutique IN ( " +
                    "    SELECT id_boutique " +
                    "    FROM commerce " +
                    "    GROUP BY id_boutique " +
                    "    HAVING COUNT(DISTINCT id_categorie) = 1 " +
                    " ); "


            stmt.executeQuery(query).use{ rt->
                while(rt.next()){
                    var st = ""
                    for(i in 0..3){
                        val rdn = Random.nextInt(0, taille)
                        st += "," + produits[rdn]

                    }
                    val ob = Boutiques(
                        rt.getString("boutique"),
                        rt.getString("categorie"),
                        st
                    )
                    boutiques.add(ob)
                }
            }
        }
        return boutiques
    }
}