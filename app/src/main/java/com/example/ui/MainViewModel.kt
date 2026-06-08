package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Screen navigation tabs enum
enum class AppTab {
    INICIO,
    SERVICIOS,
    AGENDA,
    PRODUCTOS,
    CONTACTO,
    ADMIN
}

// Nail color option data class
data class NailColor(
    val id: String,
    val name: String,
    val color: Color,
    val labelColor: Color = Color.White,
    val isGlitter: Boolean = false,
    val isFrench: Boolean = false,
    val description: String
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application, viewModelScope)
    private val repository = AppRepository(database.appDao())

    // Active bottom navigation tab
    var activeTab by mutableStateOf(AppTab.INICIO)
        private set

    // Shopping Cart mapping product ID to quantity
    val cart = mutableStateMapOf<Int, Int>()

    // Interactive nail painting state
    val nailColorOptions = listOf(
        NailColor("nude", "Nude Imperial", Color(0xFFE8C5B9), Color(0xFF6F4E37), description = "Sofisticado y natural, ideal para cualquier ocasión."),
        NailColor("pink", "Rosa Bebé", Color(0xFFF2B0C3), Color(0xFF4A154B), description = "Tierno, dulce y súper femenino, un clásico impecable."),
        NailColor("white", "Blanco Perla", Color(0xFFF6F6F6), Color(0xFF1E1E1E), description = "Un brillo perlado sutil y con destellos de lujo."),
        NailColor("red", "Rojo Elegante", Color(0xFFA61C2C), Color(0xFFFFFFFF), description = "Bipolar entre la sensualidad y la elegancia clásica."),
        NailColor("french", "Estilo Francesa", Color(0xFFF9E8E8), Color(0xFF7D1B43), isFrench = true, description = "Sofisticada punta blanca con base nude natural."),
        NailColor("glitter", "Destellos Dorado", Color(0xFFE2C974), Color(0xFF3E2723), isGlitter = true, description = "Glitter brillante con reflejos dorados de gala.")
    )

    var selectedNailColor by mutableStateOf(nailColorOptions[0])
        private set

    // Form inputs for reservation
    var bookingName by mutableStateOf("")
    var bookingPhone by mutableStateOf("")
    var bookingComment by mutableStateOf("")
    var selectedServiceForBooking by mutableStateOf<ServiceEntity?>(null)
    var selectedDateForBooking by mutableStateOf("")
    var selectedTimeForBooking by mutableStateOf("")

    // Admin authentication state
    var isAdminAuthenticated by mutableStateOf(false)
        private set

    // Expose database sources reactively
    val businessConfig: StateFlow<BusinessConfig?> = repository.businessConfig
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val services: StateFlow<List<ServiceEntity>> = repository.allServices
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val products: StateFlow<List<ProductEntity>> = repository.allProducts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val reservations: StateFlow<List<ReservationEntity>> = repository.allReservations
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val clients: StateFlow<List<ClientEntity>> = repository.allClients
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Navigation and tab controls
    fun switchTab(tab: AppTab) {
        activeTab = tab
    }

    // Nail paint interactive control
    fun selectNailColor(nailColor: NailColor) {
        selectedNailColor = nailColor
    }

    fun applyDesignToBooking() {
        bookingComment = "Hola! Quiero mi cita con el diseño '${selectedNailColor.name}'."
        switchTab(AppTab.AGENDA)
    }

    // Shopping Cart actions
    fun addToCart(product: ProductEntity) {
        val qty = cart[product.id] ?: 0
        cart[product.id] = qty + 1
    }

    fun removeOneFromCart(product: ProductEntity) {
        val qty = cart[product.id] ?: 0
        if (qty <= 1) {
            cart.remove(product.id)
        } else {
            cart[product.id] = qty - 1
        }
    }

    fun clearCart() {
        cart.clear()
    }

    // Reservation process
    fun submitBooking(service: ServiceEntity, date: String, time: String, name: String, phone: String, comment: String) {
        viewModelScope.launch {
            val reservation = ReservationEntity(
                serviceName = service.name,
                date = date,
                time = time,
                clientName = name,
                clientPhone = phone,
                comment = comment,
                status = "nueva"
            )
            repository.addReservation(reservation)
            
            // Clear booking fields after saving (inputs will remain for WA generation)
            bookingName = ""
            bookingPhone = ""
            bookingComment = ""
            selectedServiceForBooking = null
            selectedDateForBooking = ""
            selectedTimeForBooking = ""
        }
    }

    // Admin authentication
    fun loginAdmin(password: String): Boolean {
        if (password == "dhary123" || password == "admin") {
            isAdminAuthenticated = true
            return true
        }
        return false
    }

    fun logoutAdmin() {
        isAdminAuthenticated = false
    }

    // Admin panel actions
    fun saveConfig(config: BusinessConfig) {
        viewModelScope.launch {
            repository.saveBusinessConfig(config)
        }
    }

    fun createService(name: String, price: Double, duration: Int, description: String) {
        viewModelScope.launch {
            repository.addService(ServiceEntity(name = name, price = price, durationMinutes = duration, description = description, isActive = true))
        }
    }

    fun deleteService(id: Int) {
        viewModelScope.launch {
            repository.deleteService(id)
        }
    }

    fun createProduct(name: String, price: Double, description: String, stock: Int) {
        viewModelScope.launch {
            repository.addProduct(ProductEntity(name = name, price = price, description = description, stock = stock, isActive = true))
        }
    }

    fun deleteProduct(id: Int) {
        viewModelScope.launch {
            repository.deleteProduct(id)
        }
    }

    fun updateReservationStatus(id: Int, status: String) {
        viewModelScope.launch {
            repository.updateReservationStatus(id, status)
        }
    }

    fun deleteReservation(id: Int) {
        viewModelScope.launch {
            repository.deleteReservation(id)
        }
    }

    fun deleteClient(phone: String) {
        viewModelScope.launch {
            repository.deleteClient(phone)
        }
    }
}
