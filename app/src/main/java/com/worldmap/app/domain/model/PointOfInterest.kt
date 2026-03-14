package com.worldmap.app.domain.model

/**
 * Точка интереса (POI) — объект на карте с описанием.
 * Загружается через Nominatim API при поиске поблизости.
 */
data class PointOfInterest(
    val id: Long,
    val latitude: Double,
    val longitude: Double,
    val name: String,
    val type: String,
    val category: PoiCategory,
    val address: String = "",
    val description: String = "",
    val distance: Float = 0f,
)

/**
 * Категории объектов на карте
 */
enum class PoiCategory(val label: String, val icon: String) {
    Restaurant("Ресторан", "🍽️"),
    Hotel("Отель", "🏨"),
    Shop("Магазин", "🛒"),
    Fuel("АЗС", "⛽"),
    Hospital("Больница", "🏥"),
    Pharmacy("Аптека", "💊"),
    Bank("Банк", "🏦"),
    Parking("Парковка", "🅿️"),
    Transport("Транспорт", "🚌"),
    Education("Образование", "🎓"),
    Entertainment("Развлечения", "🎭"),
    Sport("Спорт", "🏟️"),
    Park("Парк", "🌳"),
    Monument("Достопримечательность", "🏛️"),
    Church("Храм", "⛪"),
    Other("Другое", "📍"),
    ;

    companion object {
        fun fromOsmType(type: String?): PoiCategory {
            return when (type?.lowercase()) {
                "restaurant", "cafe", "fast_food", "bar", "pub", "food_court" -> Restaurant
                "hotel", "motel", "hostel", "guest_house" -> Hotel
                "supermarket", "convenience", "mall", "shop", "marketplace", "clothes" -> Shop
                "fuel", "charging_station" -> Fuel
                "hospital", "clinic", "doctors" -> Hospital
                "pharmacy" -> Pharmacy
                "bank", "atm" -> Bank
                "parking" -> Parking
                "bus_station", "bus_stop", "train_station", "subway_entrance", "tram_stop" -> Transport
                "school", "university", "college", "library", "kindergarten" -> Education
                "cinema", "theatre", "nightclub", "museum", "gallery" -> Entertainment
                "stadium", "sports_centre", "swimming_pool", "fitness_centre" -> Sport
                "park", "garden", "nature_reserve", "playground" -> Park
                "monument", "memorial", "castle", "ruins", "archaeological_site", "attraction", "viewpoint", "artwork" -> Monument
                "place_of_worship", "church", "mosque", "synagogue" -> Church
                else -> Other
            }
        }
    }
}
