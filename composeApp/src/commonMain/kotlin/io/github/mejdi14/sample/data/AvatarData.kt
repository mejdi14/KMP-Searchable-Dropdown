package io.github.mejdi14.sample.data

import kmp_searchable_dropdown.composeapp.generated.resources.Res
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_bottts_beep
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_bottts_bolt
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_bottts_cog
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_bottts_gizmo
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_bottts_pixel
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_bottts_rusty
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_bottts_sparky
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_bottts_widget
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_critters_bean
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_critters_biscuit
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_critters_mochi
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_critters_noodle
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_critters_nugget
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_critters_pepper
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_critters_pickle
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_critters_waffles
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_moods_blissful
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_moods_bored
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_moods_cheeky
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_moods_grumpy
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_moods_happy
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_moods_ouch
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_moods_sad
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_moods_smug
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_pixel_art_aria
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_pixel_art_brom
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_pixel_art_cinder
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_pixel_art_dax
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_pixel_art_elowen
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_pixel_art_fenn
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_pixel_art_gale
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_pixel_art_hollow
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_thumbs_juno
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_thumbs_kiko
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_thumbs_milo
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_thumbs_nia
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_thumbs_ollie
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_thumbs_poppy
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_thumbs_rio
import kmp_searchable_dropdown.composeapp.generated.resources.avatar_thumbs_theo
import org.jetbrains.compose.resources.DrawableResource

data class Pet(val name: String, val avatar: DrawableResource, val quirk: String)
data class Bot(val name: String, val avatar: DrawableResource, val ability: String)
data class Hero(val name: String, val avatar: DrawableResource, val role: String)
data class Foodie(val name: String, val avatar: DrawableResource, val favorite: String)
data class Mood(val name: String, val avatar: DrawableResource, val hint: String)

val pets = listOf(
    Pet("Biscuit", Res.drawable.avatar_critters_biscuit, "Steals socks"),
    Pet("Mochi", Res.drawable.avatar_critters_mochi, "Sleeps 20 hours a day"),
    Pet("Pepper", Res.drawable.avatar_critters_pepper, "Barks at the vacuum"),
    Pet("Waffles", Res.drawable.avatar_critters_waffles, "Always wants a belly rub"),
    Pet("Noodle", Res.drawable.avatar_critters_noodle, "Long, wiggly, unstoppable"),
    Pet("Pickle", Res.drawable.avatar_critters_pickle, "Judges your cooking"),
    Pet("Bean", Res.drawable.avatar_critters_bean, "Tiny but fearless"),
    Pet("Nugget", Res.drawable.avatar_critters_nugget, "Permanently hungry"),
)

val bots = listOf(
    Bot("Beep", Res.drawable.avatar_bottts_beep, "Fetches your coffee"),
    Bot("Sparky", Res.drawable.avatar_bottts_sparky, "Debugs in its sleep"),
    Bot("Gizmo", Res.drawable.avatar_bottts_gizmo, "Waterproof and proud"),
    Bot("Bolt", Res.drawable.avatar_bottts_bolt, "Faster than the wifi"),
    Bot("Widget", Res.drawable.avatar_bottts_widget, "Never forgets a password"),
    Bot("Cog", Res.drawable.avatar_bottts_cog, "Turns anything into a gear"),
    Bot("Rusty", Res.drawable.avatar_bottts_rusty, "Oil connoisseur"),
    Bot("Pixel", Res.drawable.avatar_bottts_pixel, "Paints in eight colours"),
)

val heroes = listOf(
    Hero("Aria", Res.drawable.avatar_pixel_art_aria, "Mage"),
    Hero("Brom", Res.drawable.avatar_pixel_art_brom, "Knight"),
    Hero("Cinder", Res.drawable.avatar_pixel_art_cinder, "Rogue"),
    Hero("Dax", Res.drawable.avatar_pixel_art_dax, "Archer"),
    Hero("Elowen", Res.drawable.avatar_pixel_art_elowen, "Healer"),
    Hero("Fenn", Res.drawable.avatar_pixel_art_fenn, "Bard"),
    Hero("Gale", Res.drawable.avatar_pixel_art_gale, "Druid"),
    Hero("Hollow", Res.drawable.avatar_pixel_art_hollow, "Monk"),
)

val foodies = listOf(
    Foodie("Ollie", Res.drawable.avatar_thumbs_ollie, "Ramen"),
    Foodie("Poppy", Res.drawable.avatar_thumbs_poppy, "Tacos"),
    Foodie("Milo", Res.drawable.avatar_thumbs_milo, "Sushi"),
    Foodie("Juno", Res.drawable.avatar_thumbs_juno, "Pizza"),
    Foodie("Kiko", Res.drawable.avatar_thumbs_kiko, "Dumplings"),
    Foodie("Rio", Res.drawable.avatar_thumbs_rio, "Burgers"),
    Foodie("Nia", Res.drawable.avatar_thumbs_nia, "Falafel"),
    Foodie("Theo", Res.drawable.avatar_thumbs_theo, "Pancakes"),
)

val moods = listOf(
    Mood("Happy", Res.drawable.avatar_moods_happy, "Sunny side up"),
    Mood("Grumpy", Res.drawable.avatar_moods_grumpy, "Do not disturb"),
    Mood("Smug", Res.drawable.avatar_moods_smug, "Told you so"),
    Mood("Sad", Res.drawable.avatar_moods_sad, "Needs a hug"),
    Mood("Bored", Res.drawable.avatar_moods_bored, "Anything but this meeting"),
    Mood("Cheeky", Res.drawable.avatar_moods_cheeky, "Up to something"),
    Mood("Ouch", Res.drawable.avatar_moods_ouch, "Stubbed a toe"),
    Mood("Blissful", Res.drawable.avatar_moods_blissful, "Nothing could go wrong"),
)
