package com.example.config

import androidx.annotation.DrawableRes
import com.example.R

data class MemoryConfigItem(
    val id: String,
    @DrawableRes val defaultDrawableRes: Int,
    val caption: String,
    val initialRotationDeg: Float,
)

/**
 * Centralized content configuration for THE BLOOM ARCHIVE (Floral Edition).
 */
object UniverseConfig {
    const val brandTitle = "THE BLOOM ARCHIVE"
    const val recipientName = "You"
    const val senderName = "Me"

    // Page 01 — Welcome
    const val welcomeTitle = "Welcome to my secret garden."
    const val welcomeSubtitle = "I grew a little bouquet of moments just for you."
    const val welcomeInstruction = "Tap the blossom record to begin."
    const val welcomeButton = "Enter the Garden"

    // Page 02 — Blooming in the Garden
    const val wordSearchTitle = "Blooming in the Garden"
    const val wordSearchSubtitle = "Connect the petals to find 3 words about you."
    const val wordSearchHint = "(Hint: ROSE, CUTE, MANDA)"

    val wordSearchGrid: List<List<Char>> = listOf(
        listOf('R', 'O', 'S', 'E', 'M'),
        listOf('C', 'M', 'A', 'N', 'A'),
        listOf('U', 'A', 'P', 'Q', 'N'),
        listOf('T', 'V', 'W', 'X', 'D'),
        listOf('E', 'B', 'D', 'F', 'A'),
    )

    val targetWords: List<String> = listOf("ROSE", "CUTE", "MANDA")

    // Page 03 — Our Garden Memories
    const val memoriesTitle = "Someone's Memory"
    const val memoriesSubtitle = "Like a Flower That Starts Out Small, It Will Grow To Become Large."
    val memories: List<MemoryConfigItem> = listOf(
        MemoryConfigItem(
            id = "memory_1",
            defaultDrawableRes = R.drawable.img_memory_1,
            caption = "Childhood",
            initialRotationDeg = -5.5f,
        ),
        MemoryConfigItem(
            id = "memory_2",
            defaultDrawableRes = R.drawable.img_memory_2,
            caption = "Adulthood",
            initialRotationDeg = 5.5f,
        ),
    )

    // Page 04 — My Letter in Bloom
    const val confessionTitle = "My Letter in Bloom"
    val confessionParagraphs: List<String> = listOf(
        "Hey Manda (Reymanda),",
        "We know this might feel a bit sudden, but much like aging, these feelings have been growing gradually, leading up to this moment, kayaanyaa bener.",
        "Kamu punya cara untuk membuat setiap hari yang kami habiskan bersama terasa seolah-olah menyimpan sesuatu yang sungguh tak terlupakan.",
        "contohnya typo kamu, kelakuan kamu meski aga hmm it's okey lahh ntar di jitak, intinyaa kamu itu mempunyai cara tersendiri you know.",
        "Tapi kami engga terlalu berharap karna ini perasaan kami aja, bukan kamu, jadi ini cuman menyampaikan isi emem aja, karna bentar lagi kami mau otw pusat takut gaada waktu buat kamu karna katana di sana gabakal bisa main hp sementara. ",
        "Thank you for reading this."
    )
    const val confessionButton = "Sweet OK"

    // Page 05 — A Blooming Surprise
    const val surpriseTitle = "A Blooming Surprise jangan rewas"
    const val surpriseSubtitle = "Pull the golden vine downwards to make the flower bloom."
    const val surpriseMessage = "Like a flower turning toward the sun, hati kami gabisa boong, tapi...."

    // Page 06 — Two Blossoms, One Garden
    const val orbitsTitle = "Two Blossoms, One Garden"
    const val finalQuestion = "Would you like to be our girlfriend?"

    // Success Popup    
    const val popupTitle = "It's a Yes! 🌸"
    const val popupSubtitle = "Our garden is in full bloom."
    const val popupMessage = "Maybe this is the beginning of something beautiful."
    const val popupCloseButton = "Close"

    // Page 07 — Final Success & WhatsApp
    const val finalMessage = ""
const val footerText = ""

    const val whatsAppPhoneNumber = "085864669489"
    const val whatsAppDefaultMessage = "Yes! kami mau 🌸💕"
}
