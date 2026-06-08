package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        BusinessConfig::class,
        ServiceEntity::class,
        ProductEntity::class,
        ReservationEntity::class,
        ClientEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "dharynails_database"
                )
                .addCallback(AppDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            scope.launch(Dispatchers.IO) {
                INSTANCE?.let { database ->
                    val dao = database.appDao()
                    
                    // Seed Business Config
                    dao.insertBusinessConfig(
                        BusinessConfig(
                            id = 1,
                            name = "Dharynails Studios",
                            instagram = "dharynails_studios",
                            instagramFollowers = "17.4k",
                            whatsappNumber = "569XXXXXXXX",
                            address = "16 Nte. 3813, Talca",
                            location = "Valles del Country",
                            workingHours = "Lunes a Sábado, 10:00 a 19:00 hrs.",
                            googleRating = 4.9,
                            googleReviews = 29
                        )
                    )

                    // Seed Services
                    dao.insertService(ServiceEntity(name = "Manicure Rusa", price = 27000.0, durationMinutes = 60, description = "Limpieza profunda de cutículas con torno y limado profesional."))
                    dao.insertService(ServiceEntity(name = "Manicure Permanente", price = 22000.0, durationMinutes = 45, description = "Esmaltado de larga duración con curado en lámpara LED."))
                    dao.insertService(ServiceEntity(name = "Kapping / Refuerzo", price = 30000.0, durationMinutes = 75, description = "Grosor y resistencia extra sobre uña natural para evitar quiebres."))
                    dao.insertService(ServiceEntity(name = "Uñas con Extensión", price = 38000.0, durationMinutes = 120, description = "Extensiones elegantes en polygel o acrílico ultra resistentes."))
                    dao.insertService(ServiceEntity(name = "Pedicure", price = 27000.0, durationMinutes = 90, description = "Exfoliación, retiro de durezas y esmaltado impecable para tus pies."))

                    // Seed Products
                    dao.insertProduct(ProductEntity(name = "Aceite de Cutícula", price = 5990.0, description = "Hidratación profunda con notas de coco y almendras y aplicador tipo pluma."))
                    dao.insertProduct(ProductEntity(name = "Crema de Manos", price = 6990.0, description = "Nutrición intensa con vitamina E y manteca de karité."))
                    dao.insertProduct(ProductEntity(name = "Lima Profesional", price = 2990.0, description = "Gramaje ideal para perfeccionar bordes sin dañar la uña natural."))
                    dao.insertProduct(ProductEntity(name = "Kit Cuidado Post-Manicure", price = 12990.0, description = "Incluye crema reparadora, ablandador, lima y base fortalecedora con keratina."))
                    dao.insertProduct(ProductEntity(name = "Esmalte Nude Classic", price = 7990.0, description = "Tono nude natural y sofisticado, secado ultra rápido."))
                    dao.insertProduct(ProductEntity(name = "Removedor Suave", price = 4990.0, description = "Fórmula hidratante libre de acetona pura, ideal para proteger capas naturales."))
                    
                    // Seed Clients
                    dao.insertClient(ClientEntity(phone = "+56911112222", name = "María González", lastService = "Manicure Rusa", lastDate = "2026-05-15", nextSuggestedDate = "2026-06-15", status = "frecuente"))
                    dao.insertClient(ClientEntity(phone = "+56933334444", name = "Camila Rojas", lastService = "Kapping", lastDate = "2026-05-20", nextSuggestedDate = "2026-06-18", status = "nueva"))
                    dao.insertClient(ClientEntity(phone = "+56955556666", name = "Paula Muñoz", lastService = "Uñas con Extensión", lastDate = "2026-04-10", nextSuggestedDate = "2026-05-10", status = "inactiva"))
                }
            }
        }
    }
}
