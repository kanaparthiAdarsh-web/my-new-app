package com.example.domain.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

enum class WordCategory(
    val id: String,
    val displayName: String,
    val words: List<String>
) {
    ANIMALS(
        id = "animals",
        displayName = "Animals",
        words = listOf(
            "ELEPHANT", "GIRAFFE", "CHEETAH", "DOLPHIN", "KANGAROO", 
            "TIGER", "LION", "PENGUIN", "SQUIRREL", "OCTOPUS", 
            "KOALA", "MONKEY", "RABBIT", "HAMSTER", "LEOPARD", 
            "FLAMINGO", "PEACOCK", "EAGLE", "PANTHER", "BUFFALO", "ZEBRA"
        )
    ),
    FOOD(
        id = "food",
        displayName = "Food",
        words = listOf(
            "PIZZA", "BURGER", "SPAGHETTI", "SUSHI", "TACO", 
            "SALAD", "WAFFLE", "PANCAKE", "LASAGNA", "SANDWICH", 
            "CHOCOLATE", "ICECREAM", "CHEESE", "CHERRY", "BANANA", 
            "APPLE", "STRAWBERRY", "BROCCOLI", "AVOCADO", "POTATO", "TOMATO"
        )
    ),
    COUNTRIES(
        id = "countries",
        displayName = "Countries",
        words = listOf(
            "AMERICA", "CANADA", "BRAZIL", "FRANCE", "GERMANY", 
            "ITALY", "JAPAN", "CHINA", "AUSTRALIA", "EGYPT", 
            "INDIA", "MEXICO", "SPAIN", "RUSSIA", "ENGLAND", 
            "SWEDEN", "SWITZERLAND", "ARGENTINA", "NORWAY", "THAILAND", "GREECE"
        )
    ),
    SPORTS(
        id = "sports",
        displayName = "Sports",
        words = listOf(
            "FOOTBALL", "BASKETBALL", "TENNIS", "BASEBALL", "CRICKET", 
            "VOLLEYBALL", "RUGBY", "SOCCER", "HOCKEY", "BADMINTON", 
            "GOLF", "BOXING", "SWIMMING", "RUNNING", "CYCLING", 
            "SKIING", "SKATEBOARD", "SURFING", "ATHLETICS", "WRESTLING"
        )
    ),
    TECHNOLOGY(
        id = "technology",
        displayName = "Technology",
        words = listOf(
            "COMPUTER", "SOFTWARE", "HARDWARE", "TELEPHONE", "KEYBOARD", 
            "MONITOR", "PROCESSOR", "ALGORITHM", "ROBOTICS", "SATELLITE", 
            "DATABASE", "MOBILE", "BATTERY", "NETWORK", "GRAPHICS", 
            "HEADPHONES", "INTERNET", "SECURITY", "ROUTER", "WIRELESS", "LAPTOP"
        )
    ),
    NATURE(
        id = "nature",
        displayName = "Nature",
        words = listOf(
            "FOREST", "MOUNTAIN", "RIVER", "OCEAN", "DESERT", 
            "VALLEY", "VOLCANO", "WATERFALL", "JUNGLE", "CANYON", 
            "GLACIER", "MEADOW", "ISLAND", "CAVERN", "SPRING", 
            "STREAM", "GARDEN", "HORIZON", "SUNRISE", "RAINBOW", "WINDSTORM"
        )
    ),
    SPACE(
        id = "space",
        displayName = "Space",
        words = listOf(
            "GALAXY", "PLANET", "UNIVERSE", "NEBULA", "ASTEROID", 
            "METEOR", "COMET", "ECLIPSE", "SPACESUIT", "SPACESHIP", 
            "GRAVITY", "ORBIT", "JUPITER", "SATURN", "MARS", 
            "VENUS", "NEPTUNE", "URANUS", "MERCURY", "PLUTO", "ASTRONAUT"
        )
    ),
    SCHOOL(
        id = "school",
        displayName = "School",
        words = listOf(
            "TEACHER", "STUDENT", "CLASSROOM", "BLACKBOARD", "TEXTBOOK", 
            "NOTEBOOK", "BACKPACK", "PENCIL", "ERASER", "SUBJECT", 
            "SCIENCE", "HISTORY", "ENGLISH", "ACADEMICS", "CALCULATOR", 
            "GEOGRAPHY", "EXAMS", "RECESSTIME", "LIBRARY", "HOMEWORK"
        )
    ),
    TRAVEL(
        id = "travel",
        displayName = "Travel",
        words = listOf(
            "JOURNEY", "ADVENTURE", "VACATION", "PASSENGER", "PASSPORT", 
            "AIRPLANE", "AIRPORT", "RAILWAY", "CAMPING", "HIGHWAY", 
            "COMPASS", "LUGGAGE", "CRUISE", "TICKETS", "TOURIST", 
            "HOTEL", "SOUVENIR", "FLIGHT", "ROADTRIP", "MAPBOOK"
        )
    ),
    MOVIES(
        id = "movies",
        displayName = "Movies",
        words = listOf(
            "CINEMA", "DIRECTOR", "PRODUCER", "ACTRESS", "ACTOR", 
            "SCREENPLAY", "CAMERAMAN", "THEATRE", "POPCORN", "HOLLYWOOD", 
            "COMEDY", "THRILLER", "ACTION", "ROMANCE", "DOCUMENTARY", 
            "FANTASY", "HORROR", "CARTOON", "SCREENING", "OSCARS"
        )
    ),
    MUSIC(
        id = "music",
        displayName = "Music",
        words = listOf(
            "GUITAR", "PIANO", "DRUMS", "VIOLIN", "TRUMPET", 
            "FLUTE", "SAXOPHONE", "CONCERT", "MELODY", "RHYTHM", 
            "CHORUS", "SINGER", "PLAYLIST", "HARMONY", "OPERA", 
            "SYMPHONY", "COMPOSER", "GUITARIST", "REHEARSAL", "ACOUSTIC"
        )
    ),
    FESTIVALS(
        id = "festivals",
        displayName = "Festivals",
        words = listOf(
            "CHRISTMAS", "HALLOWEEN", "CARNIVAL", "FESTIVAL", "HARVEST", 
            "EASTER", "THANKSGIVING", "DIWALI", "RAMADAN", "HANUKKAH", 
            "NEWYEAR", "BONFIRE", "LANTERN", "FIREWORKS", "PARADE", 
            "FEASTING", "DECORATION", "REUNION", "JUBILEE", "CELEBRATION"
        )
    );

    val icon: ImageVector
        get() = when (this) {
            ANIMALS -> Icons.Default.Pets
            FOOD -> Icons.Default.Restaurant
            COUNTRIES -> Icons.Default.Public
            SPORTS -> Icons.Default.SportsBasketball
            TECHNOLOGY -> Icons.Default.Computer
            NATURE -> Icons.Default.Forest
            SPACE -> Icons.Default.RocketLaunch
            SCHOOL -> Icons.Default.School
            TRAVEL -> Icons.Default.Map
            MOVIES -> Icons.Default.Movie
            MUSIC -> Icons.Default.MusicNote
            FESTIVALS -> Icons.Default.Celebration
        }

    companion object {
        fun fromId(id: String): WordCategory {
            return entries.find { it.id == id } ?: ANIMALS
        }
    }
}
