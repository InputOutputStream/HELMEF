package com.community.helmef.model
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "boutique")
@Serializable
data class Boutique (
    var id: Int = 0,
    val nom: String,
    val latitude : Double,
    val longitude : Double
)