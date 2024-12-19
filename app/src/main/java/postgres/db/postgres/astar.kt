package postgres.db.postgres

import java.util.PriorityQueue
import kotlin.math.sqrt
import kotlin.math.pow

// Classe représentant un point dans le graphe

data class Noeud(val latitude: Double, val longitude: Double , val boutique : String) {

    override fun toString(): String = "Boutique $boutique de coordonnées ($latitude, $longitude)"

}


// Fonction de construction de graphe pour l'algorithme astar
fun construireGraphe(points: List<Noeud>, distanceMax: Double): Map<Noeud, Map<Noeud, Double>> {
    val graphe = mutableMapOf<Noeud, MutableMap<Noeud, Double>>()

    for (i in points.indices) {
        val point1 = points[i]
        for (j in points.indices) {
            if (i != j) {
                val point2 = points[j]
                val distance = Main.haversine(point1.latitude, point1.longitude, point2.latitude, point2.longitude)
                if (distance <= distanceMax) {
                    graphe.computeIfAbsent(point1) { mutableMapOf() }[point2] = distance
                }
            }
        }
    }

    return graphe
}

// Classe pour la file de priorité

data class NoeudPrioritaire(val noeud: Noeud, val priorite: Double) : Comparable<NoeudPrioritaire> {

    override fun compareTo(autre: NoeudPrioritaire): Int = priorite.compareTo(autre.priorite)

}
// Fonction principale pour trouver le chemin le plus court
fun rechercheAStar(

    graphe: Map<Noeud, Map<Noeud, Double>>, // Le graphe : nœuds et leurs voisins avec poids

    depart: Noeud,                         // Nœud de départ

    arrivee: Noeud                         // Nœud d'arrivée

): List<Noeud> {

    val filePriorite = PriorityQueue<NoeudPrioritaire>()

    filePriorite.add(NoeudPrioritaire(depart, 0.0))
    val chemin = mutableMapOf<Noeud, Noeud>()
    val coutReel = mutableMapOf<Noeud, Double>().withDefault { Double.POSITIVE_INFINITY }
    coutReel[depart] = 0.0

    val coutEstime = mutableMapOf<Noeud, Double>().withDefault { Double.POSITIVE_INFINITY }

    coutEstime[depart] = heuristique(depart, arrivee)

    while (filePriorite.isNotEmpty()) {

        val actuel = filePriorite.poll().noeud

        if (actuel == arrivee) {
            return reconstruireChemin(chemin, actuel)
        }

        for ((voisin, poids) in graphe[actuel] ?: emptyMap()) {

            val nouveauCoutReel = coutReel.getValue(actuel) + poids

            if (nouveauCoutReel < coutReel.getValue(voisin)) {
                chemin[voisin] = actuel
                coutReel[voisin] = nouveauCoutReel
                coutEstime[voisin] = nouveauCoutReel + heuristique(voisin, arrivee)
                if (voisin !in filePriorite.map { it.noeud }) {
                    filePriorite.add(NoeudPrioritaire(voisin, coutEstime.getValue(voisin)))
                }
            }
        }
    }

    return emptyList()

}
// Fonction heuristique (distance euclidienne)
fun heuristique(noeud: Noeud, arrivee: Noeud): Double {
    return sqrt(((arrivee.latitude - noeud.latitude).toDouble().pow(2)) + ((arrivee.longitude - noeud.longitude).toDouble().pow(2)))
}


// Fonction pour reconstruire le chemin

fun reconstruireChemin(chemin: Map<Noeud, Noeud>, actuel: Noeud): List<Noeud> {
    val cheminReconstruit = mutableListOf(actuel)
    var noeudActuel = actuel
    while (chemin.containsKey(noeudActuel)) {
        noeudActuel = chemin[noeudActuel]!!
        cheminReconstruit.add(0, noeudActuel)
    }
    return cheminReconstruit
}

// Fonction principale
fun main() {
    // Définition du graphe
    /*val graphe = mapOf(

        Noeud(0.0, 0.0, "good") to mapOf(Noeud(1.1, 0.0, "good") to 1.0, Noeud(0.0,1.1, "good" ) to 1.0),
        Noeud(1.1, 0.1, "good") to mapOf(Noeud(0.1, 0.1, "good") to 1.0, Noeud(1.1, 1.1 , "good") to 1.0),
        Noeud(0.0, 1.1, "good") to mapOf(Noeud(0.1, 0.1, "good") to 1.0, Noeud(1.1, 1.1, "good") to 1.0),
        Noeud(1.1, 1.1, "good") to mapOf(Noeud(1.1, 0.1, "good") to 1.0, Noeud(0.1, 1.1, "good") to 1.0, Noeud(2.2, 2.2, "good") to 1.5),
        Noeud(2.1, 2.1, "good") to mapOf(Noeud(1.1, 1.1, "good") to 1.5)
    )*/
    val Liste = Main.GetNodeList(11.4998273, 3.8589519)
    val graphe = construireGraphe(Liste, 4.0)
    // Points de départ et d'arrivée
    val depart = Noeud(3.85432, 11.499999, "debut")
    val arrivee = Noeud(3.85516, 11.499811, "fin")
    // Afficher le graphe
    println("Graphe initial :")
    graphe.forEach { (noeud, voisins) ->
        println("$noeud -> $voisins")

    }
    // Afficher le point de départ et d'arrivée
    println("\nPoint de départ : $depart")
    println("Point d'arrivée : $arrivee\n")

    // Recherche du chemin le plus court

    val chemin = rechercheAStar(graphe, depart, arrivee)
    // Afficher le résultat
    if (chemin.isNotEmpty()) {
        println("Chemin trouvé : $chemin")
    } else {
        println("Aucun chemin trouvé entre $depart et $arrivee")
    }
}

