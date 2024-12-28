package com.community.helmef
//import com.community.helmef.ui.home.Boutiques

import com.community.helmef.service.BoutiqueService
import com.community.helmef.ui.home.Boutiques
import postgres.db.postgres.Main

fun main(){
    //val Connection  = Main.getConnection()
    val tt = BoutiqueService().chargeBdBoutique()
    //println(t)
   /* for(b in tt){
        println(b)
    }*/

    println(listOf(*BoutiqueService().chargeBdBoutique().toTypedArray()))
    println(listOf(
        Boutiques("Kamdem Computer", "Électronique", "Téléphone, Ordinateur, Casque"),
        Boutiques("Santa Lucia", "Alimentation", "Pain, Lait, Fromage"),
        Boutiques("Rosa Beauty", "Mode", "Robe, Sac, Chaussures"),
        Boutiques("Tagne All", "Bricolage", "Marteau, Clou, Scie, Ecrou, rondelle"),
        Boutiques("Sportify Pro", "Sport", "Ballon, Raquette, Vélos"),
        Boutiques("Déco Chic", "Décoration", "Vase, Tableau, Bougie"),
        Boutiques("Livre & Co", "Livres", "Roman, Manga, BD"),
        Boutiques("Kid's Paradise", "Jouets", "Puzzle, Poupée, Voiture"),
        Boutiques("Green Garden", "Jardinage", "Plante, Engrais, Pot"),
        Boutiques("MediCare", "Pharmacie", "Médicaments, Vitamines, Bandages"),
        Boutiques("Fashion Hub", "Mode", "T-shirts, Jeans, Vestes, Accessoires, Robes, Lunettes, Montres, Écharpes"),
        Boutiques("Tech World", "Électronique", "Smartphones, Tablettes, Écouteurs, Chargeurs, Batteries, Télévisions"),
        Boutiques("Fresh Market", "Alimentation", "Fruits, Légumes, Jus, Fromages, Charcuteries, Pain, Yaourts"),
        Boutiques("ProTools", "Bricolage", "Visseuse, Perceuse, Marteau, Niveau à bulle, Pince, Tournevis, Ruban adhésif"),
        Boutiques("Sportland", "Sport", "Haltères, Gants de boxe, Tapis de yoga, Balles de tennis, Vélos, Casques, Vêtements sportifs"),
        Boutiques("Artistic Touch", "Décoration", "Bougies, Lampes, Coussins, Plantes décoratives, Rideaux, Vases, Miroirs"),
        Boutiques("Book Nook", "Livres", "Roman, Science-fiction, Fantasy, Polars, Biographies, Livres de cuisine, Bandes dessinées, Poésie"),
        Boutiques("Kids' Corner", "Jouets", "Puzzles, Poupées, Figurines, Jeux de société, Voitures miniatures, Légos"),
        Boutiques("Nature & Care", "Jardinage", "Fleurs, Pots de fleurs, Terreau, Engrais, Arrosoirs, Ciseaux de jardinage, Gants de jardin"),
        Boutiques("PharmaPlus", "Pharmacie", "Aspirines, Crèmes, Pansements, Sirop pour la toux, Vitamines, Suppositoires, Gels désinfectants"),
        Boutiques("Urban Styles", "Mode", "Casquettes, Sneakers, Sweats, Shorts, Bijoux, Bonnets"),
        Boutiques("Pixel Tech", "Électronique", "PC Gaming, Écrans, Imprimantes, Souris, Claviers, SSD, Microphones"),
        Boutiques("Gourmet Express", "Alimentation", "Poissons, Riz, Sauces, Épices, Thé, Café, Biscuits"),
        Boutiques("MasterCraft", "Bricolage", "Scie électrique, Échelles, Outillage électrique, Ruban à mesurer, Clé à molette"),
        Boutiques("Adventure Gear", "Sport", "Chaussures de randonnée, Tentes, Sacs à dos, Lampes frontales, Vêtements thermiques, Bottes"),
        Boutiques("Elegant Wear", "Mode", "Jupes, Robes, Ceintures, Colliers, Gants, Vestes en cuir, Chaussures, Bagues"),
        Boutiques("Digital Hub", "Électronique", "Caméras, Claviers, Smartphones, Écouteurs, Power banks, Moniteurs, Drones"),
        Boutiques("Daily Fresh", "Alimentation", "Légumes, Fruits, Viande, Poissons, Fromages, Beurre, Pâtes, Céréales"),
        Boutiques("FixIt Pro", "Bricolage", "Colle, Vis, Marteaux, Perceuses, Outillage électrique, Gants, Rubans, Équerres"),
        Boutiques("ActiveLife", "Sport", "Vélos, Tapis de course, Haltères, Bandes élastiques, Ballons, Chaussures de sport"),
        Boutiques("Home Décor", "Décoration", "Rideaux, Lampes, Tapis, Meubles, Tableaux, Bougies, Horloges, Plantes artificielles"),
        Boutiques("Page Turners", "Livres", "Romans historiques, Thrillers, Essais, Manuels, Recueils de poésie, Encyclopédies, Magazines"),
        Boutiques("Play World", "Jouets", "Jeux de construction, Voitures téléguidées, Peluches, Jeux éducatifs, Trains miniatures, Figurines"),
        Boutiques("Green Touch", "Jardinage", "Arbres fruitiers, Rosiers, Semences, Sécateurs, Pots en terre cuite, Arrosoirs, Filets"),
        Boutiques("WellCare", "Pharmacie", "Sirop, Antiseptiques, Gels, Bandages, Crèmes, Thermomètres, Masques, Compresses")

    ))
}