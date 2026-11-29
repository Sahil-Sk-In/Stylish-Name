package com.sahil.namemaker.utils

import kotlin.random.Random

data class StyledNameResult(
    val styleName: String,
    val styledText: String
)

object NameStyler {

    private val defaultIntros = listOf(
        "⎯꯭̽𓆩♡", "⟶꯭̽𓆩", "⎯꯭̽👑", "𝆺𝅥⎯꯭🦋", "⎯꯭፝֟͡🖤", "𝆺⎯⎯꯭፝֟͡🍒꯭", "⎯꯭̽⸙𝆺꯭𝅥", "𓂃꯭̽✨"
    )
    private val defaultOutros = listOf(
        "𓆪꯭̽⎯", "𝆺꯭𝅥⎯̽♡", "꯭۪̋ᥫ᭡", "𝆺꯭𝅥⎯🦋", "𝆺꯭𝅥⎯🖤", "𓂃꯭̽🌸", "꯭᪳࿐", "⤸꯭̽⚡"
    )

    private val cleanIntros = listOf(
        "🖤 𝁘𓍢ִ໋", "★ ──", "『", "꧁", "🌸 ⊹ ࣪", "⚡ ⌯", "👑 ─", "🦋 𓆰"
    )
    private val cleanOutros = listOf(
        "↓↓🚩 🖤", "── ★", "』", "꧂", "࣪ ⊹ 🌸", "⌯ ⚡", "</✘ 👑", "𓆪 🦋"
    )
    private val cleanSymbols = listOf("✦", "⚡", "♛", "♡", "✿", "★", "❖", "☾")

    private fun mapUnicodeRange(text: String, upperStart: Int, lowerStart: Int, overrides: Map<Char, String> = emptyMap()): String {
        val sb = StringBuilder(text.length * 2)
        for (ch in text) {
            val ov = overrides[ch]
            if (ov != null) {
                sb.append(ov)
            } else if (ch in 'A'..'Z') {
                sb.appendCodePoint(upperStart + (ch - 'A'))
            } else if (ch in 'a'..'z') {
                sb.appendCodePoint(lowerStart + (ch - 'a'))
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun mapTable(text: String, upperTable: String, lowerTable: String): String {
        val sb = StringBuilder(text.length * 2)
        for (ch in text) {
            when (ch) {
                in 'A'..'Z' -> sb.append(upperTable[ch - 'A'])
                in 'a'..'z' -> sb.append(lowerTable[ch - 'a'])
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private val scriptOverrides = mapOf(
        'B' to "\u212C", 'E' to "\u2130", 'F' to "\u2131", 'H' to "\u210B",
        'I' to "\u2110", 'L' to "\u2112", 'M' to "\u2133", 'R' to "\u211B",
        'e' to "\u212F", 'g' to "\u210A", 'o' to "\u2134"
    )

    private val frakturOverrides = mapOf(
        'C' to "\u212D", 'H' to "\u210C", 'I' to "\u2111", 'R' to "\u211C", 'Z' to "\u2128"
    )

    private val doubleStruckOverrides = mapOf(
        'C' to "\u2102", 'H' to "\u210D", 'N' to "\u2115", 'P' to "\u2119",
        'Q' to "\u211A", 'R' to "\u211D", 'Z' to "\u2124"
    )

    private val smallCapsUpper = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    private val smallCapsLower = "ᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛᴜᴠᴡxʏᴢ"

    // Cohesive Telegram aesthetic maps (consistent stroke weight across all 26 letters)
    private val telegramSoftLower = mapOf(
        'a' to "α", 'b' to "ʙ", 'c' to "ɕ", 'd' to "ᴅ", 'e' to "𝛆", 'f' to "ꜰ", 'g' to "ɢ",
        'h' to "ʜ", 'i' to "ι", 'j' to "ᴊ", 'k' to "ᴋ", 'l' to "ʟ", 'm' to "ϻ", 'n' to "𝛈",
        'o' to "ᴏ", 'p' to "ρ", 'q' to "ǫ", 'r' to "ʀ", 's' to "ຮ", 't' to "ʈ", 'u' to "ᴜ",
        'v' to "ᴠ", 'w' to "ω", 'x' to "ꭗ", 'y' to "ʏ", 'z' to "ʑ"
    )

    private val greekVelvetLower = mapOf(
        'a' to "𝛂", 'b' to "ʙ", 'c' to "ᴄ", 'd' to "𝛛", 'e' to "𝛆", 'f' to "ғ", 'g' to "ԍ",
        'h' to "ʜ", 'i' to "𝛊", 'j' to "ᴊ", 'k' to "𝛋", 'l' to "ʟ", 'm' to "ϻ", 'n' to "𝛈",
        'o' to "𝛔", 'p' to "ρ", 'q' to "ǫ", 'r' to "ʀ", 's' to "𝛅", 't' to "𝛕", 'u' to "υ",
        'v' to "ᴠ", 'w' to "𝛚", 'x' to "𝛘", 'y' to "ʏ", 'z' to "ᴢ"
    )

    private val cherokeeMix = mapOf(
        'A' to "ꭺ", 'B' to "ᗷ", 'C' to "ᑕ", 'D' to "ᗪ", 'E' to "ᗴ", 'F' to "ᖴ", 'G' to "Ꮐ",
        'H' to "ᕼ", 'I' to "Ꮖ", 'J' to "ᒍ", 'K' to "Ꮶ", 'L' to "Ꮮ", 'M' to "ᗰ", 'N' to "ᑎ",
        'O' to "ᗝ", 'P' to "ᑭ", 'Q' to "ᑫ", 'R' to "ᖇ", 'S' to "Ꮥ", 'T' to "T", 'U' to "ᑌ",
        'V' to "ᐯ", 'W' to "ᗯ", 'X' to "᙭", 'Y' to "Y", 'Z' to "Ꮓ"
    )

    private val bubbleMap: List<Pair<String, (String) -> String>> = listOf(
        "Luxury Cursive" to { s -> mapUnicodeRange(s, 0x1D4D0, 0x1D4EA) },
        "Gothic Fraktur" to { s -> mapUnicodeRange(s, 0x1D56C, 0x1D586) },
        "Bold Serif" to { s -> mapUnicodeRange(s, 0x1D400, 0x1D41A) },
        "Italic Bold" to { s -> mapUnicodeRange(s, 0x1D468, 0x1D482) },
        "Double Struck" to { s -> mapUnicodeRange(s, 0x1D538, 0x1D552, doubleStruckOverrides) },
        "Light Script" to { s -> mapUnicodeRange(s, 0x1D49C, 0x1D4B6, scriptOverrides) },
        "Old English" to { s -> mapUnicodeRange(s, 0x1D504, 0x1D51E, frakturOverrides) },
        "Sans Bold" to { s -> mapUnicodeRange(s, 0x1D5D4, 0x1D5EE) },
        "Sans Italic" to { s -> mapUnicodeRange(s, 0x1D608, 0x1D622) },
        "Sans Bold Italic" to { s -> mapUnicodeRange(s, 0x1D63C, 0x1D656) },
        "Monospace" to { s -> mapUnicodeRange(s, 0x1D670, 0x1D68A) },
        "Small Caps" to { s -> mapTable(s, smallCapsUpper, smallCapsLower) },
        "Circled" to { s -> mapUnicodeRange(s, 0x24B6, 0x24D0) },
        "Dark Bubble" to { s -> mapUnicodeRange(s.uppercase(), 0x1F150, 0x1F150) },
        "Squared Box" to { s -> mapUnicodeRange(s.uppercase(), 0x1F130, 0x1F130) },
        "Dark Block" to { s -> mapUnicodeRange(s.uppercase(), 0x1F170, 0x1F170) },
        "Fullwidth" to { s -> mapUnicodeRange(s, 0xFF21, 0xFF41) },
        "Spaced Aesthetic" to { s -> mapUnicodeRange(s, 0x1D5D4, 0x1D5EE).toCharArray().joinToString(" ") }
    )

    private fun mapSoftTelegram(input: String, map: Map<Char, String>, firstCapsBold: Boolean = true): String = buildString {
        input.forEachIndexed { idx, ch ->
            when {
                firstCapsBold && (idx == 0 || input.getOrNull(idx - 1) == ' ') && (ch in 'A'..'Z' || ch in 'a'..'z') ->
                    append(mapUnicodeRange(ch.uppercaseChar().toString(), 0x1D400, 0x1D41A))
                ch in 'A'..'Z' -> append(mapUnicodeRange(ch.toString(), 0x1D5A0, 0x1D5BA))
                map.containsKey(ch.lowercaseChar()) -> append(map.getValue(ch.lowercaseChar()))
                else -> append(ch)
            }
        }
    }

    /** Attaches underline mark cleanly under every letter (never skips middle letters). */
    private fun underlineEveryLetter(text: String, mark: String = "\uABED"): String = buildString(text.length * 3) {
        var i = 0
        while (i < text.length) {
            val cp = Character.codePointAt(text, i)
            val charCount = Character.charCount(cp)
            val ch = text.substring(i, i + charCount)
            append(ch)
            if (Character.isLetter(cp)) {
                append(mark)
            }
            i += charCount
        }
    }

    fun generateStyles(
        rawInput: String,
        intros: List<String> = emptyList(),
        outros: List<String> = emptyList(),
        @Suppress("UNUSED_PARAMETER") alphabet: Map<String, List<String>> = emptyMap(),
        seed: Int = 0
    ): List<StyledNameResult> {
        val input = rawInput.trim().ifEmpty { "Sahil" }
        val introPool = intros.filter { it.isNotBlank() && "\u25CC" !in it }.ifEmpty { defaultIntros }
        val outroPool = outros.filter { it.isNotBlank() && "\u25CC" !in it }.ifEmpty { defaultOutros }
        val cleanIntroPool = intros
            .filter { it.isNotBlank() && "\u25CC" !in it && "\uABED" !in it && "\u20EA" !in it }
            .ifEmpty { cleanIntros }
        val cleanOutroPool = outros
            .filter { it.isNotBlank() && "\u25CC" !in it && "\uABED" !in it && "\u20EA" !in it }
            .ifEmpty { cleanOutros }

        val rng = Random(seed.toLong() + input.hashCode().toLong())
        val results = mutableListOf<StyledNameResult>()

        fun pickIntro() = introPool[rng.nextInt(introPool.size)].trim()
        fun pickOutro() = outroPool[rng.nextInt(outroPool.size)].trim()
        fun pickCleanIntro() = cleanIntroPool[rng.nextInt(cleanIntroPool.size)].trim()
        fun pickCleanOutro() = cleanOutroPool[rng.nextInt(cleanOutroPool.size)].trim()
        fun pickSymbol() = cleanSymbols[rng.nextInt(cleanSymbols.size)]

        // Cohesive fancy variants
        val softTelegram = mapSoftTelegram(input, telegramSoftLower)
        val greekVelvet = mapSoftTelegram(input, greekVelvetLower)
        val boldSerif = mapUnicodeRange(input, 0x1D400, 0x1D41A)
        val boldItalic = mapUnicodeRange(input, 0x1D63C, 0x1D656)
        val fullwidth = mapUnicodeRange(input, 0xFF21, 0xFF41)
        val script = mapUnicodeRange(input, 0x1D4D0, 0x1D4EA)
        val smallCaps = mapTable(input, smallCapsUpper, smallCapsLower)
        val spacedSmallCaps = smallCaps.toCharArray().joinToString(" ")
        val spacedBold = boldSerif.toCharArray().joinToString(" ")
        val fraktur = mapUnicodeRange(input, 0x1D56C, 0x1D586)
        val cherokeeStyled = buildString {
            for (ch in input) append(cherokeeMix[ch.uppercaseChar()] ?: ch)
        }

        // Group 1: Full Underlined Telegram Styles (every letter underlined cleanly + Intro & Outro)
        results.add(StyledNameResult("Telegram Soft Glow", "${pickIntro()} ${underlineEveryLetter(softTelegram)} ${pickOutro()}"))
        results.add(StyledNameResult("Bold Underlined VIP", "${pickIntro()} ${underlineEveryLetter(boldSerif)} ${pickOutro()}"))
        results.add(StyledNameResult("Greek Velvet Underline", "${pickIntro()} ${underlineEveryLetter(greekVelvet)} ${pickOutro()}"))
        results.add(StyledNameResult("Fullwidth Underlined", "${pickIntro()} ${underlineEveryLetter(fullwidth)} ${pickOutro()}"))
        results.add(StyledNameResult("Italic Crown Underline", "${pickIntro()} ${underlineEveryLetter(boldItalic)} ${pickOutro()}"))

        // Group 2: 3 Pure Symbol + Intro + Text + Outro Names (zero underlines)
        results.add(StyledNameResult("Clean Symbol Crown", "${pickCleanIntro()} ${pickSymbol()} $spacedSmallCaps ${pickSymbol()} ${pickCleanOutro()}"))
        results.add(StyledNameResult("Aesthetic Frame", "${pickCleanIntro()} $script ${pickSymbol()} ${pickCleanOutro()}"))
        results.add(StyledNameResult("Royal Intro-Outro", "${pickCleanIntro()} $spacedBold ${pickCleanOutro()}"))

        // Group 3: Classic Standalone Presets
        results.add(StyledNameResult("Royal Winged", "꧁ $fraktur ꧂"))
        results.add(StyledNameResult("Minimal Spaced", "✦ $spacedSmallCaps ✦"))
        results.add(StyledNameResult("Cherokee Runic", "${pickCleanIntro()} $cherokeeStyled ${pickCleanOutro()}"))

        for (pair in bubbleMap) {
            results.add(StyledNameResult(pair.first, pair.second(input)))
        }

        return results
    }
}
