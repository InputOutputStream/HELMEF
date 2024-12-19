package postgres.db.postgres

import java.sql.DriverManager

object Main {
    @JvmStatic

    fun main(args: Array<String>) {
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

        val dict = get_store()
        //println(dict)
        for (key in dict.keys) {
            println("$key give "+ dict[key])
        }
    }


    fun get_store() : MutableMap<String, String> {
        val dict = mutableMapOf<String, String>()
        val Connection  = DriverManager.getConnection("jdbc:postgresql://localhost:5432/helpmef", "helpmef", "helpmefmdp")
        Connection.createStatement().use { stm ->
            val query = "select *from boutique"
            stm.executeQuery(query).use { r->
                while(r.next()) {
                    val latitude = r.getString("latitude")
                    val longitude =r.getString("longitude")
                    dict[r.getString("nom")] = "$latitude&&$longitude"
                }
            }
        }

        return dict
    }
}