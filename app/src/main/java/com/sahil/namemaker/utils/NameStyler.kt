package com.sahil.namemaker.utils

import kotlin.random.Random

data class StyledNameResult(
    val styleName: String,
    val styledText: String
)

enum class MoodTone {
    ROYAL, DARK, AESTHETIC, DEVOTIONAL, CYBER, BALANCED
}

object NameStyler {

    private val pureIntros = listOf(
        "𝁛݇", "𝁠𑪖͢", "𝁤𝆬", "𝁘ໍ", "⎯꯭̽", "⟶̽𓆩", "𝁛𑪖᪲", "⎯⎯̽", "𝁘", "ᯓ̽𓆰", "˖ ࣪ ‹", "𓍼ໍ"
    )

    private val pureOutros = listOf(
        "⤸͢", "𝆺꯭𝅥࿐", "𝁜๎", "𓂃.", "𝆭𑪖𝁠", "𝁘⃪꯭⃛𓆪", "𖥔 ࣪ ᥫ᭡", "⎯̽⟶", "𝆺꯭𝅥⎯", "›𓆪", "᭼⎯", "࿐"
    )

    private val compactIntroStems = listOf(
        "𝁛݇", "𝁠𑪖͢", "𝁤𝆬", "𝁘ໍ", "⎯꯭̽", "⟶̽𓆩", "ᯓ̽", "𝁛𑪖᪲", "⎯̽⸙", "𓂃⊹", "˖ ࣪ ‹", "༏⎯꯭"
    )

    private val compactOutroTails = listOf(
        "⤸͢", "𝆺꯭𝅥࿐", "𝁜๎", "𓂃.", "𝆺꯭𝅥⎯", "›𓆪", "⎯̽⟶", "𖥔 ࣪ ᥫ᭡", "𝂆", "࡞𝆬", "࿐"
    )

    private val cleanIntros = listOf(
        "˖ ࣪ ‹", "ᯓ̽𓆰", "𓍼ໍ", "⎯̽⸙", "𓂃⊹", "⌯𓆰", "𝁤𝆬", "𝁘", "⌜", "✧ "
    )

    private val cleanOutros = listOf(
        "› ࣪ ˖", "›𓆪", "𓍢", "𝆺꯭𝅥", "࿐", "𓂃•", "⌝", " ✧", "𝁜๎", "⤸͢"
    )

    private val defaultCrowns = listOf(
        "፝֟", "֟፞͡", "֟֗֯፝⃖⃗", "ᷱ᪳̇̇̇", "᪳̐", "፝֟᷍", "֟፝ؖ", "᪳̑", "֟፞ؖ⃩፝", "ᷱ᪳", "᪳̎", "֟፝͡", "᪳͆᪴", "ᷱ᷵"
    )

    private val subtleFlairs = listOf("͢", "𝆭", "𝆬", "𝆅", "᪳")

    private val moodEmojis = mapOf(
        MoodTone.ROYAL to listOf("👑", "♛", "⚜️", "🦁", "🦅", "💎", "⚡", "🗡️"),
        MoodTone.DARK to listOf("🖤", "🦇", "🕸️", "☠︎", "😈", "⚡", "🔥", "🩸", "🏴"),
        MoodTone.AESTHETIC to listOf("🌸", "🦋", "🩷", "🌷", "✨", "🧚", "🤍", "🌙", "🕊️", "🪷"),
        MoodTone.DEVOTIONAL to listOf("🕊️", "🌙", "🦚", "🪷", "🤍", "✨", "🪔"),
        MoodTone.CYBER to listOf("⚡", "🎮", "🐉", "🕸️", "💎", "🔥", "👽"),
        MoodTone.BALANCED to listOf("🖤", "🦋", "✨", "👑", "⚡", "🌸", "🤍", "🕊️", "🥀", "🌙")
    )

    private val smallCapsUpper = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    private val smallCapsLower = "ᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛᴜᴠᴡxʏᴢ"
    private val superDigits = mapOf(
        '0' to "⁰", '1' to "¹", '2' to "²", '3' to "³", '4' to "⁴",
        '5' to "⁵", '6' to "⁶", '7' to "⁷", '8' to "⁸", '9' to "⁹"
    )

    val underlineOptions = listOf(
        "" to "None",
        "\uABED" to "꯭ Thin",
        "\u20EA" to "⃪ Arrow",
        "\u20EA\uABED" to "⃪꯭ Heavy",
        "\u035F" to "͟ Double"
    )

    // --- Preset 1: Calligraphic Duo (Token-verified 2-char composite & rare Telegram calligraphy) ---
    private val calligraphicDuoUpper = mapOf(
        'A' to "𝒻𝐥", 'B' to "꧊᱂", 'C' to "ᑕ", 'D' to "ᗞ", 'E' to "ᑕ̵", 'F' to "𝈬̵",
        'G' to "Ꮐ", 'H' to "ⱶ꧊", 'I' to "𝚰", 'J' to "ϳ̄", 'K' to "꧊‹", 'L' to "⎩",
        'M' to "Ⲙ", 'N' to "𝚴", 'O' to "𝚶", 'P' to "꧊ꪫ", 'Q' to "Ϙ", 'R' to "꧊ꝛ",
        'S' to "ටි", 'T' to "𝚻", 'U' to "⩏", 'V' to "⩔", 'W' to "ꪝ", 'X' to "𝚾",
        'Y' to "ꪗ", 'Z' to "⼄"
    )
    private val calligraphicDuoLower = mapOf(
        'a' to "𝛌̵", 'b' to "।᱂", 'c' to "ɕ", 'd' to "𝛛̵", 'e' to "є̵", 'f' to "ʃ̵",
        'g' to "ԍ", 'h' to "ͱ꧊", 'i' to "𝛊", 'j' to "ȷ̄", 'k' to "𑜼‹", 'l' to "ɭ",
        'm' to "ϻ", 'n' to "ɳ", 'o' to "𝛐", 'p' to "ρ", 'q' to "ϙ", 'r' to "।ꝛ",
        's' to "𝛅", 't' to "ʈ", 'u' to "᎑", 'v' to "ꪜ", 'w' to "᎑᎑", 'x' to "ꭗ",
        'y' to "𝛄", 'z' to "ʑ"
    )

    // --- Preset 2: Phantom Slash (Stroke-forged 2-char dual-blade gothic & edgy dark style) ---
    private val phantomSlashUpper = mapOf(
        'A' to "𝚲̵", 'B' to "꧊᱂", 'C' to "𝐂̷", 'D' to "ᗞ̷", 'E' to "ᑕ̵", 'F' to "𝈬̵",
        'G' to "Ꮐ̵", 'H' to "˫།", 'I' to "𝚰̵", 'J' to "ϳ̄", 'K' to "꧊‹", 'L' to "Ɫ",
        'M' to "𝐌̵", 'N' to "𝚴̵", 'O' to "𝚶̷", 'P' to "꧊ꪫ", 'Q' to "Ϙ̵", 'R' to "꧊ꝛ",
        'S' to "𝐒̷", 'T' to "𝚻̵", 'U' to "⩏", 'V' to "⩔", 'W' to "ᤐ̵", 'X' to "›‹",
        'Y' to "ꪗ̵", 'Z' to "ᴢ̵"
    )
    private val phantomSlashLower = mapOf(
        'a' to "𝛌̵", 'b' to "Ꮟ̵", 'c' to "ϲ̷", 'd' to "𝛛̵", 'e' to "є̵", 'f' to "ʃ̵",
        'g' to "ԍ̵", 'h' to "˫ᥣ", 'i' to "ı̊", 'j' to "ȷ̵", 'k' to "𑜼‹", 'l' to "ɭ̵",
        'm' to "ϻ̵", 'n' to "𝛈̵", 'o' to "𝛐̷", 'p' to "ρ̵", 'q' to "ϙ̵", 'r' to "ꝛ̴",
        's' to "𝛅̵", 't' to "ʈ", 'u' to "𝛖̵", 'v' to "𝛎̵", 'w' to "᎑᎑", 'x' to "𝛘̵",
        'y' to "𝛄̵", 'z' to "ɀ"
    )

    // --- Preset 3: Miao Skyline (Decoded Telegram Miao + Tai + Ethiopic + Khmer Rare Blend) ---
    private val miaoSkylineUpper = mapOf(
        'A' to "᧘", 'B' to "ᤋ", 'C' to "ᥴ", 'D' to "ᗫ", 'E' to "ᤕ", 'F' to "ᥬ ̵",
        'G' to "𐓝", 'H' to "˫།", 'I' to "𑜼", 'J' to "꒻", 'K' to "꧊‹", 'L' to "𖾘",
        'M' to "𑄇", 'N' to "𖾕", 'O' to "𑙃", 'P' to "𖩐", 'Q' to "ꪇ", 'R' to "꧊ꝛ",
        'S' to "ටි", 'T' to "।̄", 'U' to "⩏", 'V' to "ꪜ", 'W' to "𖾟", 'X' to "𝚾",
        'Y' to "𑣏", 'Z' to "𑁞"
    )
    private val miaoSkylineLower = mapOf(
        'a' to "꘍", 'b' to "।᱂", 'c' to "ɕ", 'd' to "𖾜", 'e' to "𖾔", 'f' to "𝈬̵",
        'g' to "ԍ", 'h' to "ͱ꧊", 'i' to "ᛧ", 'j' to "ʝ", 'k' to "ӄ", 'l' to "ɭ",
        'm' to "𖾛", 'n' to "᎔", 'o' to "૰", 'p' to "թ", 'q' to "ϙ", 'r' to "៵",
        's' to "𖾗", 't' to "𖾓", 'u' to "᎑", 'v' to "𝛎", 'w' to "ᤐ", 'x' to "ꭗ",
        'y' to "ᵧ", 'z' to "ʑ"
    )

    // --- Preset 4: Nordic Glyph (Cherokee + Canadian Aboriginal + Dual-Stroke Clean Runes) ---
    private val nordicGlyphUpper = mapOf(
        'A' to "ᗅ", 'B' to "ᗷ", 'C' to "ᑕ", 'D' to "ᗞ", 'E' to "ᑕ̵", 'F' to "ᖴ",
        'G' to "Ꮐ", 'H' to "˫།", 'I' to "Ꮖ", 'J' to "ᒍ", 'K' to "Ꮶ", 'L' to "Ꮮ",
        'M' to "ᗰ", 'N' to "ᑎ", 'O' to "ᗝ", 'P' to "ᑭ", 'Q' to "ᑫ", 'R' to "ᖇ",
        'S' to "Տ", 'T' to "꓄", 'U' to "ᑌ", 'V' to "ᐯ", 'W' to "ᗯ", 'X' to "᙭",
        'Y' to "Ꮍ", 'Z' to "Ꮓ"
    )
    private val nordicGlyphLower = mapOf(
        'a' to "ʌ̵", 'b' to "Ꮟ", 'c' to "ꮯ", 'd' to "Ꮷ", 'e' to "𝛆", 'f' to "ʃ̵",
        'g' to "ԍ", 'h' to "Ꮒ", 'i' to "ı̊", 'j' to "ȷ̄", 'k' to "𑜼‹", 'l' to "ɭ",
        'm' to "ꭑ", 'n' to "ɳ", 'o' to "ⱺ", 'p' to "ρ", 'q' to "ϙ", 'r' to "ꭈ",
        's' to "ꮪ", 't' to "ʈ", 'u' to "ꭒ", 'v' to "ꮩ", 'w' to "ꮚ", 'x' to "›‹",
        'y' to "ꭚ", 'z' to "ꮓ"
    )

    private val telegramVipLower = mapOf(
        'a' to "α", 'b' to "꧊᱂", 'c' to "ɕ", 'd' to "ᴅ", 'e' to "𝛆", 'f' to "ꜰ",
        'g' to "ɢ", 'h' to "ͱ꧊", 'i' to "𝛊", 'j' to "ᴊ", 'k' to "𝛋", 'l' to "ʟ",
        'm' to "ϻ", 'n' to "𝛈", 'o' to "𝛔", 'p' to "ρ", 'q' to "ǫ", 'r' to "ꭈ",
        's' to "𝛅", 't' to "ʈ", 'u' to "𝛖", 'v' to "ᴠ", 'w' to "ω", 'x' to "ꭗ",
        'y' to "ʏ", 'z' to "ʑ"
    )

    private val greekVelvetLower = mapOf(
        'a' to "𝛂", 'b' to "ʙ", 'c' to "ᴄ", 'd' to "𝛛", 'e' to "𝛆", 'f' to "ғ",
        'g' to "ԍ", 'h' to "ʜ", 'i' to "𝛊", 'j' to "ᴊ", 'k' to "𝛋", 'l' to "ʟ",
        'm' to "ϻ", 'n' to "𝛈", 'o' to "𝛔", 'p' to "ρ", 'q' to "ǫ", 'r' to "ʀ",
        's' to "𝛅", 't' to "𝛕", 'u' to "υ", 'v' to "ᴠ", 'w' to "𝛚", 'x' to "𝛘",
        'y' to "ʏ", 'z' to "ᴢ"
    )

    private fun mapUnicodeRange(text: String, upperStart: Int, lowerStart: Int): String {
        val sb = StringBuilder(text.length * 2)
        for (ch in text) {
            when (ch) {
                in 'A'..'Z' -> sb.appendCodePoint(upperStart + (ch - 'A'))
                in 'a'..'z' -> sb.appendCodePoint(lowerStart + (ch - 'a'))
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun isWordBoundary(input: String, idx: Int): Boolean {
        if (idx == 0) return true
        val prev = input[idx - 1]
        return prev == ' ' || prev == '_' || prev == '.' || prev == '-' || prev == '•'
    }

    private fun mapBespoke(
        input: String,
        upper: Map<Char, String>,
        lower: Map<Char, String>,
        superscriptDigits: Boolean = true
    ): List<String> = input.mapIndexed { idx, ch ->
        when {
            (ch in 'A'..'Z' || isWordBoundary(input, idx)) && (ch in 'A'..'Z' || ch in 'a'..'z') ->
                upper[ch.uppercaseChar()] ?: lower[ch.lowercaseChar()] ?: ch.toString()
            ch in 'a'..'z' ->
                lower[ch] ?: upper[ch.uppercaseChar()] ?: ch.toString()
            superscriptDigits && ch in '0'..'9' ->
                superDigits[ch] ?: ch.toString()
            ch == '_' || ch == '.' -> " • "
            else -> ch.toString()
        }
    }

    private fun mapBlend(input: String, map: Map<Char, String>, firstBold: Boolean = true): List<String> =
        input.mapIndexed { idx, ch ->
            when {
                firstBold && isWordBoundary(input, idx) && (ch in 'A'..'Z' || ch in 'a'..'z') ->
                    mapUnicodeRange(ch.uppercaseChar().toString(), 0x1D400, 0x1D41A)
                ch in 'A'..'Z' -> mapUnicodeRange(ch.toString(), 0x1D5A0, 0x1D5BA)
                map.containsKey(ch.lowercaseChar()) -> map.getValue(ch.lowercaseChar())
                else -> ch.toString()
            }
        }

    private fun mapSmallCapsTokens(input: String): List<String> =
        input.mapIndexed { idx, ch ->
            when {
                isWordBoundary(input, idx) && (ch in 'A'..'Z' || ch in 'a'..'z') ->
                    mapUnicodeRange(ch.uppercaseChar().toString(), 0x1D400, 0x1D41A)
                ch in 'A'..'Z' -> smallCapsUpper[ch - 'A'].toString()
                ch in 'a'..'z' -> smallCapsLower[ch - 'a'].toString()
                else -> ch.toString()
            }
        }

    private fun mapRangeTokens(input: String, upperStart: Int, lowerStart: Int): List<String> =
        input.map { ch ->
            when (ch) {
                in 'A'..'Z', in 'a'..'z' -> mapUnicodeRange(ch.toString(), upperStart, lowerStart)
                else -> ch.toString()
            }
        }

    fun tokensForPreset(input: String, preset: String): List<String> = when (preset) {
        "Calligraphic Duo" -> mapBespoke(input, calligraphicDuoUpper, calligraphicDuoLower)
        "Phantom Slash" -> mapBespoke(input, phantomSlashUpper, phantomSlashLower)
        "Miao Skyline", "Miao Glow" -> mapBespoke(input, miaoSkylineUpper, miaoSkylineLower)
        "Nordic Glyph" -> mapBespoke(input, nordicGlyphUpper, nordicGlyphLower)
        "VIP Mix" -> mapBlend(input, telegramVipLower, firstBold = true)
        "Greek Velvet" -> mapBlend(input, greekVelvetLower, firstBold = true)
        "Sans Italic" -> mapRangeTokens(input, 0x1D63C, 0x1D656)
        "Bold Serif" -> mapRangeTokens(input, 0x1D400, 0x1D41A)
        "Small Caps" -> mapSmallCapsTokens(input)
        "Fullwidth" -> mapRangeTokens(input, 0xFF21, 0xFF41)
        else -> input.map { it.toString() }
    }

    fun cleanGlyphsForLetter(ch: Char, alphabet: Map<String, List<String>>): List<String> {
        val raw = alphabet[ch.uppercaseChar().toString()] ?: emptyList()
        return raw.filter { glyph ->
            if (glyph.isBlank() || "\u25CC" in glyph) return@filter false
            val first = Character.codePointAt(glyph, 0)
            val type = Character.getType(first)
            type != Character.NON_SPACING_MARK.toInt() &&
                type != Character.COMBINING_SPACING_MARK.toInt() &&
                type != Character.ENCLOSING_MARK.toInt() &&
                type != Character.FORMAT.toInt() &&
                first !in 0x1F1E6..0x1F1FF
        }
    }

    fun isBundledSafeCrown(crown: String): Boolean {
        if (crown.isBlank() || "\u25CC" in crown || crown.length !in 2..8) return false
        var i = 0
        while (i < crown.length) {
            val cp = Character.codePointAt(crown, i)
            val safe = cp in 0x0300..0x036F ||
                cp in 0x0591..0x05C7 ||
                cp in 0x0610..0x061A ||
                cp == 0x06EC ||
                cp in 0x135D..0x135F ||
                cp in 0x1AB0..0x1AFF ||
                cp in 0x1DC0..0x1DFF ||
                cp in 0x20D0..0x20FF ||
                cp in 0xFE20..0xFE2F ||
                cp in 0x1D165..0x1D1AD
            if (!safe) return false
            i += Character.charCount(cp)
        }
        return true
    }

    fun safeCrowns(crowns: List<String>): List<String> =
        crowns.filter(::isBundledSafeCrown).ifEmpty { defaultCrowns }

    private fun hasEmoji(s: String): Boolean {
        var i = 0
        while (i < s.length) {
            val cp = Character.codePointAt(s, i)
            if (cp in 0x1F300..0x1FAFF || cp in 0x2600..0x27BF) return true
            i += Character.charCount(cp)
        }
        return false
    }

    /** Strips standalone flanking emojis and wide blank spacers from dataset intros so emojis only blend organically inside the stem. */
    private fun extractCleanIntroPool(intros: List<String>, allowEmoji: Boolean): List<String> {
        val raw = intros.filter {
            it.isNotBlank() && "\u25CC" !in it && "\u2000" !in it && "\u2800" !in it &&
                it.trim().length <= 10 && (allowEmoji || !hasEmoji(it))
        }
        return raw.ifEmpty {
            (pureIntros + compactIntroStems).filter { allowEmoji || !hasEmoji(it) }
        }
    }

    private fun extractCleanOutroPool(outros: List<String>, allowEmoji: Boolean): List<String> {
        val raw = outros.filter {
            it.isNotBlank() && "\u25CC" !in it && "\u2000" !in it && "\u2800" !in it &&
                it.trim().length <= 10 && (allowEmoji || !hasEmoji(it))
        }
        return raw.ifEmpty {
            (pureOutros + compactOutroTails).filter { allowEmoji || !hasEmoji(it) }
        }
    }

    /** Builds a tight, high-craft calligraphic intro without turning the name into a sprawling bio. */
    fun buildComplexIntro(intros: List<String>, stars: List<String>, rng: Random, allowEmoji: Boolean = true): String {
        val pool = extractCleanIntroPool(intros, allowEmoji)
        val stem = compactIntroStems[rng.nextInt(compactIntroStems.size)]
        val part = pool[rng.nextInt(pool.size)].trim()
        val star = if (allowEmoji && stars.isNotEmpty() && rng.nextInt(3) == 0) {
            stars[rng.nextInt(stars.size)].trim()
        } else ""
        val combined = when {
            !hasEmoji(stem) && part.length <= 6 && !hasEmoji(part) ->
                if (stem.startsWith("⎯")) "$stem$part" else part
            allowEmoji && star.isNotEmpty() && !hasEmoji(stem) ->
                if (rng.nextBoolean()) "$star $stem" else "$stem$star"
            else -> if (part.length <= 9) part else stem
        }
        return combined.trim().take(12)
    }

    /** Builds a sleek, proportional outro tail that balances the name without inflating its length. */
    fun buildComplexOutro(outros: List<String>, stars: List<String>, rng: Random, allowEmoji: Boolean = true): String {
        val pool = extractCleanOutroPool(outros, allowEmoji)
        val tail = compactOutroTails[rng.nextInt(compactOutroTails.size)]
        val part = pool[rng.nextInt(pool.size)].trim()
        val star = if (allowEmoji && stars.isNotEmpty() && rng.nextInt(4) == 0) {
            stars[rng.nextInt(stars.size)].trim()
        } else ""
        val combined = when {
            allowEmoji && star.isNotEmpty() && !hasEmoji(tail) -> "$tail$star"
            part.length <= 8 -> part
            else -> tail
        }
        return combined.trim().take(12)
    }

    fun generateComplexIntroList(intros: List<String>, stars: List<String>, count: Int = 24, seed: Int = 1): List<String> {
        val rng = Random(seed.toLong() + 901L)
        val generated = LinkedHashSet<String>()
        pureIntros.forEach { generated.add(it) }
        repeat(count * 2) {
            if (generated.size < count) {
                val candidate = buildComplexIntro(intros, stars, rng, allowEmoji = true)
                if (candidate.isNotBlank()) generated.add(candidate)
            }
        }
        intros.filter { it.isNotBlank() && "\u25CC" !in it && it.length <= 14 }.forEach { generated.add(it.trim()) }
        return generated.toList()
    }

    fun generateComplexOutroList(outros: List<String>, stars: List<String>, count: Int = 24, seed: Int = 1): List<String> {
        val rng = Random(seed.toLong() + 902L)
        val generated = LinkedHashSet<String>()
        pureOutros.forEach { generated.add(it) }
        repeat(count * 2) {
            if (generated.size < count) {
                val candidate = buildComplexOutro(outros, stars, rng, allowEmoji = true)
                if (candidate.isNotBlank()) generated.add(candidate)
            }
        }
        outros.filter { it.isNotBlank() && "\u25CC" !in it && it.length <= 14 }.forEach { generated.add(it.trim()) }
        return generated.toList()
    }

    private fun hasOverlayStroke(token: String): Boolean =
        token.any { it == '\u0335' || it == '\u0334' || it == '\u0337' || it == '\u0336' }

    private fun isHeavyComposite(token: String): Boolean {
        val cpCount = token.codePointCount(0, token.length)
        return cpCount >= 2 && !hasOverlayStroke(token) && '\u0304' !in token && '\u030A' !in token
    }

    fun assembleCustomName(
        rawInput: String,
        tokens: List<String>,
        crownsByIndex: Map<Int, String>,
        underlineMark: String,
        intro: String,
        outro: String,
        frameEmoji: String,
        spaced: Boolean = false
    ): String {
        val safeUnderline = if (underlineMark.isNotEmpty()) underlineMark else ""
        val body = buildString(rawInput.length * 6) {
            for (idx in rawInput.indices) {
                if (spaced && idx > 0 && rawInput[idx] != ' ' && rawInput[idx - 1] != ' ') {
                    append(' ')
                }
                val glyph = tokens.getOrElse(idx) { rawInput[idx].toString() }
                append(glyph)
                val isLetter = rawInput[idx] in 'A'..'Z' || rawInput[idx] in 'a'..'z'
                if (isLetter || glyph.trim().isNotEmpty()) {
                    if (isLetter && safeUnderline.isNotEmpty()) {
                        // Avoid stacking center arrow directly over an existing stroke overlay
                        val effectiveUnderline = if ('\u20EA' in safeUnderline && hasOverlayStroke(glyph)) {
                            "\uABED"
                        } else safeUnderline
                        append(effectiveUnderline)
                    }
                    val crown = crownsByIndex[idx]
                    if (!crown.isNullOrEmpty()) append(crown)
                }
            }
        }
        val cleanIntro = intro.trim()
        val cleanOutro = outro.trim()
        val cleanEmoji = frameEmoji.trim()

        // Blend optional emoji organically inside the intro instead of wrapping both sides
        val blendedIntro = when {
            cleanEmoji.isEmpty() -> cleanIntro
            cleanIntro.isEmpty() -> "$cleanEmoji ˖ ࣪ ‹"
            hasEmoji(cleanIntro) -> cleanIntro
            cleanIntro.startsWith("⎯") || cleanIntro.startsWith("⟶") -> "$cleanIntro$cleanEmoji"
            else -> "$cleanEmoji $cleanIntro"
        }

        return buildString {
            if (blendedIntro.isNotEmpty()) {
                append(blendedIntro)
                if (safeUnderline.isEmpty()) append(' ')
            }
            append(body)
            if (cleanOutro.isNotEmpty()) {
                if (safeUnderline.isEmpty()) append(' ')
                append(cleanOutro)
            }
        }
    }

    /** Intelligently selects the ideal anchor letter(s) so crowns sit like jewels without colliding into composites. */
    private fun dressTelegramWord(
        rawInput: String,
        tokens: List<String>,
        crowns: List<String>,
        rng: Random,
        underlineMark: String?,
        flairCount: Int = 1,
        spaced: Boolean = false
    ): String {
        val letterIndices = rawInput.mapIndexedNotNull { idx, ch ->
            if (ch in 'A'..'Z' || ch in 'a'..'z') idx else null
        }
        if (letterIndices.isEmpty()) return tokens.joinToString("")

        // Prefer compact, cleanly-crowned anchors without tall 2-char loops or top halo rings/bars
        val idealCrownSlots = letterIndices.filter { idx ->
            val t = tokens.getOrElse(idx) { "" }
            !isHeavyComposite(t) && !isWordBoundary(rawInput, idx) && '\u030A' !in t && '\u0304' !in t
        }.ifEmpty { letterIndices }

        val n = idealCrownSlots.size
        val primaryCrownIdx = when {
            n >= 3 -> idealCrownSlots[(n / 2).coerceIn(0, n - 1)]
            n >= 2 -> idealCrownSlots[1]
            else -> idealCrownSlots[0]
        }
        val secondaryCrownIdx = if (letterIndices.size >= 8 && n >= 4) {
            idealCrownSlots.firstOrNull { it != primaryCrownIdx && kotlin.math.abs(it - primaryCrownIdx) >= 3 } ?: -1
        } else -1

        val primaryCrown = crowns[rng.nextInt(crowns.size)]
        val secondaryCrown = crowns[rng.nextInt(crowns.size)]

        val actualFlairBudget = if (letterIndices.size <= 4) minOf(flairCount, 1) else flairCount
        val flairCandidates = letterIndices.filter { idx ->
            idx != primaryCrownIdx && idx != secondaryCrownIdx &&
                !isHeavyComposite(tokens.getOrElse(idx) { "" }) &&
                '\u030A' !in tokens.getOrElse(idx) { "" }
        }
        val flairSlots = flairCandidates.shuffled(rng).take(actualFlairBudget).toSet()

        return buildString(rawInput.length * 6) {
            tokens.forEachIndexed { idx, glyph ->
                if (spaced && idx > 0 && rawInput[idx] != ' ' && rawInput[idx - 1] != ' ') {
                    append(' ')
                }
                append(glyph)
                val isLetter = rawInput[idx] in 'A'..'Z' || rawInput[idx] in 'a'..'z'
                if (isLetter) {
                    if (underlineMark != null) {
                        val effectiveUnderline = if ('\u20EA' in underlineMark && hasOverlayStroke(glyph)) {
                            "\uABED"
                        } else underlineMark
                        append(effectiveUnderline)
                    }
                    when (idx) {
                        primaryCrownIdx -> append(primaryCrown)
                        secondaryCrownIdx -> append(secondaryCrown)
                        in flairSlots -> append(subtleFlairs[rng.nextInt(subtleFlairs.size)])
                    }
                }
            }
        }
    }

    /** Infers the user's intended vibe from keywords, characters, and name rhythm. */
    fun detectMood(rawInput: String): MoodTone {
        val lower = rawInput.lowercase()
        val royalHints = listOf("king", "queen", "prince", "princess", "raja", "rani", "nawab", "sultan", "malik", "boss", "don", "vip", "pro", "legend", "khan", "badshah", "thakur", "crown", "empire")
        val darkHints = listOf("dark", "devil", "demon", "shadow", "ghost", "killer", "psycho", "toxic", "dead", "blood", "alone", "broken", "pain", "sad", "wolf", "beast", "venom", "sniper", "hunter", "itachi", "uchiha", "villain", "mafia", "reaper", "rogue", "savage")
        val aestheticHints = listOf("love", "baby", "cutie", "cute", "angel", "pari", "rose", "flower", "moon", "star", "sky", "dream", "honey", "sweet", "jaan", "ishq", "heart", "doll", "zoya", "aliya", "priya", "nisha", "ayesha", "sana", "diya", "meenu", "siya", "kiara", "anaya", "tanya", "sneha", "pooja", "riya", "sona")
        val devotionalHints = listOf("mahadev", "shiva", "krishna", "radha", "ram", "allah", "bismillah", "dua", "sabr", "peace", "sufi", "rooh", "sukoon")

        return when {
            royalHints.any { it in lower } -> MoodTone.ROYAL
            darkHints.any { it in lower } -> MoodTone.DARK
            devotionalHints.any { it in lower } -> MoodTone.DEVOTIONAL
            aestheticHints.any { it in lower } -> MoodTone.AESTHETIC
            rawInput.any { it.isDigit() || it == '_' || it == '.' } || rawInput.count { it.isLetter() } <= 3 -> MoodTone.CYBER
            else -> MoodTone.BALANCED
        }
    }

    private fun mixEmojiIntoIntro(introStem: String, emoji: String, variant: Int): String = when (variant % 4) {
        0 -> "$emoji ${introStem.trim()}"
        1 -> "${introStem.trim()}$emoji "
        2 -> "⎯꯭̽${emoji}꯭"
        else -> "${emoji}⃝⃪ "
    }

    private fun joinIntroWord(intro: String, word: String): String {
        if (intro.isEmpty()) return word
        if (intro.endsWith(' ') || intro.endsWith("꯭") || intro.endsWith("𓆩") ||
            intro.endsWith("͢") || intro.endsWith("᪲") || intro.endsWith("݇") || intro.endsWith("𝆬") || intro.endsWith("ໍ")
        ) {
            return "$intro$word"
        }
        return "$intro $word"
    }

    fun generateStyles(
        rawInput: String,
        intros: List<String> = emptyList(),
        outros: List<String> = emptyList(),
        crowns: List<String> = emptyList(),
        @Suppress("UNUSED_PARAMETER") stars: List<String> = emptyList(),
        @Suppress("UNUSED_PARAMETER") alphabet: Map<String, List<String>> = emptyMap(),
        seed: Int = 0
    ): List<StyledNameResult> {
        val input = rawInput.trim().ifEmpty { "Sahil" }
        val letterCount = input.count { it in 'A'..'Z' || it in 'a'..'z' }
        val isShort = letterCount <= 6
        val isMedium = letterCount in 7..11
        val isLong = letterCount >= 12

        val mood = detectMood(input)
        val palette = moodEmojis.getValue(mood)
        val crownPool = safeCrowns(crowns)
        val introPool = extractCleanIntroPool(intros, allowEmoji = false)
        val outroPool = extractCleanOutroPool(outros, allowEmoji = false)

        val rng = Random(seed.toLong() + input.hashCode().toLong())

        fun nextMoodEmoji(): String = palette[rng.nextInt(palette.size)]
        fun nextPureIntro(): String = when {
            isLong -> cleanIntros[rng.nextInt(cleanIntros.size)]
            isMedium -> compactIntroStems[rng.nextInt(compactIntroStems.size)]
            else -> pureIntros[rng.nextInt(pureIntros.size)]
        }
        fun nextPureOutro(): String = when {
            isLong -> ""
            isMedium -> cleanOutros[rng.nextInt(cleanOutros.size)]
            else -> pureOutros[rng.nextInt(pureOutros.size)]
        }
        fun nextMixedIntro(): String = mixEmojiIntoIntro(
            introPool[rng.nextInt(introPool.size)],
            nextMoodEmoji(),
            rng.nextInt(4)
        )

        val calligraphicDuo = tokensForPreset(input, "Calligraphic Duo")
        val phantomSlash = tokensForPreset(input, "Phantom Slash")
        val miaoSkyline = tokensForPreset(input, "Miao Skyline")
        val nordicGlyph = tokensForPreset(input, "Nordic Glyph")
        val vipBlend = tokensForPreset(input, "VIP Mix")
        val greekVelvet = tokensForPreset(input, "Greek Velvet")
        val boldItalic = tokensForPreset(input, "Sans Italic")
        val boldSerif = tokensForPreset(input, "Bold Serif")
        val smallCaps = tokensForPreset(input, "Small Caps")

        val allStyles = mutableListOf<Pair<MoodTone, StyledNameResult>>()

        // 1. Signature Calligraphic Duo — Pure Calligraphy (Zero Emoji)
        val word1 = dressTelegramWord(input, calligraphicDuo, crownPool, rng, "\uABED", flairCount = 1)
        allStyles += MoodTone.ROYAL to StyledNameResult(
            "Imperial Calligraphic Duo",
            if (isLong) "˖ ࣪ $word1" else "𝁛𑪖᪲$word1𝆭𑪖𝁠"
        )

        // 2. Calligraphic Duo + Emoji Mixed in Intro
        val word2 = dressTelegramWord(input, calligraphicDuo, crownPool, rng, "\uABED", flairCount = 1)
        allStyles += MoodTone.AESTHETIC to StyledNameResult(
            "Velvet Halo Calligraphy",
            if (isLong) "${nextMoodEmoji()} $word2" else "${joinIntroWord(nextMixedIntro(), word2)} 𝆺꯭𝅥࿐"
        )

        // 3. Phantom Slash — Edgy Crossed Blade (Intro-mixed emoji)
        val word3 = dressTelegramWord(input, phantomSlash, crownPool, rng, "\uABED", flairCount = 1)
        allStyles += MoodTone.DARK to StyledNameResult(
            "Phantom Slash Edition",
            if (isLong) "${nextMoodEmoji()} $word3" else "${joinIntroWord(nextMixedIntro(), word3)} ${nextPureOutro()}"
        )

        // 4. Phantom Slash — Pure Shadow Mirror (No Emoji)
        val word4 = dressTelegramWord(input, phantomSlash, crownPool, rng, "\u20EA\uABED", flairCount = 0)
        allStyles += MoodTone.DARK to StyledNameResult(
            "Obsidian Strike Rune",
            if (isLong) "⎯̽ $word4" else "⟶̽𓆩$word4𝁘⃪꯭⃛𓆪"
        )

        // 5. Miao Skyline — Authentic Rare Script + Single Trailing Drop
        val word5 = dressTelegramWord(input, miaoSkyline, crownPool, rng, "\uABED", flairCount = 1)
        allStyles += MoodTone.AESTHETIC to StyledNameResult(
            "Miao Skyline VIP",
            if (isLong) "$word5 ${nextMoodEmoji()}" else "${joinIntroWord(nextPureIntro(), word5)}⤸͢${nextMoodEmoji()}"
        )

        // 6. Miao Skyline — Pure Whisper (No Emoji)
        val word6 = dressTelegramWord(input, miaoSkyline, crownPool, rng, null, flairCount = 1)
        allStyles += MoodTone.BALANCED to StyledNameResult(
            "Whisper Skyline Script",
            if (isLong) "˖ ࣪ $word6 ࣪ ˖" else "𝁛݇ $word6 𖥔 ࣪ ᥫ᭡"
        )

        // 7. Nordic Glyph — Clean Cyber Frame (Intro Emoji)
        val word7 = dressTelegramWord(input, nordicGlyph, crownPool, rng, "\uABED", flairCount = 0)
        allStyles += MoodTone.CYBER to StyledNameResult(
            "Nordic Rune Crown",
            if (isLong) "${nextMoodEmoji()} $word7" else joinIntroWord(nextMixedIntro(), word7)
        )

        // 8. Nordic Glyph — Clean Esports Tag (Zero Emoji)
        val word8 = dressTelegramWord(input, nordicGlyph, crownPool, rng, null, flairCount = 0)
        allStyles += MoodTone.CYBER to StyledNameResult(
            "Minimal Gamer Tag",
            "⌜ $word8 ⌝"
        )

        // 9. VIP Mix — Royal Intro-Mixed Feather
        val word9 = dressTelegramWord(input, vipBlend, crownPool, rng, "\u20EA\uABED", flairCount = 1)
        allStyles += MoodTone.ROYAL to StyledNameResult(
            "Royal Velvet Monarch",
            if (isLong) "${nextMoodEmoji()} $word9" else "${joinIntroWord(nextMixedIntro(), word9)} ${nextPureOutro()}"
        )

        // 10. Greek Velvet — Soft Floating Calligraphy
        val word10 = dressTelegramWord(input, greekVelvet, crownPool, rng, "\uABED", flairCount = 1)
        val serenityIcon = if (mood == MoodTone.DARK) "🖤" else "🕊️"
        allStyles += MoodTone.DEVOTIONAL to StyledNameResult(
            "Serenity Velvet Curve",
            if (isLong) "$word10 𓂃" else "$serenityIcon ˖ ࣪ ‹ $word10 𓂃."
        )

        // 11. Sans Italic — Signature Arrow Flow (Zero Emoji)
        val word11 = dressTelegramWord(input, boldItalic, crownPool, rng, "\uABED", flairCount = 1)
        allStyles += MoodTone.BALANCED to StyledNameResult(
            "Silk Italic Flow",
            if (isLong) "⎯꯭ $word11" else "⎯꯭̽$word11𝆺꯭𝅥⎯"
        )

        // 12. Bold Serif — Sovereign Crest (Intro Emoji Only)
        val word12 = dressTelegramWord(input, boldSerif, crownPool, rng, "\uABED", flairCount = 0)
        allStyles += MoodTone.ROYAL to StyledNameResult(
            "Sovereign Crest Serif",
            if (isLong) "${nextMoodEmoji()} $word12" else "${joinIntroWord(nextMixedIntro(), word12)} ⎯̽⟶"
        )

        // 13. Small Caps — Spaced Luxury (No Underline, Clean Edge)
        val useSpaced = isShort
        val word13 = dressTelegramWord(input, smallCaps, crownPool, rng, null, flairCount = 0, spaced = useSpaced)
        allStyles += MoodTone.BALANCED to StyledNameResult(
            "Executive Clean Caps",
            if (isLong) "˖ $word13 ˖" else "${nextPureIntro()} $word13 ${nextPureOutro()}".trim()
        )

        // 14. Pure Calligraphic Crown (Zero Intro/Outro Clutter — Focus on Letterforms)
        val altFont = when (mood) {
            MoodTone.DARK -> phantomSlash
            MoodTone.AESTHETIC -> miaoSkyline
            MoodTone.CYBER -> nordicGlyph
            else -> calligraphicDuo
        }
        val word14 = dressTelegramWord(input, altFont, crownPool, rng, null, flairCount = 1)
        allStyles += mood to StyledNameResult(
            "Pure Crowned Letterform",
            if (rng.nextInt(3) == 0) "$word14 ${nextMoodEmoji()}" else word14
        )

        // Rank styles so tones matching the user's inferred mood float cleanly to the top!
        val prioritized = if (mood == MoodTone.BALANCED) {
            allStyles.map { it.second }
        } else {
            val matching = allStyles.filter { it.first == mood }.map { it.second }
            val others = allStyles.filter { it.first != mood }.map { it.second }
            matching + others
        }

        return prioritized
    }
}
