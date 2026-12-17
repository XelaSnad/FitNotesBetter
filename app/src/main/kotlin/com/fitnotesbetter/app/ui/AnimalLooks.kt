package com.fitnotesbetter.app.ui

import androidx.compose.ui.graphics.Color

/** Body plan. Each plan has its own drawing routine in AnimalArt.kt. */
enum class Plan { QUAD, APE, BIRD, PENGUIN, FISH, WHALE, SEAL, TURTLE, CROC, CHAMELEON, FROG, KANGAROO }
enum class Pat { NONE, STRIPES, SPOTS, ROSETTES, PATCHES, BANDS, MASK, BACKSTRIPE, HEADSTRIPE, SHOULDER }
enum class Ear { POINT, LONG, ROUND, BIG, FLOP, NONE }
enum class Horn { NONE, STRAIGHT, CURVED, ANTLER, MOOSE, RHINO, OSSICONE, BULL }
enum class Tail { THIN, BUSHY, UPRIGHT, SHORT, RAT, CURL, NONE, TUFT }
enum class Beak { NORMAL, HOOK, FLAT, POUCH, HUGE, LONG_THIN }

/** Everything the drawing routines need to know about one species. All art is original vector drawing. */
data class Look(
    val plan: Plan,
    val body: Color,
    val belly: Color? = null,
    val accent: Color = Color(0xFF3B2F2F),
    val pat: Pat = Pat.NONE,
    val head: Color? = null,
    val muzzle: Color? = null,
    val legsColor: Color? = null,
    val legs: Float = 1f,
    val bulk: Float = 1f,
    val length: Float = 1f,
    val neck: Float = 0f,
    val headSize: Float = 1f,
    val snout: Float = 0.5f,
    val ear: Ear = Ear.POINT,
    val earSize: Float = 1f,
    val horn: Horn = Horn.NONE,
    val hornColor: Color = Color(0xFFEFE6D0),
    val mane: Color? = null,
    val tail: Tail = Tail.THIN,
    val tailTip: Color? = null,
    val hump: Int = 0, // 1 camel, 2 bison, 3 moose; whales and sharks: dorsal fin size
    val trunk: Boolean = false,
    val tusks: Boolean = false,
    val wool: Boolean = false,
    val spikes: Boolean = false,
    val beard: Boolean = false,
    val eyePatch: Boolean = false,
    val flatSnout: Boolean = false,
    val hooves: Boolean = false,
    val legW: Float = 1f,
    val ringTail: Boolean = false,
    val beak: Beak = Beak.NORMAL,
    val beakColor: Color = Color(0xFFF5A623),
    val crest: Color? = null,
    val comb: Boolean = false,
    val extra: Color? = null,
)

private fun c(hex: Long) = Color(hex)

private val gray = c(0xFF8E9AA6)
private val brown = c(0xFF8B5E3C)
private val tan = c(0xFFC9A26B)
private val cream = c(0xFFF2E6CC)
private val black = c(0xFF2B2B30)
private val white = c(0xFFF7F7F2)
private val orange = c(0xFFD9832F)
private val pink = c(0xFFF2A9B8)

private fun quad(body: Color, f: Look.() -> Look = { this }) = Look(Plan.QUAD, body).f()

private val looks: Map<String, Look> = mapOf(
    // Small and medium mammals
    "chameleon" to Look(Plan.CHAMELEON, c(0xFF6BBF59), belly = c(0xFFB5E08C), accent = c(0xFFE8B84A), pat = Pat.STRIPES),
    "flamingo" to Look(Plan.BIRD, c(0xFFF28FA6), belly = c(0xFFF7B0C0), accent = c(0xFFD9607E), beak = Beak.HOOK, beakColor = c(0xFF3A3036), legs = 1.35f, neck = 0.95f, bulk = 0.85f, tail = Tail.THIN, head = c(0xFFF28FA6), extra = c(0xFFE8788F)),
    "raccoon" to Look(Plan.QUAD, c(0xFF8D8F93), belly = c(0xFFC9CBCE), accent = black, pat = Pat.MASK, ear = Ear.ROUND, snout = 0.55f, tail = Tail.BUSHY, ringTail = true, tailTip = black, legs = 0.6f, bulk = 0.85f, muzzle = c(0xFFE6E6E6), headSize = 0.95f),
    "corgi" to Look(Plan.QUAD, c(0xFFD9923F), belly = white, muzzle = cream, ear = Ear.POINT, earSize = 1.4f, legs = 0.4f, bulk = 0.95f, length = 1.05f, tail = Tail.SHORT, snout = 0.6f, legW = 1.1f),
    "fox" to Look(Plan.QUAD, c(0xFFE0702B), belly = white, muzzle = white, legsColor = c(0xFF3A2A25), ear = Ear.POINT, earSize = 1.3f, snout = 0.85f, tail = Tail.BUSHY, tailTip = white, legs = 0.85f, bulk = 0.75f),
    "monkey" to Look(Plan.APE, c(0xFF9C6B3F), muzzle = c(0xFFEBC9A0), tail = Tail.THIN, ear = Ear.ROUND, bulk = 0.7f),
    "siberian husky" to Look(Plan.QUAD, c(0xFF7D8590), belly = white, muzzle = white, ear = Ear.POINT, snout = 0.65f, tail = Tail.UPRIGHT, tailTip = c(0xFF7D8590), legs = 0.85f, bulk = 0.85f, pat = Pat.MASK, accent = c(0xFF4B525A)),
    "penguin" to Look(Plan.PENGUIN, black, belly = white, beakColor = orange),
    "golden retriever" to Look(Plan.QUAD, c(0xFFD9A441), belly = c(0xFFEBC987), ear = Ear.FLOP, snout = 0.7f, tail = Tail.TUFT, mane = c(0xFFE4B95B), legs = 0.85f, bulk = 0.9f),
    "alpaca" to Look(Plan.QUAD, c(0xFFE7D6BC), head = c(0xFFD9C3A0), muzzle = c(0xFFD9C3A0), wool = true, neck = 0.45f, legs = 1.0f, ear = Ear.LONG, earSize = 0.55f, tail = Tail.SHORT, bulk = 0.85f, headSize = 0.8f, snout = 0.35f),
    "panda" to Look(Plan.QUAD, white, head = white, legsColor = black, pat = Pat.SHOULDER, accent = black, ear = Ear.ROUND, eyePatch = true, tail = Tail.SHORT, legs = 0.5f, bulk = 1.2f, headSize = 1.1f, snout = 0.3f, tailTip = white),
    "rhino" to Look(Plan.QUAD, c(0xFF8C8F97), horn = Horn.RHINO, ear = Ear.ROUND, earSize = 0.7f, legs = 0.55f, bulk = 1.25f, headSize = 1.2f, snout = 0.8f, tail = Tail.THIN, legW = 1.5f),
    "lion" to Look(Plan.QUAD, c(0xFFD9A441), belly = c(0xFFEBC987), mane = c(0xFF8A4B1F), ear = Ear.ROUND, snout = 0.45f, tail = Tail.TUFT, tailTip = c(0xFF5C3213), legs = 0.8f, bulk = 1.0f, headSize = 1.0f, muzzle = c(0xFFEBC987)),
    "crocodile" to Look(Plan.CROC, c(0xFF55803F), belly = c(0xFFC8D29A), accent = c(0xFF35572B)),
    "northern giraffe" to Look(Plan.QUAD, c(0xFFE8B64A), pat = Pat.PATCHES, accent = c(0xFF9A5B24), neck = 0.62f, legs = 1.4f, bulk = 0.68f, horn = Horn.OSSICONE, ear = Ear.POINT, earSize = 0.7f, snout = 0.45f, headSize = 0.75f, tail = Tail.TUFT, tailTip = c(0xFF5A3A1A), mane = c(0xFF9A5B24), legW = 0.8f, length = 0.9f),
    "narwhal" to Look(Plan.WHALE, c(0xFF8A99A6), belly = c(0xFFE4E8EA), accent = c(0xFF5D6B78), pat = Pat.SPOTS, tusks = true, bulk = 0.8f, hump = 0),
    "walrus" to Look(Plan.SEAL, c(0xFF9C6E55), muzzle = c(0xFFD7B89C), tusks = true, bulk = 1.25f, beard = true),
    "elephant" to Look(Plan.QUAD, c(0xFF8C939C), ear = Ear.BIG, trunk = true, tusks = true, legs = 0.55f, bulk = 1.35f, headSize = 1.3f, legW = 1.7f, tail = Tail.THIN, length = 1.0f),
    "king kong" to Look(Plan.APE, c(0xFF2B2A2F), muzzle = c(0xFF5B4A44), bulk = 1.3f, extra = c(0xFF4A4950)),
    "humpback whale" to Look(Plan.WHALE, c(0xFF3C4A5A), belly = c(0xFFD4DBE2), accent = white, legs = 1.6f, hump = 1, spikes = true),
    "killer whale" to Look(Plan.WHALE, black, belly = white, accent = white, pat = Pat.PATCHES, hump = 3, legs = 1.1f, bulk = 0.85f),
    "blue whale" to Look(Plan.WHALE, c(0xFF5F86A8), belly = c(0xFFA9C4DA), pat = Pat.SPOTS, accent = c(0xFF86A5C0), hump = 0, legs = 0.8f, bulk = 0.95f),

    // Birds
    "toucan" to Look(Plan.BIRD, black, belly = white, beak = Beak.HUGE, beakColor = c(0xFFF2A21C), accent = black, head = black, legs = 0.35f, neck = 0.1f, tail = Tail.THIN, extra = c(0xFFF2D35C)),
    "llama" to Look(Plan.QUAD, c(0xFFEADCC4), head = c(0xFFD2B48C), muzzle = c(0xFFD2B48C), wool = true, neck = 0.6f, legs = 1.15f, ear = Ear.LONG, earSize = 0.9f, tail = Tail.SHORT, bulk = 0.85f, headSize = 0.8f, snout = 0.4f, legW = 0.85f),
    "kangaroo" to Look(Plan.KANGAROO, c(0xFFB9744A), belly = c(0xFFE8C9A4)),
    "wolf" to Look(Plan.QUAD, c(0xFF7B7F84), belly = c(0xFFC8C9C6), muzzle = c(0xFFC8C9C6), ear = Ear.POINT, snout = 0.85f, tail = Tail.BUSHY, tailTip = black, legs = 1.0f, bulk = 0.85f, mane = c(0xFF666A70)),
    "rooster" to Look(Plan.BIRD, c(0xFFC0542B), belly = c(0xFF8E3B1E), accent = c(0xFF2F7D5B), comb = true, tail = Tail.TUFT, legs = 0.4f, neck = 0.3f, beak = Beak.NORMAL, beakColor = c(0xFFF2C14B), extra = c(0xFFE0A02F)),
    "umbrella cockatoo" to Look(Plan.BIRD, white, belly = white, accent = c(0xFFE8E8DF), crest = c(0xFFF2E3A0), beak = Beak.HOOK, beakColor = black, legs = 0.35f, neck = 0.15f, tail = Tail.THIN),
    "albatross" to Look(Plan.BIRD, white, belly = white, accent = c(0xFF4A4F57), beak = Beak.HOOK, beakColor = c(0xFFF0B8A0), legs = 0.3f, neck = 0.1f, bulk = 1.1f, tail = Tail.THIN, extra = c(0xFF4A4F57)),
    "ostrich" to Look(Plan.BIRD, black, belly = black, accent = white, head = c(0xFFF0C9B8), beak = Beak.NORMAL, beakColor = c(0xFFE8C09A), legs = 1.5f, neck = 1.0f, bulk = 1.15f, tail = Tail.TUFT, extra = c(0xFFF0C9B8)),
    "cow" to Look(Plan.QUAD, white, pat = Pat.PATCHES, accent = black, horn = Horn.CURVED, ear = Ear.FLOP, earSize = 0.8f, muzzle = pink, tail = Tail.TUFT, tailTip = black, legs = 0.8f, bulk = 1.1f, hooves = true, snout = 0.5f),
    "sheep" to Look(Plan.QUAD, c(0xFFF2EFE6), head = c(0xFF3A3532), muzzle = c(0xFF3A3532), wool = true, legsColor = c(0xFF3A3532), ear = Ear.FLOP, earSize = 0.7f, legs = 0.65f, bulk = 0.95f, tail = Tail.SHORT, snout = 0.35f, headSize = 0.8f),
    "camel" to Look(Plan.QUAD, c(0xFFC9A068), hump = 1, neck = 0.45f, legs = 1.25f, bulk = 0.9f, ear = Ear.ROUND, earSize = 0.5f, snout = 0.5f, headSize = 0.8f, tail = Tail.TUFT, legW = 0.85f, hooves = true),
    "goat" to Look(Plan.QUAD, c(0xFFEDE6D6), horn = Horn.CURVED, beard = true, ear = Ear.LONG, earSize = 0.55f, legs = 0.8f, bulk = 0.85f, tail = Tail.SHORT, snout = 0.4f, headSize = 0.85f, hooves = true, mane = c(0xFFD9CFB8)),
    "horse" to Look(Plan.QUAD, c(0xFF8A5A3A), mane = black, neck = 0.3f, legs = 1.3f, bulk = 0.9f, ear = Ear.POINT, earSize = 0.8f, snout = 0.85f, headSize = 0.9f, tail = Tail.TUFT, tailTip = black, hooves = true, legW = 0.85f, legsColor = c(0xFF6E4630)),
    "squirrel" to Look(Plan.QUAD, c(0xFFB87A4B), belly = cream, ear = Ear.POINT, earSize = 0.7f, tail = Tail.UPRIGHT, tailTip = c(0xFFD1A074), legs = 0.5f, bulk = 0.65f, length = 0.75f, headSize = 0.9f, snout = 0.35f),
    "hummingbird" to Look(Plan.BIRD, c(0xFF2FA382), belly = c(0xFFE8F2EC), accent = c(0xFF1C6E58), beak = Beak.LONG_THIN, beakColor = black, legs = 0.15f, neck = 0.0f, bulk = 0.7f, extra = c(0xFFD6263B), head = c(0xFF2FA382)),
    "mouse" to Look(Plan.QUAD, c(0xFFA7A29A), belly = c(0xFFD8D4CC), ear = Ear.ROUND, earSize = 1.5f, tail = Tail.RAT, legs = 0.25f, bulk = 0.45f, length = 0.75f, headSize = 0.8f, snout = 0.6f, extra = pink),
    "goldfish" to Look(Plan.FISH, c(0xFFF28C1E), belly = c(0xFFFFC36B), bulk = 1.25f, hump = 1, legs = 1.5f),
    "hamster" to Look(Plan.QUAD, c(0xFFD9A86C), belly = white, ear = Ear.ROUND, earSize = 0.8f, tail = Tail.NONE, legs = 0.2f, bulk = 0.6f, length = 0.7f, headSize = 1.0f, snout = 0.3f, pat = Pat.BACKSTRIPE, accent = c(0xFF9A6A38)),
    "rat" to Look(Plan.QUAD, c(0xFF7A6A5C), belly = c(0xFFB5A99B), ear = Ear.ROUND, earSize = 1.2f, tail = Tail.RAT, legs = 0.3f, bulk = 0.5f, length = 0.85f, snout = 0.75f, headSize = 0.8f),
    "crow" to Look(Plan.BIRD, black, belly = c(0xFF3A3A42), beak = Beak.NORMAL, beakColor = black, legs = 0.55f, neck = 0.15f, tail = Tail.THIN),
    "bullfrog" to Look(Plan.FROG, c(0xFF6B9A3A), belly = c(0xFFD7E3A4), accent = c(0xFF3F5E22)),
    "pigeon" to Look(Plan.BIRD, c(0xFF8E98A6), belly = c(0xFFA9B2BD), accent = c(0xFF5D6673), beak = Beak.NORMAL, beakColor = c(0xFF5D6673), legs = 0.4f, neck = 0.1f, bulk = 0.8f, extra = c(0xFF2FA382)),
    "meerkat" to Look(Plan.QUAD, c(0xFFC9A57A), belly = c(0xFFE6D2B5), legsColor = c(0xFF8A6A42), pat = Pat.BANDS, accent = c(0xFF8A6A42), ear = Ear.ROUND, earSize = 0.5f, eyePatch = true, tail = Tail.THIN, legs = 0.7f, bulk = 0.55f, neck = 0.25f, headSize = 0.8f, snout = 0.55f),
    "hedgehog" to Look(Plan.QUAD, c(0xFF6F5B4A), spikes = true, muzzle = c(0xFFE0C9AA), head = c(0xFFE0C9AA), ear = Ear.ROUND, earSize = 0.5f, legs = 0.2f, bulk = 0.75f, tail = Tail.NONE, snout = 0.8f, headSize = 0.8f),
    "guinea pig" to Look(Plan.QUAD, c(0xFFD2A06A), pat = Pat.PATCHES, accent = white, ear = Ear.FLOP, earSize = 0.5f, tail = Tail.NONE, legs = 0.2f, bulk = 0.7f, length = 0.8f, snout = 0.3f, headSize = 1.0f, belly = cream),
    "parrot" to Look(Plan.BIRD, c(0xFFD62F2F), belly = c(0xFFD62F2F), accent = c(0xFF2B6BD6), beak = Beak.HOOK, beakColor = c(0xFFF1E3C4), legs = 0.35f, neck = 0.15f, tail = Tail.TUFT, extra = c(0xFFF2C21C)),
    "rabbit" to Look(Plan.QUAD, c(0xFFBFB6A8), belly = white, ear = Ear.LONG, earSize = 1.6f, tail = Tail.SHORT, tailTip = white, legs = 0.4f, bulk = 0.65f, snout = 0.3f, headSize = 0.9f),
    "chicken" to Look(Plan.BIRD, white, belly = white, accent = c(0xFFE8E4D8), comb = true, legs = 0.4f, neck = 0.2f, tail = Tail.THIN, beakColor = c(0xFFF2C14B)),
    "heron" to Look(Plan.BIRD, c(0xFF8C9BAE), belly = c(0xFFD8DEE6), accent = c(0xFF5C6B80), beak = Beak.LONG_THIN, beakColor = c(0xFFE8B83C), legs = 1.4f, neck = 0.9f, tail = Tail.THIN, head = white, bulk = 0.8f),
    "kiwi" to Look(Plan.BIRD, c(0xFF8A6A48), belly = c(0xFF8A6A48), accent = c(0xFF6E5236), beak = Beak.LONG_THIN, beakColor = c(0xFFE0C79A), legs = 0.3f, neck = 0.0f, bulk = 1.1f, tail = Tail.NONE),
    "chihuahua" to Look(Plan.QUAD, c(0xFFD9B27C), belly = cream, muzzle = cream, ear = Ear.POINT, earSize = 1.9f, snout = 0.3f, headSize = 1.2f, tail = Tail.THIN, legs = 0.55f, bulk = 0.55f, legW = 0.7f),
    "duck" to Look(Plan.BIRD, c(0xFF8A7A5A), belly = c(0xFFCFC4A6), head = c(0xFF1F7A4F), accent = c(0xFF5E5238), beak = Beak.FLAT, beakColor = c(0xFFF2C21C), legs = 0.3f, neck = 0.2f, tail = Tail.THIN, extra = white),
    "opossum" to Look(Plan.QUAD, c(0xFF9B9A96), belly = c(0xFFD7D4CC), head = white, muzzle = c(0xFFF1D6D6), ear = Ear.ROUND, earSize = 0.9f, tail = Tail.RAT, legs = 0.4f, bulk = 0.7f, snout = 0.9f, extra = pink, headSize = 0.85f),
    "atlantic salmon" to Look(Plan.FISH, c(0xFF8FA5B8), belly = c(0xFFE8D3CF), pat = Pat.SPOTS, accent = c(0xFF3C4A5A), hump = 1, bulk = 0.9f, legs = 1.0f),
    "skunk" to Look(Plan.QUAD, black, pat = Pat.BACKSTRIPE, accent = white, ear = Ear.ROUND, earSize = 0.6f, tail = Tail.BUSHY, tailTip = white, legs = 0.35f, bulk = 0.7f, snout = 0.5f, headSize = 0.8f),
    "armadillo" to Look(Plan.QUAD, c(0xFFA89484), belly = c(0xFFD7C8B8), pat = Pat.BANDS, accent = c(0xFF6E5E50), ear = Ear.POINT, earSize = 0.8f, tail = Tail.THIN, legs = 0.3f, bulk = 0.85f, snout = 0.95f, headSize = 0.75f),
    "bald eagle" to Look(Plan.BIRD, c(0xFF4A3426), belly = c(0xFF5A4030), head = white, beak = Beak.HOOK, beakColor = c(0xFFF2C21C), legs = 0.5f, neck = 0.15f, bulk = 1.15f, tail = Tail.THIN, extra = white),
    "cat" to Look(Plan.QUAD, c(0xFFC48A52), belly = cream, pat = Pat.STRIPES, accent = c(0xFF8A5A2C), ear = Ear.POINT, earSize = 1.0f, snout = 0.3f, tail = Tail.TUFT, legs = 0.6f, bulk = 0.7f, headSize = 0.95f),
    "sloth" to Look(Plan.QUAD, c(0xFFA89476), belly = c(0xFFC8B896), head = c(0xFFD7C9A8), pat = Pat.MASK, accent = c(0xFF5E4E38), ear = Ear.NONE, tail = Tail.NONE, legs = 0.55f, bulk = 0.95f, snout = 0.25f, headSize = 1.0f, extra = c(0xFFE8E0C8)),
    "goose" to Look(Plan.BIRD, c(0xFFE8E4DA), belly = white, accent = c(0xFFB7B09E), beak = Beak.FLAT, beakColor = c(0xFFF28C28), legs = 0.45f, neck = 0.5f, bulk = 1.05f, tail = Tail.THIN, head = white),
    "pelican" to Look(Plan.BIRD, white, belly = white, accent = c(0xFFD2CFC4), beak = Beak.POUCH, beakColor = c(0xFFF2B34C), legs = 0.35f, neck = 0.3f, bulk = 1.1f, tail = Tail.THIN, extra = c(0xFFD9A441)),
    "porcupine" to Look(Plan.QUAD, c(0xFF4C3F36), spikes = true, head = c(0xFF6B5A4C), ear = Ear.ROUND, earSize = 0.5f, legs = 0.3f, bulk = 0.95f, length = 1.05f, tail = Tail.NONE, snout = 0.45f, headSize = 0.8f, accent = white),
    "macaque" to Look(Plan.APE, c(0xFF9A8268), muzzle = c(0xFFEBC9A0), tail = Tail.SHORT, bulk = 0.85f, ear = Ear.ROUND),
    "vulture" to Look(Plan.BIRD, c(0xFF3A3028), belly = c(0xFF4A3E34), head = c(0xFFD9A6A0), beak = Beak.HOOK, beakColor = c(0xFFD8CFC0), legs = 0.5f, neck = 0.3f, bulk = 1.1f, tail = Tail.THIN, extra = c(0xFFE8E0D0)),
    "turkey" to Look(Plan.BIRD, c(0xFF7A4A2C), belly = c(0xFF5A3822), accent = c(0xFFC9803C), head = c(0xFF5B8FC6), beak = Beak.NORMAL, beakColor = c(0xFFE8D6A0), legs = 0.6f, neck = 0.35f, bulk = 1.2f, tail = Tail.TUFT, comb = true, extra = c(0xFFC9803C)),
    "badger" to Look(Plan.QUAD, c(0xFF7C7F85), belly = c(0xFF4A4C50), pat = Pat.HEADSTRIPE, accent = white, ear = Ear.ROUND, earSize = 0.5f, legsColor = c(0xFF2F3034), tail = Tail.SHORT, legs = 0.3f, bulk = 0.95f, snout = 0.7f, headSize = 0.9f, head = c(0xFF2F3034)),
    "dog" to Look(Plan.QUAD, c(0xFFB88A5C), belly = cream, muzzle = c(0xFFD9BC92), ear = Ear.FLOP, snout = 0.65f, tail = Tail.THIN, legs = 0.85f, bulk = 0.85f),
    "rhea" to Look(Plan.BIRD, c(0xFF9A8C7A), belly = c(0xFFB5A890), accent = c(0xFF7A6E5E), beak = Beak.NORMAL, beakColor = c(0xFF7A6E5E), legs = 1.15f, neck = 0.8f, bulk = 1.0f, tail = Tail.NONE, head = c(0xFF8A7C6A)),
    "gazelle" to Look(Plan.QUAD, c(0xFFD2A06A), belly = white, pat = Pat.BANDS, accent = c(0xFF5A3A1E), horn = Horn.CURVED, ear = Ear.LONG, earSize = 0.7f, neck = 0.25f, legs = 1.25f, bulk = 0.7f, snout = 0.55f, headSize = 0.8f, tail = Tail.SHORT, tailTip = black, legW = 0.7f, hooves = true),
    "sea otter" to Look(Plan.SEAL, c(0xFF6B4A33), head = c(0xFFD8C2A4), muzzle = c(0xFFE8D6BC), bulk = 0.7f, ear = Ear.ROUND, tail = Tail.THIN),
    "emu" to Look(Plan.BIRD, c(0xFF7A6A5A), belly = c(0xFF8C7C6A), accent = c(0xFF5E5042), beak = Beak.NORMAL, beakColor = c(0xFF5E5042), legs = 1.3f, neck = 0.8f, bulk = 1.05f, tail = Tail.NONE, head = c(0xFF5B7C9A)),
    "impala" to Look(Plan.QUAD, c(0xFFC98A50), belly = white, horn = Horn.CURVED, ear = Ear.LONG, earSize = 0.7f, neck = 0.25f, legs = 1.2f, bulk = 0.75f, snout = 0.5f, headSize = 0.8f, tail = Tail.SHORT, tailTip = black, legW = 0.75f, hooves = true, pat = Pat.BACKSTRIPE, accent = black),
    "orangutan" to Look(Plan.APE, c(0xFFC8662B), muzzle = c(0xFFD9A074), bulk = 0.95f, extra = c(0xFFA84E1D), ear = Ear.NONE),
    "leopard" to Look(Plan.QUAD, c(0xFFE0B25A), belly = cream, pat = Pat.ROSETTES, accent = c(0xFF3B2F2F), ear = Ear.ROUND, earSize = 0.8f, snout = 0.4f, tail = Tail.TUFT, legs = 0.6f, bulk = 0.8f, headSize = 0.95f, length = 1.05f),
    "cheetah" to Look(Plan.QUAD, c(0xFFE8BE6A), belly = cream, pat = Pat.SPOTS, accent = c(0xFF3B2F2F), ear = Ear.ROUND, earSize = 0.6f, snout = 0.3f, tail = Tail.TUFT, legs = 1.1f, bulk = 0.62f, headSize = 0.75f, legW = 0.75f, length = 1.05f),
    "chimpanzee" to Look(Plan.APE, c(0xFF2F2A28), muzzle = c(0xFFD9B49A), ear = Ear.BIG, bulk = 0.95f),
    "great dane" to Look(Plan.QUAD, c(0xFFB89A7A), belly = c(0xFFD9C3A0), muzzle = c(0xFF3A3532), ear = Ear.FLOP, earSize = 0.9f, snout = 0.85f, tail = Tail.THIN, legs = 1.35f, bulk = 0.85f, headSize = 1.05f, legW = 0.85f),
    "jaguar" to Look(Plan.QUAD, c(0xFFD9A441), belly = cream, pat = Pat.ROSETTES, accent = c(0xFF2B2B30), ear = Ear.ROUND, earSize = 0.8f, snout = 0.4f, tail = Tail.TUFT, legs = 0.5f, bulk = 0.95f, headSize = 1.05f, legW = 1.15f),
    "seal (harbour)" to Look(Plan.SEAL, c(0xFF9AA3AD), belly = c(0xFFD6DBE0), pat = Pat.SPOTS, accent = c(0xFF4A5560), bulk = 0.9f),
    "black bear" to Look(Plan.QUAD, c(0xFF2F2A28), muzzle = c(0xFFB58C63), ear = Ear.ROUND, earSize = 0.9f, snout = 0.5f, tail = Tail.SHORT, legs = 0.55f, bulk = 1.15f, headSize = 1.0f, legW = 1.3f),
    "gorilla" to Look(Plan.APE, c(0xFF3A383D), muzzle = c(0xFF1F1E22), bulk = 1.2f, extra = c(0xFF8D8F96), ear = Ear.ROUND),
    "reindeer" to Look(Plan.QUAD, c(0xFF9A7B5C), belly = white, mane = white, horn = Horn.ANTLER, ear = Ear.POINT, earSize = 0.8f, neck = 0.25f, legs = 0.95f, bulk = 0.85f, snout = 0.55f, headSize = 0.85f, tail = Tail.SHORT, hooves = true, muzzle = c(0xFF5C4630)),
    "pig" to Look(Plan.QUAD, pink, belly = c(0xFFF7C5CF), ear = Ear.FLOP, earSize = 0.8f, flatSnout = true, tail = Tail.CURL, legs = 0.4f, bulk = 1.1f, headSize = 1.0f, hooves = true, muzzle = c(0xFFE88BA0)),
    "green sea turtle" to Look(Plan.TURTLE, c(0xFF6B7A3A), belly = c(0xFFD9D18A), head = c(0xFF8C9A52), accent = c(0xFF4C5A24)),
    "dolphin" to Look(Plan.WHALE, c(0xFF6B8CA8), belly = c(0xFFE6EEF3), snout = 0.8f, hump = 1, legs = 0.8f, bulk = 0.62f),
    "sea lion" to Look(Plan.SEAL, c(0xFF8A5E40), ear = Ear.POINT, bulk = 1.0f, extra = c(0xFFB58C63), neck = 0.4f),
    "tiger" to Look(Plan.QUAD, c(0xFFE08A2E), belly = white, pat = Pat.STRIPES, accent = c(0xFF2B2B30), ear = Ear.ROUND, snout = 0.4f, tail = Tail.TUFT, legs = 0.6f, bulk = 1.0f, headSize = 1.05f, muzzle = white, length = 1.05f),
    "donkey" to Look(Plan.QUAD, c(0xFF8E8E90), belly = c(0xFFD6D2C6), muzzle = c(0xFFD6D2C6), ear = Ear.LONG, earSize = 1.5f, mane = c(0xFF5E5E62), legs = 0.9f, bulk = 0.85f, snout = 0.7f, headSize = 0.95f, tail = Tail.TUFT, tailTip = c(0xFF5E5E62), hooves = true),
    "wildebeest" to Look(Plan.QUAD, c(0xFF6E7078), mane = c(0xFF2F2F34), beard = true, horn = Horn.CURVED, hornColor = c(0xFF3A3A3F), ear = Ear.POINT, earSize = 0.8f, neck = 0.1f, legs = 1.05f, bulk = 0.85f, snout = 0.7f, headSize = 1.1f, tail = Tail.TUFT, tailTip = black, hooves = true, hump = 3),
    "bluefin tuna" to Look(Plan.FISH, c(0xFF2F4A7A), belly = c(0xFFD9E2EA), accent = c(0xFFF2C21C), bulk = 0.85f, hump = 1, legs = 1.4f),
    "zebra" to Look(Plan.QUAD, white, pat = Pat.STRIPES, accent = black, mane = black, neck = 0.28f, legs = 1.15f, bulk = 0.9f, ear = Ear.POINT, earSize = 0.8f, snout = 0.8f, headSize = 0.9f, tail = Tail.TUFT, tailTip = black, hooves = true, legW = 0.9f, muzzle = c(0xFF4A4A50)),
    "moose" to Look(Plan.QUAD, c(0xFF5A4332), horn = Horn.MOOSE, ear = Ear.POINT, earSize = 0.9f, neck = 0.15f, legs = 1.35f, bulk = 1.0f, snout = 0.95f, headSize = 1.15f, tail = Tail.SHORT, hump = 3, legsColor = c(0xFFD6C9B0), hooves = true, beard = true, muzzle = c(0xFF7A6048)),
    "polar bear" to Look(Plan.QUAD, c(0xFFF4F1E8), ear = Ear.ROUND, earSize = 0.6f, snout = 0.65f, tail = Tail.SHORT, legs = 0.55f, bulk = 1.1f, length = 1.05f, headSize = 0.85f, legW = 1.3f, muzzle = c(0xFFE6E0D0), legsColor = c(0xFFE0DACB)),
    "white-tailed deer" to Look(Plan.QUAD, c(0xFFB5805A), belly = white, horn = Horn.ANTLER, ear = Ear.POINT, earSize = 1.1f, neck = 0.25f, legs = 1.15f, bulk = 0.75f, snout = 0.6f, headSize = 0.8f, tail = Tail.UPRIGHT, tailTip = white, legW = 0.75f, hooves = true, muzzle = c(0xFFE8D6BC)),
    "bison" to Look(Plan.QUAD, c(0xFF5A3E2B), mane = c(0xFF3B281C), hump = 2, horn = Horn.CURVED, hornColor = c(0xFF2B2B2B), ear = Ear.POINT, earSize = 0.5f, legs = 0.7f, bulk = 1.15f, headSize = 1.15f, snout = 0.55f, tail = Tail.TUFT, tailTip = c(0xFF3B281C), beard = true, legsColor = c(0xFF6A4A33), hooves = true),
    "shark (great white)" to Look(Plan.FISH, c(0xFF6A7C8C), belly = white, hump = 2, snout = 0.9f, bulk = 0.95f, legs = 1.0f, accent = c(0xFF3A464F)),
    "bull" to Look(Plan.QUAD, c(0xFF3B2D27), horn = Horn.BULL, ear = Ear.FLOP, earSize = 0.7f, hump = 3, legs = 0.8f, bulk = 1.3f, headSize = 1.1f, snout = 0.5f, tail = Tail.TUFT, tailTip = black, muzzle = c(0xFF6B5348), hooves = true, ringTail = false),
    "hippopotamus" to Look(Plan.QUAD, c(0xFF8D7A86), belly = c(0xFFC4A8B0), ear = Ear.ROUND, earSize = 0.5f, legs = 0.3f, bulk = 1.5f, headSize = 1.35f, snout = 0.9f, flatSnout = true, tail = Tail.SHORT, legW = 1.5f, tusks = true, muzzle = c(0xFFB8949F)),
)

/** The drawing description for an animal name, or null when there is no species entry. */
fun lookFor(name: String): Look? = looks[name.trim().lowercase()]

/** All species names that have their own drawing. */
fun lookNames(): Set<String> = looks.keys
