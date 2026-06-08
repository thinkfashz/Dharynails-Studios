package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "business_config")
data class BusinessConfig(
    @PrimaryKey val id: Int = 1,
    val name: String = "Dharynails Studios",
    val instagram: String = "dharynails_studios",
    val instagramFollowers: String = "17.4k",
    val whatsappNumber: String = "569XXXXXXXX",
    val address: String = "16 Nte. 3813, Talca",
    val location: String = "Valles del Country",
    val workingHours: String = "Lunes a Sábado, 10:00 a 19:00 hrs.",
    val googleRating: Double = 4.9,
    val googleReviews: Int = 29
)

@Entity(tableName = "services")
data class ServiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val price: Double,
    val durationMinutes: Int,
    val description: String,
    val isActive: Boolean = true
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val price: Double,
    val description: String,
    val stock: Int = 10,
    val isActive: Boolean = true
)

@Entity(tableName = "reservations")
data class ReservationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val serviceName: String,
    val date: String,
    val time: String,
    val clientName: String,
    val clientPhone: String,
    val comment: String,
    val status: String = "nueva", // "nueva", "confirmada", "atendida", "cancelada"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "clients")
data class ClientEntity(
    @PrimaryKey val phone: String,
    val name: String,
    val lastService: String,
    val lastDate: String,
    val nextSuggestedDate: String,
    val status: String = "nueva" // "nueva", "frecuente", "inactiva"
)
