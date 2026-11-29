package com.sahil.namemaker.utils

import kotlin.random.Random

data class StyledNameResult(
    val styleName: String,
    val styledText: String
)

object NameStyler {

    private val defaultIntros = listOf(
        "⎯꯭̽𓆩♡ ", "⟶꯭̽𓆩 ", "⎯꯭̽👑 ", "𝆺𝅥⎯꯭🦋 ", "⎯꯭፝֟͡🖤 ", "𝆺⎯⎯꯭፝֟͡🍒꯭ ", "⎯꯭̽⸙𝆺꯭𝅥 ", "𓂃꯭̽✨ "
    )
    private val defaultOutros = listOf(
        " 𓆪꯭̽⎯", " 𝆺꯭𝅥⎯̽♡", " ꯭۪̋ᥫ᭡", " 𝆺꯭𝅥⎯🦋", " 𝆺꯭𝅥⎯🖤", " 𓂃꯭̽🌸", " ꯭᪳࿐", " ⤸꯭̽⚡"
    )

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

    private val bubbleMap: List<Pair<String, (String) -> String>> = listOf(
        "Royal Decorated" to { s -> mapUnicodeRange(s, 0x1D400, 0x1D41A) },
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

    private val miaoFancyLower = mapOf(
        'a' to "꘍", 'b' to "Ꮟ", 'c' to "ɕ", 'd' to "∂", 'e' to "𖾔", 'f' to "ƒ", 'g' to "ԍ",
        'h' to "ʜ", 'i' to "ᛧ", 'j' to "ʝ", 'k' to "ӄ", 'l' to "ɭ", 'm' to "ϻ", 'n' to "𖾕",
        'o' to "𑙃", 'p' to "թ", 'q' to "ǫ", 'r' to "៵", 's' to "𖾗", 't' to "𖾓", 'u' to "᎑",
        'v' to "ᴠ", 'w' to "ᤐ", 'x' to "𖾖", 'y' to "ᵧ", 'z' to "ʑ"
    )

    private val cherokeeMix = mapOf(
        'A' to "ꭺ", 'B' to "ᗷ", 'C' to "ᑕ", 'D' to "ᗪ", 'E' to "ᗴ", 'F' to "ᖴ", 'G' to "Ꮐ",
        'H' to "ᕼ", 'I' to "Ꮖ", 'J' to "ᒍ", 'K' to "Ꮶ", 'L' to "Ꮮ", 'M' to "ᗰ", 'N' to "ᑎ",
        'O' to "ᗝ", 'P' to "ᑭ", 'Q' to "ᑫ", 'R' to "ᖇ", 'S' to "Ꮥ", 'T' to "T", 'U' to "ᑌ",
        'V' to "ᐯ", 'W' to "ᗯ", 'X' to "᙭", 'Y' to "Y", 'Z' to "Ꮓ"
    )

    fun generateStyles(
        rawInput: String,
        intros: List<String> = emptyList(),
        outros: List<String> = emptyList(),
        seed: Int = 0
    ): List<StyledNameResult> {
        val input = rawInput.trim().ifEmpty { "Sahil" }
        val introPool = intros.ifEmpty { defaultIntros }
        val outroPool = outros.ifEmpty { defaultOutros }
        val rng = Random(seed.toLong() + input.hashCode().toLong())

        val results = mutableListOf<StyledNameResult>()

        // Top 4 curated Telegram-style wrapped combinations
        val bold = mapUnicodeRange(input, 0x1D400, 0x1D41A)
        val script = mapUnicodeRange(input, 0x1D4D0, 0x1D4EA)
        val fraktur = mapUnicodeRange(input, 0x1D56C, 0x1D586)
        val spaced = mapTable(input, smallCapsUpper, smallCapsLower).toCharArray().joinToString(" ")

        val miaoStyled = buildString {
            for (ch in input) {
                val lower = ch.lowercaseChar()
                append(
                    when {
                        ch in 'A'..'Z' -> mapUnicodeRange(ch.toString(), 0x1D5A0, 0x1D5BA)
                        miaoFancyLower.containsKey(lower) -> miaoFancyLower[lower]
                        else -> ch
                    }
                )
            }
        }

        val cherokeeStyled = buildString {
            for (ch in input) {
                append(cherokeeMix[ch.uppercaseChar()] ?: ch)
            }
        }

        val i1 = introPool[rng.nextInt(introPool.size)].trim()
        val o1 = outroPool[rng.nextInt(outroPool.size)].trim()
        val i2 = introPool[rng.nextInt(introPool.size)].trim()
        val o2 = outroPool[rng.nextInt(outroPool.size)].trim()
        val i3 = introPool[rng.nextInt(introPool.size)].trim()
        val o3 = outroPool[rng.nextInt(outroPool.size)].trim()

        results.add(StyledNameResult("Telegram Signature", "$i1 $bold $o1"))
        results.add(StyledNameResult("Soft Aesthetic", "$i2 $script $o2"))
        results.add(StyledNameResult("VIP Special Mix", "$i3 $miaoStyled $o3"))
        results.add(StyledNameResult("Royal Winged", "꧁ $fraktur ꧂"))
        results.add(StyledNameResult("Minimal Spaced", "✦ $spaced ✦"))
        results.add(StyledNameResult("Cherokee Runic", "$i1 $cherokeeStyled $o1"))

        for ((idx, pair) in bubbleMap.withIndex()) {
            if (idx == 0) continue
            val converted = pair.second(input)
            results.add(StyledNameResult(pair.first, converted))
        }

        return results
    }
}
