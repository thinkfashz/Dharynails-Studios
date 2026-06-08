package com.example.data

import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.*

class AppRepository(private val appDao: AppDao) {
    val businessConfig: Flow<BusinessConfig?> = appDao.getBusinessConfig()
    val allServices: Flow<List<ServiceEntity>> = appDao.getAllServices()
    val allProducts: Flow<List<ProductEntity>> = appDao.getAllProducts()
    val allReservations: Flow<List<ReservationEntity>> = appDao.getAllReservations()
    val allClients: Flow<List<ClientEntity>> = appDao.getAllClients()

    suspend fun saveBusinessConfig(config: BusinessConfig) {
        appDao.insertBusinessConfig(config)
    }

    suspend fun addService(service: ServiceEntity) {
        appDao.insertService(service)
    }

    suspend fun deleteService(id: Int) {
        appDao.deleteServiceById(id)
    }

    suspend fun addProduct(product: ProductEntity) {
        appDao.insertProduct(product)
    }

    suspend fun deleteProduct(id: Int) {
        appDao.deleteProductById(id)
    }

    suspend fun addReservation(reservation: ReservationEntity) {
        appDao.insertReservation(reservation)

        // Commercial logic: automatically create or update Client list
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dateObj = try {
            dateFormat.parse(reservation.date)
        } catch (e: Exception) {
            Date()
        }

        // Estimate next suggested maintenance (usually 3 weeks = 21 days for manicure)
        val calendar = Calendar.getInstance()
        if (dateObj != null) {
            calendar.time = dateObj
        }
        calendar.add(Calendar.DAY_OF_YEAR, 21)
        val nextSuggestedDate = dateFormat.format(calendar.time)

        val client = ClientEntity(
            phone = reservation.clientPhone.trim(),
            name = reservation.clientName.trim(),
            lastService = reservation.serviceName,
            lastDate = reservation.date,
            nextSuggestedDate = nextSuggestedDate,
            status = "frecuente"
        )
        appDao.insertClient(client)
    }

    suspend fun updateReservationStatus(id: Int, status: String) {
        appDao.updateReservationStatus(id, status)
    }

    suspend fun deleteReservation(id: Int) {
        appDao.deleteReservationById(id)
    }

    suspend fun addClient(client: ClientEntity) {
        appDao.insertClient(client)
    }

    suspend fun deleteClient(phone: String) {
        appDao.deleteClientByPhone(phone)
    }
}
