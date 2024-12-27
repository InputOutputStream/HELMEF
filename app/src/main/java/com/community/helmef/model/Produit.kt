package com.community.helmef.model
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "produit")
data class Produit(
    val id: Int = 0,
    val nom : String,
    val description : String,
    val id_categporie : Int
)
