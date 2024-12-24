package postgres.db.postgres
import java.sql.Connection // Pour la connexion à la base de données
import kotlin.math.*
import java.sql.DriverManager
import com.community.helmef.model.Boutique




class Maindb {

    private val Connexion  = DriverManager.getConnection("jdbc:postgresql://localhost:5432/helpmef", "helpmef", "helpmefmdp")


    /*fun main(args: Array<String>) {
        val Connection  = DriverManager.getConnection("jdbc:postgresql://localhost:5432/helpmef", "helpmef", "helpmefmdp")
        Connection.createStatement().use{ stmt ->
            val query  = "SELECT * FROM categorie"
            stmt.executeQuery(query).use{ rs ->
                while(rs.next()) {
                    val nom = rs.getString("nom")
                    //val longitude = rs.getString("longitude")
                    //val latitude = rs.getString("latitude")

                    println("Catégorie *$nom **** "/* | Latitude : $latitude*/)
                }

            }

        }

        /*val dict = get_store()
        //println(dict)
        for (key in dict.keys) {
            println("$key give "+ dict[key])
        }*/

        println(haversine(1.1, 1.3, 2.7, 2.8))
        GetNodeList(11.4998273, 3.8589519)
    }*/


    fun getAllBoutiques(Cat : String): List<Boutique> {
        val boutiques = mutableListOf<Boutique>()
        Connexion.createStatement().use { stmt ->
            val rs = stmt.executeQuery("SELECT boutique.* " +
                    "FROM boutique, categorie, commerce" +
                    "where categorie.nom = $Cat and commerce.id_categorie = categorie.id and commerce.boutique_id = boutique.id")
            while(rs.next()) {
                boutiques.add(Boutique(
                    id = rs.getInt("id"),
                    nom = rs.getString("nom"),
                    latitude = rs.getDouble("latitude"),
                    longitude = rs.getDouble("longitude")
                ))
            }
        }
        return boutiques
    }








    /*fun getConnection() : Connection {
        val URL = "jdbc:postgresql://localhost:5432/helpmef"
        val USER = "helpmef"
        val PASSWORD = "helpmefmdp"

        return DriverManager.getConnection(URL, USER, PASSWORD)

    }


    fun get_store() : MutableMap<String, List<Double>> {
        val dict = mutableMapOf<String, List<Double>>()
        val Connection  = DriverManager.getConnection("jdbc:postgresql://localhost:5432/helpmef", "helpmef", "helpmefmdp")
        Connection.createStatement().use { stm ->
            val query = "select *from boutique"
            stm.executeQuery(query).use { r->
                while(r.next()) {
                    val latitude = r.getString("latitude")
                    val longitude =r.getString("longitude")
                    val sep = "-"
                    val carac = "$latitude-$longitude"
                    dict[r.getString("nom")] = carac.split(sep)
                        .mapNotNull {
                            it.toDoubleOrNull() // Convertit en Double ou retourne null si échec
                        }
                    //println(dict[r.getString("nom")])
                }
            }
        }

        return dict
    }

    fun haversine(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val R = 6371.0 // Rayon de la Terre en kilomètres

        // Convertir les degrés en radians
        val lat1Rad = Math.toRadians(lat1)
        val lon1Rad = Math.toRadians(lon1)
        val lat2Rad = Math.toRadians(lat2)
        val lon2Rad = Math.toRadians(lon2)

        // Calculer les différences
        val dlat = lat2Rad - lat1Rad
        val dlon = lon2Rad - lon1Rad

        // Appliquer la formule de Haversine
        val a = sin(dlat / 2).pow(2) + cos(lat1Rad) * cos(lat2Rad) * sin(dlon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))

        // Calculer la distance
        return R * c
    }


    fun GetNodeList(CurrentLongitude : Double, CurrentLatitude: Double): MutableList<Noeud> {
        val dict = get_store() //récupération de toutes les boutiques
        val R = 6371.0 // Rayon de la Terre en kilomètres
        val Liste: MutableList<Noeud> = mutableListOf()
        for(key in dict.keys){
            val lat = dict[key]!![0]
            val lon = dict[key]!![1]
            val distance = haversine(CurrentLatitude, CurrentLongitude, lat, lon)
            val noeud = Noeud(lat, lon, key)
            Liste.add(noeud)
            println("$distance et $R on a $lat et $lon")
        }


        return Liste

    }*/
}


