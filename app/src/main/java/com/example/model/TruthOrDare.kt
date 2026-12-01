package com.example.model

enum class PromptType(val labelEn: String, val labelBn: String) {
    TRUTH("Truth", "সত্য"),
    DARE("Dare", "সাহস");

    fun label(language: Language): String = when (language) {
        Language.ENGLISH -> labelEn
        Language.BANGLA -> labelBn
    }
}

enum class GameCategory(val labelEn: String, val labelBn: String, val iconEmoji: String) {
    FRIENDS("Friends", "বন্ধু", "👥"),
    COUPLES("Couples", "দম্পতি", "❤️"),
    FAMILY("Family", "পরিবার", "👨‍👩‍👧‍👦");

    fun label(language: Language): String = when (language) {
        Language.ENGLISH -> labelEn
        Language.BANGLA -> labelBn
    }
}

enum class Intensity(val labelEn: String, val labelBn: String, val emoji: String) {
    CHILL("Chill", "সহজ", "🟢"),
    FUN("Fun", "মজার", "🟡"),
    SPICY("Spicy", "সাহসী", "🔴");

    fun label(language: Language): String = when (language) {
        Language.ENGLISH -> labelEn
        Language.BANGLA -> labelBn
    }
}

enum class Language(
    val displayName: String,
    val shortCode: String,
    val code: String
) {
    ENGLISH("English", "EN", "en"),
    BANGLA("বাংলা (Bangla)", "বাং", "bn")
}

data class PromptItem(
    val id: String,
    val type: PromptType,
    val category: GameCategory,
    val intensity: Intensity,
    val textEn: String,
    val textBn: String,
    val hintEn: String? = null,
    val hintBn: String? = null
) {
    fun localizedText(language: Language): String = when (language) {
        Language.ENGLISH -> textEn
        Language.BANGLA -> textBn
    }

    fun localizedHint(language: Language): String? = when (language) {
        Language.ENGLISH -> hintEn
        Language.BANGLA -> hintBn
    }
}
