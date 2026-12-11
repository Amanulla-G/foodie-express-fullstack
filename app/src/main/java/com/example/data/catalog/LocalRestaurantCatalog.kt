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
            streetAddress = "742 Valencia St, Apt 4B",
            deliveryNote = "Ring bell 4B, leave inside foyer",
            lat = 37.7612,
            lng = -122.4218
        ),
        NeighborhoodPreset(
            label = "Studio",
            streetAddress = "185 Clara St, Suite 200",
            deliveryNote = "Text on arrival at glass entrance",
            lat = 37.7798,
            lng = -122.4009
        ),
        NeighborhoodPreset(
            label = "Parkside",
            streetAddress = "920 Haight St, Unit 2",
            deliveryNote = "Side gate near patio",
            lat = 37.7712,
            lng = -122.4378
        )
    )

    val restaurants: List<Restaurant> = listOf(
        Restaurant(
            id = "nonnas_brick_oven",
            name = "Nonna's Brick Oven",
            cuisine = "Pizza",
            tagline = "72-hour sourdough crust baked in a roaring oak-fired dome",
            neighborhood = "Hayes Valley",
            address = "418 Hayes St",
            lat = 37.7764,
            lng = -122.4234,
            rating = 4.9,
            reviewCount = 428,
            etaMinMinutes = 18,
            etaMaxMinutes = 25,
            deliveryFeeCents = 199L,
            distanceMiles = 0.6,
            imageRes = R.drawable.img_pizza_oven,
            courierName = "Mateo V.",
            courierVehicle = "E-Bike • Thermal Bag",
            courierRating = 4.95,
            menuItems = listOf(
                MenuItem(
                    id = "margherita_classica",
                    restaurantId = "nonnas_brick_oven",
                    category = "Wood-Fired Pizzas",
                    name = "Margherita Classica",
                    description = "Crushed San Marzano DOP tomatoes, fior di latte, sweet basil, cold-pressed olive oil.",
                    priceCents = 1850L,
                    dietaryTags = listOf("Vegetarian"),
                    isChefPick = true,
                    calories = 740
                ),
                MenuItem(
                    id = "hot_honey_diavola",
                    restaurantId = "nonnas_brick_oven",
                    category = "Wood-Fired Pizzas",
                    name = "Calabrian Hot Honey Diavola",
                    description = "Crispy cup-and-char pepperoni, whipped ricotta, chili oil, wildflower hot honey.",
                    priceCents = 2150L,
                    dietaryTags = listOf("Spicy"),
                    isChefPick = true,
                    calories = 890
                ),
                MenuItem(
                    id = "truffle_funghi",
                    restaurantId = "nonnas_brick_oven",
                    category = "Wood-Fired Pizzas",
                    name = "Roasted Wild Mushroom",
                    description = "Chanterelle & cremini mushrooms, fontina, thyme, black garlic crema.",
                    priceCents = 2050L,
                    dietaryTags = listOf("Vegetarian"),
                    calories = 780
                ),
                MenuItem(
                    id = "garlic_knots",
                    restaurantId = "nonnas_brick_oven",
                    category = "Starters & Sides",
                    name = "Truffle Garlic Knots (6pc)",
                    description = "Warm blistered dough brushed with roasted garlic butter, pecorino, warm marinara.",
                    priceCents = 850L,
                    dietaryTags = listOf("Vegetarian"),
                    calories = 460
                ),
                MenuItem(
                    id = "blood_orange_soda",
                    restaurantId = "nonnas_brick_oven",
                    category = "Drinks",
                    name = "Sicilian Blood Orange Soda",
                    description = "Sparkling Italian aranciata rossa over crushed ice.",
                    priceCents = 425L,
                    calories = 130
                )
            )
        ),
        Restaurant(
            id = "kumo_noodle_bar",
            name = "Kumo Noodle Bar",
            cuisine = "Ramen",
            tagline = "18-hour bone broth simmered daily with hand-cut alkaline noodles",
            neighborhood = "Lower Haight",
            address = "562 Haight St",
            lat = 37.7721,
            lng = -122.4312,
            rating = 4.8,
            reviewCount = 319,
            etaMinMinutes = 20,
            etaMaxMinutes = 28,
            deliveryFeeCents = 249L,
            distanceMiles = 0.9,
            imageRes = R.drawable.img_ramen_bowl,
            courierName = "Hana K.",
            courierVehicle = "Scooter • Spill-Proof Box",
            courierRating = 4.98,
            menuItems = listOf(
                MenuItem(
                    id = "kumo_tonkotsu",
                    restaurantId = "kumo_noodle_bar",
                    category = "Signature Ramen",
                    name = "Black Garlic Tonkotsu",
                    description = "Velvety pork bone broth, seared chashu belly, ajitama egg, wood ear mushrooms, toasted sesame.",
                    priceCents = 1950L,
                    isChefPick = true,
                    calories = 860
                ),
                MenuItem(
                    id = "spicy_miso_ramen",
                    restaurantId = "kumo_noodle_bar",
                    category = "Signature Ramen",
                    name = "Red Miso Chili Ramen",
                    description = "Fermented Hokkaido miso, charred corn, ground pork soboro, rayu chili oil, scallions.",
                    priceCents = 1900L,
                    dietaryTags = listOf("Spicy"),
                    calories = 810
                ),
                MenuItem(
                    id = "yuzu_shio_veggie",
                    restaurantId = "kumo_noodle_bar",
                    category = "Signature Ramen",
                    name = "Yuzu Kombu Veggie Ramen",
                    description = "Bright kelp & shiitake dashi, crispy tofu, bamboo shoots, fresh yuzu zest.",
                    priceCents = 1750L,
                    dietaryTags = listOf("Vegan"),
                    calories = 590
                ),
                MenuItem(
                    id = "crispy_gyoza",
                    restaurantId = "kumo_noodle_bar",
                    category = "Izakaya Small Plates",
                    name = "Lacy Skirt Pork Gyoza (6pc)",
                    description = "Pan-seared dumplings with ginger-soy dipping tare and crispy chili crunch.",
                    priceCents = 950L,
                    isChefPick = true,
                    calories = 420
                ),
                MenuItem(
                    id = "matcha_yuzu_fizz",
                    restaurantId = "kumo_noodle_bar",
                    category = "Drinks",
                    name = "Sparkling Yuzu Matcha",
                    description = "Ceremonial Uji matcha layered over cold sparkling yuzu tonic.",
                    priceCents = 550L,
                    dietaryTags = listOf("Vegan"),
                    calories = 80
                )
            )
        ),
        Restaurant(
            id = "sol_masa_kitchen",
            name = "Sol & Masa Kitchen",
            cuisine = "Tacos",
            tagline = "Heirloom nixtamal corn tortillas pressed to order over mesquite",
            neighborhood = "Mission District",
            address = "814 Valencia St",
            lat = 37.7598,
            lng = -122.4212,
            rating = 4.9,
            reviewCount = 540,
            etaMinMinutes = 14,
            etaMaxMinutes = 20,
            deliveryFeeCents = 149L,
            distanceMiles = 0.4,
            imageRes = R.drawable.img_taco_platter,
            courierName = "Carlos M.",
            courierVehicle = "E-Bike • Express Carrier",
            courierRating = 4.92,
            menuItems = listOf(
                MenuItem(
                    id = "carne_asada_trio",
                    restaurantId = "sol_masa_kitchen",
                    category = "Heirloom Tacos",
                    name = "Mesquite Carne Asada Trio",
                    description = "Charred prime skirt steak, avocado crema, pickled red onion, queso fresco, charred lime.",
                    priceCents = 1650L,
                    dietaryTags = listOf("Gluten-Free"),
                    isChefPick = true,
                    calories = 680
                ),
                MenuItem(
                    id = "al_pastor_trio",
                    restaurantId = "sol_masa_kitchen",
                    category = "Heirloom Tacos",
                    name = "Spit-Roasted Al Pastor Trio",
                    description = "Achiote pork shoulder, roasted pineapple, cilantro, salsa verde cruda.",
                    priceCents = 1550L,
                    dietaryTags = listOf("Gluten-Free"),
                    calories = 640
                ),
                MenuItem(
                    id = "crispy_cauliflower_tacos",
                    restaurantId = "sol_masa_kitchen",
                    category = "Heirloom Tacos",
                    name = "Chipotle Cauliflower Tacos",
                    description = "Crispy roasted florets, black bean puree, pepita crunch, lime slaw.",
                    priceCents = 1450L,
                    dietaryTags = listOf("Vegan", "Gluten-Free"),
                    calories = 520
                ),
                MenuItem(
                    id = "guac_totopos",
                    restaurantId = "sol_masa_kitchen",
                    category = "Salsas & Sides",
                    name = "Molcajete Guacamole & Chips",
                    description = "Smashed Hass avocado, serrano, charred tomatillo salsa, warm hand-cut tortilla chips.",
                    priceCents = 1050L,
                    dietaryTags = listOf("Vegan", "Gluten-Free"),
                    isChefPick = true,
                    calories = 490
                ),
                MenuItem(
                    id = "hibiscus_agua_fresca",
                    restaurantId = "sol_masa_kitchen",
                    category = "Drinks",
                    name = "Jamaica Hibiscus Cooler",
                    description = "House-steeped hibiscus flower tea with fresh lime and cane sugar.",
                    priceCents = 450L,
                    dietaryTags = listOf("Vegan"),
                    calories = 110
                )
            )
        ),
        Restaurant(
            id = "harvest_ember",
            name = "Harvest & Ember",
            cuisine = "Mediterranean",
            tagline = "Wood-roasted mezze bowls, pomegranate dips, and blistered flatbread",
            neighborhood = "Dolores Park",
            address = "312 18th St",
            lat = 37.7618,
            lng = -122.4256,
            rating = 4.7,
            reviewCount = 264,
            etaMinMinutes = 20,
            etaMaxMinutes = 27,
            deliveryFeeCents = 0L,
            distanceMiles = 0.7,
            imageRes = R.drawable.img_hero_feast,
            courierName = "Nadia R.",
            courierVehicle = "Hybrid Compact • Hot Tote",
            courierRating = 4.94,
            menuItems = listOf(
                MenuItem(
                    id = "mezze_feast_bowl",
                    restaurantId = "harvest_ember",
                    category = "Signature Bowls",
                    name = "Herb Shawarma & Za'atar Bowl",
                    description = "Charred chicken thigh, saffron quinoa, whipped hummus, pickled turnips, warm pita.",
                    priceCents = 1795L,
                    isChefPick = true,
                    calories = 710
                ),
                MenuItem(
                    id = "roasted_carrot_feta",
                    restaurantId = "harvest_ember",
                    category = "Signature Bowls",
                    name = "Charred Honey Carrot & Feta Bowl",
                    description = "Heirloom carrots, crispy chickpeas, Greek feta, fresh dill, lemon-tahini drizzle.",
                    priceCents = 1650L,
                    dietaryTags = listOf("Vegetarian", "Gluten-Free"),
                    calories = 590
                ),
                MenuItem(
                    id = "pomegranate_baba",
                    restaurantId = "harvest_ember",
                    category = "Flatbreads & Dips",
                    name = "Smoked Eggplant & Flatbread",
                    description = "Fire-blistered flatbread with pomegranate baba ganoush, extra-virgin olive oil, dukkah.",
                    priceCents = 1250L,
                    dietaryTags = listOf("Vegan"),
                    isChefPick = true,
                    calories = 480
                ),
                MenuItem(
                    id = "mint_lemonade",
                    restaurantId = "harvest_ember",
                    category = "Drinks",
                    name = "Crushed Mint Lemonade",
                    description = "Fresh-pressed Meyer lemon juice shaken with garden mint.",
                    priceCents = 475L,
                    dietaryTags = listOf("Vegan"),
                    calories = 120
                )
            )
        )
    )

    val cuisineCategories = listOf("All", "Pizza", "Ramen", "Tacos", "Mediterranean")

    fun findRestaurant(id: String): Restaurant? = restaurants.firstOrNull { it.id == id }

    /**
     * Generates smooth street-grid waypoints between restaurant and customer so the courier
     * follows realistic neighborhood avenues rather than cutting straight across buildings.
     */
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
