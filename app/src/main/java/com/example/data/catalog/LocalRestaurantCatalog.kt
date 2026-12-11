package com.example.data.catalog

import com.example.R
import com.example.data.model.MenuItem
import com.example.data.model.Restaurant

data class NeighborhoodPreset(
    val label: String,
    val streetAddress: String,
    val deliveryNote: String,
    val lat: Double,
    val lng: Double
)

object LocalRestaurantCatalog {

    val neighborhoodPresets = listOf(
        NeighborhoodPreset(
            label = "Home",
            streetAddress = "14, 12th Main Rd, Indiranagar",
            deliveryNote = "Leave with security guard at Gate 2",
            lat = 12.9718,
            lng = 77.6412
        ),
        NeighborhoodPreset(
            label = "Office",
            streetAddress = "88, 80 Feet Rd, Koramangala 4th Block",
            deliveryNote = "Call on arrival at reception lobby",
            lat = 12.9352,
            lng = 77.6245
        ),
        NeighborhoodPreset(
            label = "Flat",
            streetAddress = "22, 27th Main Rd, HSR Layout Sector 1",
            deliveryNote = "Ring bell 302, 3rd floor",
            lat = 12.9121,
            lng = 77.6446
        )
    )

    val restaurants: List<Restaurant> = listOf(
        Restaurant(
            id = "saffron_tandoor",
            name = "Saffron & Tandoor",
            cuisine = "North Indian",
            tagline = "Charcoal-fired kebabs, slow-cooked dum biryani, and velvety makhani curries",
            neighborhood = "Indiranagar",
            address = "100 Feet Rd, Indiranagar",
            lat = 12.9784,
            lng = 77.6408,
            rating = 4.9,
            reviewCount = 640,
            etaMinMinutes = 20,
            etaMaxMinutes = 28,
            deliveryFeeCents = 0L,
            distanceKm = 1.2,
            imageRes = R.drawable.img_hero_feast,
            courierName = "Rohan S.",
            courierVehicle = "EV Scooter • Hot Bag",
            courierRating = 4.95,
            menuItems = listOf(
                MenuItem(
                    id = "hyderabadi_dum_biryani",
                    restaurantId = "saffron_tandoor",
                    category = "Biryanis & Curries",
                    name = "Hyderabadi Dum Biryani",
                    description = "Long-grain aged basmati layered with saffron, caramelized onions, mint, and mirchi ka salan.",
                    priceCents = 34900L,
                    isChefPick = true,
                    calories = 780
                ),
                MenuItem(
                    id = "old_delhi_butter_chicken",
                    restaurantId = "saffron_tandoor",
                    category = "Biryanis & Curries",
                    name = "Old Delhi Butter Chicken",
                    description = "Tandoor-roasted chicken tikka simmered in silky tomato-fenugreek gravy with cultured butter.",
                    priceCents = 36900L,
                    isChefPick = true,
                    calories = 740
                ),
                MenuItem(
                    id = "paneer_lababdar_combo",
                    restaurantId = "saffron_tandoor",
                    category = "Biryanis & Curries",
                    name = "Paneer Lababdar & Garlic Naan",
                    description = "Soft malai paneer cubes in spiced cashew-tomato masala served with two blistered garlic naans.",
                    priceCents = 31900L,
                    dietaryTags = listOf("Veg"),
                    calories = 710
                ),
                MenuItem(
                    id = "tandoori_achar_chaap",
                    restaurantId = "saffron_tandoor",
                    category = "Tandoor Starters",
                    name = "Smoked Achari Paneer Tikka",
                    description = "Charred cottage cheese skewers marinated in pickling spices, hung curd, and mint chutney.",
                    priceCents = 24900L,
                    dietaryTags = listOf("Veg", "Gluten-Free"),
                    calories = 420
                ),
                MenuItem(
                    id = "smoked_masala_chaas",
                    restaurantId = "saffron_tandoor",
                    category = "Coolers & Drinks",
                    name = "Roasted Jeera Masala Chaas",
                    description = "Chilled churned buttermilk tempered with roasted cumin, curry leaves, and fresh coriander.",
                    priceCents = 7900L,
                    dietaryTags = listOf("Veg"),
                    calories = 95
                )
            )
        ),
        Restaurant(
            id = "brick_basil_india",
            name = "Brick & Basil",
            cuisine = "Pizza",
            tagline = "Hand-stretched sourdough crusts topped with local buffalo mozzarella and desi heat",
            neighborhood = "Koramangala",
            address = "80 Feet Rd, Koramangala",
            lat = 12.9368,
            lng = 77.6212,
            rating = 4.8,
            reviewCount = 412,
            etaMinMinutes = 22,
            etaMaxMinutes = 30,
            deliveryFeeCents = 2900L,
            distanceKm = 2.1,
            imageRes = R.drawable.img_pizza_oven,
            courierName = "Priya N.",
            courierVehicle = "E-Bike • Thermal Carrier",
            courierRating = 4.94,
            menuItems = listOf(
                MenuItem(
                    id = "margherita_classica",
                    restaurantId = "brick_basil_india",
                    category = "Wood-Fired Pizzas",
                    name = "Classic Burrata Margherita",
                    description = "San Marzano tomato passata, fresh creamy mozzarella, sweet basil, cold-pressed olive oil.",
                    priceCents = 39900L,
                    dietaryTags = listOf("Veg"),
                    isChefPick = true,
                    calories = 720
                ),
                MenuItem(
                    id = "tandoori_paneer_pie",
                    restaurantId = "brick_basil_india",
                    category = "Wood-Fired Pizzas",
                    name = "Smoked Tandoori Paneer Pie",
                    description = "Charred makhani paneer, pickled red onions, bell peppers, mint-coriander drizzle.",
                    priceCents = 42900L,
                    dietaryTags = listOf("Veg", "Spicy"),
                    isChefPick = true,
                    calories = 810
                ),
                MenuItem(
                    id = "peri_peri_chicken_pie",
                    restaurantId = "brick_basil_india",
                    category = "Wood-Fired Pizzas",
                    name = "Guntur Chili Chicken Diavola",
                    description = "Spiced roast chicken, Guntur chili honey glaze, roasted garlic, melted mozzarella.",
                    priceCents = 44900L,
                    dietaryTags = listOf("Spicy"),
                    calories = 860
                ),
                MenuItem(
                    id = "garlic_herb_knots",
                    restaurantId = "brick_basil_india",
                    category = "Sides",
                    name = "Chili Garlic Dough Knots (6pc)",
                    description = "Warm oven-baked knots brushed with garlic butter, parmesan, and marinara dip.",
                    priceCents = 17900L,
                    dietaryTags = listOf("Veg"),
                    calories = 410
                ),
                MenuItem(
                    id = "kokum_fizz",
                    restaurantId = "brick_basil_india",
                    category = "Coolers & Drinks",
                    name = "Sparkling Kokum Nimbu Soda",
                    description = "Tangy coastal kokum reduction topped with lime and sparkling soda.",
                    priceCents = 9900L,
                    dietaryTags = listOf("Vegan"),
                    calories = 110
                )
            )
        ),
        Restaurant(
            id = "kumo_asian_kitchen",
            name = "Kumo Bowl & Momos",
            cuisine = "Asian",
            tagline = "Steaming Himalayan thukpa, silky tonkotsu ramen, and pan-seared momos",
            neighborhood = "Church Street",
            address = "42 Church St, Shanthala Nagar",
            lat = 12.9752,
            lng = 77.6046,
            rating = 4.8,
            reviewCount = 385,
            etaMinMinutes = 20,
            etaMaxMinutes = 29,
            deliveryFeeCents = 3500L,
            distanceKm = 2.6,
            imageRes = R.drawable.img_ramen_bowl,
            courierName = "Arjun K.",
            courierVehicle = "Scooter • Spill-Proof Box",
            courierRating = 4.96,
            menuItems = listOf(
                MenuItem(
                    id = "darjeeling_thukpa_ramen",
                    restaurantId = "kumo_asian_kitchen",
                    category = "Ramen & Thukpa Bowls",
                    name = "Charred Garlic Chicken Ramen",
                    description = "Rich 14-hour broth, seared chicken chashu, jammy soft-boiled egg, scallions, chili oil.",
                    priceCents = 37900L,
                    isChefPick = true,
                    calories = 790
                ),
                MenuItem(
                    id = "spicy_miso_veg_bowl",
                    restaurantId = "kumo_asian_kitchen",
                    category = "Ramen & Thukpa Bowls",
                    name = "Sichuan Chili Tofu Ramen",
                    description = "Savory shiitake-miso broth, crispy sesame tofu, charred corn, handmade wheat noodles.",
                    priceCents = 32900L,
                    dietaryTags = listOf("Veg", "Spicy"),
                    calories = 620
                ),
                MenuItem(
                    id = "kurkure_momos",
                    restaurantId = "kumo_asian_kitchen",
                    category = "Momos & Dim Sum",
                    name = "Pan-Seared Chicken Momos (6pc)",
                    description = "Crispy-bottomed Tibetan dumplings served with fiery roasted tomato-garlic chutney.",
                    priceCents = 19900L,
                    isChefPick = true,
                    calories = 430
                ),
                MenuItem(
                    id = "steamed_veg_momos",
                    restaurantId = "kumo_asian_kitchen",
                    category = "Momos & Dim Sum",
                    name = "Steamed Himalayan Veg Momos (6pc)",
                    description = "Delicate hand-pleated parcels stuffed with cabbage, ginger, carrots, and toasted sesame.",
                    priceCents = 16900L,
                    dietaryTags = listOf("Veg", "Vegan"),
                    calories = 340
                ),
                MenuItem(
                    id = "iced_peach_oolong",
                    restaurantId = "kumo_asian_kitchen",
                    category = "Coolers & Drinks",
                    name = "Darjeeling Iced Peach Tea",
                    description = "Cold-brewed first-flush Darjeeling tea shaken with peach nectar and mint.",
                    priceCents = 11900L,
                    dietaryTags = listOf("Vegan"),
                    calories = 90
                )
            )
        ),
        Restaurant(
            id = "masala_taco_co",
            name = "Desi Masa & Wraps",
            cuisine = "Street Wraps",
            tagline = "Crisp masala tacos, smoky kathi rolls, and fresh avocado-coriander salsas",
            neighborhood = "HSR Layout",
            address = "19th Main Rd, HSR Layout",
            lat = 12.9145,
            lng = 77.6382,
            rating = 4.9,
            reviewCount = 510,
            etaMinMinutes = 16,
            etaMaxMinutes = 24,
            deliveryFeeCents = 1900L,
            distanceKm = 1.6,
            imageRes = R.drawable.img_taco_platter,
            courierName = "Vikram D.",
            courierVehicle = "EV Bike • Express Pack",
            courierRating = 4.92,
            menuItems = listOf(
                MenuItem(
                    id = "pepper_chicken_tacos",
                    restaurantId = "masala_taco_co",
                    category = "Desi Tacos & Rolls",
                    name = "Chettinad Pepper Chicken Tacos",
                    description = "Three soft warm tortillas filled with roasted pepper chicken, avocado crema, pickled onion, lime.",
                    priceCents = 29900L,
                    isChefPick = true,
                    calories = 640
                ),
                MenuItem(
                    id = "peri_paneer_tacos",
                    restaurantId = "masala_taco_co",
                    category = "Desi Tacos & Rolls",
                    name = "Peri-Peri Paneer Tikka Tacos",
                    description = "Charred smoky paneer, corn-cilantro salsa, mint mayo, crunchy slaw.",
                    priceCents = 27900L,
                    dietaryTags = listOf("Veg", "Spicy"),
                    isChefPick = true,
                    calories = 590
                ),
                MenuItem(
                    id = "crispy_aloo_chaat_tacos",
                    restaurantId = "masala_taco_co",
                    category = "Desi Tacos & Rolls",
                    name = "Crispy Aloo Chaat Tacos",
                    description = "Spiced baby potatoes, tamarind glaze, pomegranate pearls, sev crunch, fresh coriander.",
                    priceCents = 23900L,
                    dietaryTags = listOf("Veg"),
                    calories = 510
                ),
                MenuItem(
                    id = "loaded_masala_nachos",
                    restaurantId = "masala_taco_co",
                    category = "Chaat & Sides",
                    name = "Guac & Masala Corn Nachos",
                    description = "Warm hand-cut tortilla chips topped with smashed avocado, spiced rajma, and jalapeno crema.",
                    priceCents = 21900L,
                    dietaryTags = listOf("Veg", "Gluten-Free"),
                    calories = 480
                ),
                MenuItem(
                    id = "kala_khatta_shikanji",
                    restaurantId = "masala_taco_co",
                    category = "Coolers & Drinks",
                    name = "Banta Nimbu Shikanji",
                    description = "Fizzy Indian street-style spiced lemonade with black salt and crushed mint.",
                    priceCents = 8900L,
                    dietaryTags = listOf("Vegan"),
                    calories = 100
                )
            )
        )
    )

    val cuisineCategories = listOf("All", "North Indian", "Pizza", "Asian", "Street Wraps")

    fun findRestaurant(id: String): Restaurant? = restaurants.firstOrNull { it.id == id }

    fun routeWaypoints(
        startLat: Double,
        startLng: Double,
        endLat: Double,
        endLng: Double
    ): List<Pair<Double, Double>> {
        val midLat1 = startLat + (endLat - startLat) * 0.35
        val midLng1 = startLng + (endLng - startLng) * 0.12
        val midLat2 = startLat + (endLat - startLat) * 0.62
        val midLng2 = startLng + (endLng - startLng) * 0.72
        val midLat3 = startLat + (endLat - startLat) * 0.88
        val midLng3 = startLng + (endLng - startLng) * 0.86
        return listOf(
            startLat to startLng,
            midLat1 to midLng1,
            midLat2 to midLng2,
            midLat3 to midLng3,
            endLat to endLng
        )
    }

    fun interpolateRoute(
        startLat: Double,
        startLng: Double,
        endLat: Double,
        endLng: Double,
        fraction: Double
    ): Pair<Double, Double> {
        val clamped = fraction.coerceIn(0.0, 1.0)
        val pts = routeWaypoints(startLat, startLng, endLat, endLng)
        val segments = pts.size - 1
        val scaled = clamped * segments
        val idx = scaled.toInt().coerceIn(0, segments - 1)
        val localT = scaled - idx
        val (aLat, aLng) = pts[idx]
        val (bLat, bLng) = pts[idx + 1]
        return (aLat + (bLat - aLat) * localT) to (aLng + (bLng - aLng) * localT)
    }
}
