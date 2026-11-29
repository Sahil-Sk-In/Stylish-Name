package com.sahil.namemaker.utils

import kotlin.random.Random

data class StyledNameResult(
    val styleName: String,
    val styledText: String
)

object NameStyler {

    private val defaultIntros = listOf(
        "⎯꯭̽𓆩♡", "⟶꯭̽𓆩", "⎯꯭̽👑", "𝆺𝅥⎯꯭🦋", "⎯꯭፝֟͡🖤", "𝆺⎯⎯꯭፝֟͡🍒꯭",
        "⎯꯭̽⸙𝆺꯭𝅥", "𓂃꯭̽✨", "𝁛꯭ ̽𓆩⃪꯭֯͢", "⎯⎯꯭̎𝆺꯭𝅥", "ᯓ꯭𓆰꯭𝅅༎꯭", "𓂋⃝꯭𝆺⃪𝅥"
    )
    private val defaultOutros = listOf(
        "𓆪꯭̽⎯", "𝆺꯭𝅥⎯̽♡", "꯭۪̋ᥫ᭡", "𝆺꯭𝅥⎯🦋", "𝆺꯭𝅥⎯🖤", "𓂃꯭̽🌸",
        "꯭᪳࿐", "⤸꯭̽⚡", "𓆪⃪͢⸙꯭⸼꯭", "⎯꯭̑⎯꯭̽⟶", "𓆪꯭᭄ꪾ٭", "𝆺꯭𝅥⎯⎯"
    )

    private val complexIntroStems = listOf(
        "⎯⎯꯭꯭̽ 𓆩꯭〬", "──⃜͢͢⃝꯭", "𝁛꯭ ̽𓆩⃪꯭֯͢", "⟶̽𓆩⃪꯭᷼", "᭼⎯᪵⎯꯭̽𝆺꯭𝅥",
        "ᯓ꯭𓆰꯭𝅅༎꯭", "𓂋⃝꯭𝆺⃪𝅥 ꯭ꠂ", "𝁘꯭❛°꯭𝆬", "⎯꯭̽⸙𝆺꯭𝅥", "𓆩꯭֟፝͡", "──ᰱ─꯭᳕", "⎯⎯꯭̎𝆺꯭𝅥"
    )
    private val complexOutroTails = listOf(
        "𝆺꯭𝅥⎯꯭̑⎯꯭̽⟶", "𓆪⃪͢⸙꯭⸼꯭", "𝆺꯭𝅥─⃝꯭⎯፝֟", "𓆪꯭᭄ꪾ٭꯭", "⃪꯭〬⃝̥̽͢⎯̽⎯",
        "𝆺꯭𝅥⎯꯭⎯⇾", "⃪꯭⸙⸖", "⎯꯭̽᪳͢𓂃", "𓆪꯭ꞏ꠆⤸", "𝁘⃪꯭⃛𓆪𝆬⎯⎯", "⎯꯭̽⟶", "𝆺꯭𝅥.࿐"
    )

    private val cleanIntros = listOf(
        "⇠̌𝁘︩", "ᯓ̽𓆰", "𓍼ໍ", "─𝁘︩︪", "𝁘۪❛", "⤹⌯", "𝁛𐫥", "⎯̽⸙", "𓂃⊹", "⌯𓆰"
    )
    private val cleanOutros = listOf(
        "//-", "›𓆪", "𓍢ִ໋", "‹⤹", "𝅃𝆺𝅥𓆪", "𝁜࡙", "࿐", "ꪳꪲ𓆪", "𓂃•", "⤹᭡"
    )

    private val defaultCrowns = listOf(
        "፝֟", "֟፞͡", "֟֗֯፝⃖⃗", "ᷱ᪳̇̇̇", "᪳̐", "፝֟᷍", "֟፝ؖ", "᪳̑", "֟፞ؖ⃩፝", "ᷱ᪳", "᪳̎", "֟፝͡", "᪳͆᪴", "ᷱ᷵"
    )

    private val telegramFlairs = listOf("͢", "𝆭", "𝆬", "𝆅", "᪳", "͠")
    private val defaultEmojis = listOf("🖤", "🦋", "💗", "⚡", "👑", "🕷️", "🌸", "💫", "🕊️", "🥀", "🍓", "✨", "🦇", "🌙")

    private val smallCapsUpper = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    private val smallCapsLower = "ᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛᴜᴠᴡxʏᴢ"

    val underlineOptions = listOf(
        "" to "None",
        "\uABED" to "꯭ Thin",
        "\u20EA" to "⃪ Arrow",
        "\u20EA\uABED" to "⃪꯭ Heavy",
        "\u035F" to "͟ Double"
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

    private val miaoSpecialLower = mapOf(
        'a' to "꘍", 'b' to "Ꮟ", 'c' to "ɕ", 'd' to "∂", 'e' to "𖾔", 'f' to "ƒ",
        'g' to "ԍ", 'h' to "ʜ", 'i' to "ᛧ", 'j' to "ʝ", 'k' to "ӄ", 'l' to "ɭ",
        'm' to "ϻ", 'n' to "𖾕", 'o' to "૰", 'p' to "թ", 'q' to "ǫ", 'r' to "៵",
        's' to "𖾗", 't' to "𖾓", 'u' to "᎑", 'v' to "ᴠ", 'w' to "ᤐ", 'x' to "𖾖",
        'y' to "ᵧ", 'z' to "ʑ"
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

    private fun mapBlend(input: String, map: Map<Char, String>, firstBold: Boolean = true): List<String> =
        input.mapIndexed { idx, ch ->
            when {
                firstBold && (idx == 0 || input.getOrNull(idx - 1) == ' ') && (ch in 'A'..'Z' || ch in 'a'..'z') ->
                    mapUnicodeRange(ch.uppercaseChar().toString(), 0x1D400, 0x1D41A)
                ch in 'A'..'Z' -> mapUnicodeRange(ch.toString(), 0x1D5A0, 0x1D5BA)
                map.containsKey(ch.lowercaseChar()) -> map.getValue(ch.lowercaseChar())
                else -> ch.toString()
            }
        }

    private fun mapSmallCapsTokens(input: String): List<String> =
        input.mapIndexed { idx, ch ->
            when {
                (idx == 0 || input.getOrNull(idx - 1) == ' ') && (ch in 'A'..'Z' || ch in 'a'..'z') ->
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
        "VIP Mix" -> mapBlend(input, telegramVipLower, firstBold = true)
        "Greek Velvet" -> mapBlend(input, greekVelvetLower, firstBold = true)
        "Miao Glow" -> mapBlend(input, miaoSpecialLower, firstBold = true)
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
                first !in 0x1F1E6..0x1F1FF // avoid splitting flag pairs across adjacent letters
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

    /** Combines two intro fragments + stem/crown filigree into an intricate multi-layer Telegram intro. */
    fun buildComplexIntro(intros: List<String>, stars: List<String>, rng: Random, allowEmoji: Boolean = true): String {
        val pool = intros.filter { it.isNotBlank() && "\u25CC" !in it && (allowEmoji || !hasEmoji(it)) }
            .ifEmpty { defaultIntros.filter { allowEmoji || !hasEmoji(it) } }
        val stem = complexIntroStems[rng.nextInt(complexIntroStems.size)]
        val part = pool[rng.nextInt(pool.size)].trim()
        val star = if (allowEmoji && stars.isNotEmpty() && rng.nextInt(3) == 0) {
            stars[rng.nextInt(stars.size)].trim()
        } else ""
        return when (rng.nextInt(3)) {
            0 -> if (!hasEmoji(part)) "$stem$part" else "$part$stem"
            1 -> {
                val part2 = pool[rng.nextInt(pool.size)].trim()
                val raw = "$part$part2"
                if (raw.length <= 18) raw else "$star$stem"
            }
            else -> "$star${complexIntroStems[rng.nextInt(complexIntroStems.size)]}"
        }.trim()
    }

    /** Combines two outro fragments + mirrored Telegram tails into an intricate multi-layer outro. */
    fun buildComplexOutro(outros: List<String>, stars: List<String>, rng: Random, allowEmoji: Boolean = true): String {
        val pool = outros.filter { it.isNotBlank() && "\u25CC" !in it && (allowEmoji || !hasEmoji(it)) }
            .ifEmpty { defaultOutros.filter { allowEmoji || !hasEmoji(it) } }
        val tail = complexOutroTails[rng.nextInt(complexOutroTails.size)]
        val part = pool[rng.nextInt(pool.size)].trim()
        val star = if (allowEmoji && stars.isNotEmpty() && rng.nextInt(3) == 0) {
            stars[rng.nextInt(stars.size)].trim()
        } else ""
        return when (rng.nextInt(3)) {
            0 -> "$part$tail"
            1 -> {
                val part2 = pool[rng.nextInt(pool.size)].trim()
                val raw = "$part$part2"
                if (raw.length <= 18) raw else "$tail$star"
            }
            else -> "${complexOutroTails[rng.nextInt(complexOutroTails.size)]}$star"
        }.trim()
    }

    fun generateComplexIntroList(intros: List<String>, stars: List<String>, count: Int = 24, seed: Int = 1): List<String> {
        val rng = Random(seed.toLong() + 901L)
        val generated = LinkedHashSet<String>()
        repeat(count * 3) {
            if (generated.size < count) {
                val candidate = buildComplexIntro(intros, stars, rng, allowEmoji = true)
                if (candidate.isNotBlank()) generated.add(candidate)
            }
        }
        intros.filter { it.isNotBlank() && "\u25CC" !in it }.forEach { generated.add(it.trim()) }
        return generated.toList()
    }

    fun generateComplexOutroList(outros: List<String>, stars: List<String>, count: Int = 24, seed: Int = 1): List<String> {
        val rng = Random(seed.toLong() + 902L)
        val generated = LinkedHashSet<String>()
        repeat(count * 3) {
            if (generated.size < count) {
                val candidate = buildComplexOutro(outros, stars, rng, allowEmoji = true)
                if (candidate.isNotBlank()) generated.add(candidate)
            }
        }
        outros.filter { it.isNotBlank() && "\u25CC" !in it }.forEach { generated.add(it.trim()) }
        return generated.toList()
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
        val body = buildString(rawInput.length * 6) {
            for (idx in rawInput.indices) {
                if (spaced && idx > 0 && rawInput[idx] != ' ' && rawInput[idx - 1] != ' ') {
                    append(' ')
                }
                val glyph = tokens.getOrElse(idx) { rawInput[idx].toString() }
                append(glyph)
                val isLetter = rawInput[idx] in 'A'..'Z' || rawInput[idx] in 'a'..'z'
                if (isLetter || glyph.trim().isNotEmpty()) {
                    if (isLetter && underlineMark.isNotEmpty()) append(underlineMark)
                    val crown = crownsByIndex[idx]
                    if (!crown.isNullOrEmpty()) append(crown)
                }
            }
        }
        val cleanIntro = intro.trim()
        val cleanOutro = outro.trim()
        val cleanEmoji = frameEmoji.trim()
        val core = buildString {
            if (cleanIntro.isNotEmpty()) {
                append(cleanIntro)
                if (cleanIntro.lastOrNull()?.isLetterOrDigit() == true || !hasEmoji(cleanIntro)) {
                    // keep flowing directly or tiny gap only if spaced
                }
            }
            if (cleanIntro.isNotEmpty() && !underlineMark.isNotEmpty()) append(' ')
            append(body)
            if (cleanOutro.isNotEmpty() && !underlineMark.isNotEmpty()) append(' ')
            if (cleanOutro.isNotEmpty()) append(cleanOutro)
        }
        return if (cleanEmoji.isNotEmpty()) "$cleanEmoji $core $cleanEmoji" else core
    }

    private fun dressTelegramWord(
        rawInput: String,
        tokens: List<String>,
        crowns: List<String>,
        rng: Random,
        underlineMark: String?,
        flairCount: Int = 2,
        spaced: Boolean = false
    ): String {
        val letterIndices = rawInput.mapIndexedNotNull { idx, ch ->
            if (ch in 'A'..'Z' || ch in 'a'..'z') idx else null
        }
        val n = letterIndices.size

        val primaryCrownIdx = when {
            n >= 4 -> letterIndices[(n / 2).coerceIn(1, n - 2)]
            n >= 2 -> letterIndices[1]
            n == 1 -> letterIndices[0]
            else -> -1
        }
        val secondaryCrownIdx = if (n >= 7) letterIndices[1] else -1

        val primaryCrown = crowns[rng.nextInt(crowns.size)]
        val secondaryCrown = crowns[rng.nextInt(crowns.size)]

        val flairCandidates = letterIndices.filter { it != primaryCrownIdx && it != secondaryCrownIdx }
        val flairSlots = flairCandidates.shuffled(rng).take(flairCount).toSet()

        return buildString(rawInput.length * 6) {
            tokens.forEachIndexed { idx, glyph ->
                if (spaced && idx > 0 && rawInput[idx] != ' ' && rawInput[idx - 1] != ' ') {
                    append(' ')
                }
                append(glyph)
                val isLetter = rawInput[idx] in 'A'..'Z' || rawInput[idx] in 'a'..'z'
                if (isLetter) {
                    when (idx) {
                        primaryCrownIdx -> append(primaryCrown)
                        secondaryCrownIdx -> append(secondaryCrown)
                        in flairSlots -> append(telegramFlairs[rng.nextInt(telegramFlairs.size)])
                    }
                    if (underlineMark != null) append(underlineMark)
                } else if (rawInput[idx] == ' ' && underlineMark != null && !spaced) {
                    append(underlineMark)
                }
            }
        }
    }

    private fun tightJoin(intro: String, word: String, outro: String): String {
        val cleanIntro = intro.trimEnd()
        val cleanOutro = outro.trimStart()
        return "$cleanIntro$word$cleanOutro"
    }

    fun generateStyles(
        rawInput: String,
        intros: List<String> = emptyList(),
        outros: List<String> = emptyList(),
        crowns: List<String> = emptyList(),
        stars: List<String> = emptyList(),
        @Suppress("UNUSED_PARAMETER") alphabet: Map<String, List<String>> = emptyMap(),
        seed: Int = 0
    ): List<StyledNameResult> {
        val input = rawInput.trim().ifEmpty { "Sahil" }
        val introPool = intros.filter { it.isNotBlank() && "\u25CC" !in it }.ifEmpty { defaultIntros }
        val outroPool = outros.filter { it.isNotBlank() && "\u25CC" !in it }.ifEmpty { defaultOutros }
        val crownPool = safeCrowns(crowns)
        val starPool = stars.filter { it.isNotBlank() && "\u25CC" !in it }

        val rng = Random(seed.toLong() + input.hashCode().toLong())

        fun pickComplexIntro(allowEmoji: Boolean) = buildComplexIntro(introPool, starPool, rng, allowEmoji)
        fun pickComplexOutro(allowEmoji: Boolean) = buildComplexOutro(outroPool, starPool, rng, allowEmoji)
        fun pickCleanIntro() = cleanIntros[rng.nextInt(cleanIntros.size)]
        fun pickCleanOutro() = cleanOutros[rng.nextInt(cleanOutros.size)]
        fun pickEmoji() = if (starPool.isNotEmpty() && rng.nextInt(3) == 0) {
            starPool[rng.nextInt(starPool.size)].trim()
        } else {
            defaultEmojis[rng.nextInt(defaultEmojis.size)]
        }

        val vipBlend = mapBlend(input, telegramVipLower, firstBold = true)
        val greekVelvet = mapBlend(input, greekVelvetLower, firstBold = true)
        val miaoGlow = mapBlend(input, miaoSpecialLower, firstBold = true)
        val boldItalic = mapRangeTokens(input, 0x1D63C, 0x1D656)
        val boldSerif = mapRangeTokens(input, 0x1D400, 0x1D41A)
        val fullwidth = mapRangeTokens(input, 0xFF21, 0xFF41)
        val smallCaps = mapSmallCapsTokens(input)

        val results = mutableListOf<StyledNameResult>()

        // 1..14: Authentic Telegram VIP Editions with tight intro/outro and unbroken underline
        val e1 = pickEmoji()
        val w1 = dressTelegramWord(input, vipBlend, crownPool, rng, "\uABED", 2)
        results.add(StyledNameResult("Complex VIP Crown", "$e1 ${tightJoin(pickComplexIntro(false), w1, pickComplexOutro(false))} $e1"))

        val w2 = dressTelegramWord(input, greekVelvet, crownPool, rng, "\u20EA\uABED", 1)
        results.add(StyledNameResult("Heavy Arrow Crown", tightJoin(pickComplexIntro(true), w2, pickComplexOutro(true))))

        val e3 = pickEmoji()
        val w3 = dressTelegramWord(input, boldItalic, crownPool, rng, "\uABED", 2)
        results.add(StyledNameResult("Sans Italic Royalty", "$e3 ${tightJoin(pickComplexIntro(false), w3, pickComplexOutro(false))} $e3"))

        val w4 = dressTelegramWord(input, miaoGlow, crownPool, rng, "\uABED", 2)
        results.add(StyledNameResult("Miao Complex Layer", tightJoin(pickComplexIntro(true), w4, pickComplexOutro(true))))

        val e5 = pickEmoji()
        val w5 = dressTelegramWord(input, fullwidth, crownPool, rng, "\uABED", 1)
        results.add(StyledNameResult("Fullwidth Glow Crown", "$e5 𓆩꯭֯${w5}⚡꯭𓆪꯭${pickComplexOutro(false).trimStart()} $e5"))

        val e6 = pickEmoji()
        val w6 = dressTelegramWord(input, boldSerif, crownPool, rng, "\uABED", 1)
        results.add(StyledNameResult("Bold Serif Crown", "$e6 ${tightJoin(pickComplexIntro(false), w6, pickComplexOutro(false))} $e6"))

        val w7 = dressTelegramWord(input, vipBlend, crownPool, rng, "\u20EA", 2)
        results.add(StyledNameResult("Double Flair Signature", tightJoin(pickCleanIntro(), w7, pickCleanOutro())))

        val e8 = pickEmoji()
        val w8 = dressTelegramWord(input, greekVelvet, crownPool, rng, "\uABED", 2)
        results.add(StyledNameResult("Channel Drop Style", "$e8 ${tightJoin(pickComplexIntro(false), w8, "")}⤸͢${pickComplexOutro(false).trimStart()} $e8"))

        val w9 = dressTelegramWord(input, boldItalic, crownPool, rng, "\u20EA\uABED", 1)
        results.add(StyledNameResult("Under-Arrow Luxury", tightJoin(pickComplexIntro(true), w9, pickComplexOutro(true))))

        val e10 = pickEmoji()
        val w10 = dressTelegramWord(input, smallCaps, crownPool, rng, "\uABED", 1)
        results.add(StyledNameResult("Compact Crown Ribbon", "$e10 ⎯⎯꯭̽${w10}𝆺꯭𝅥⎯⎯ $e10"))

        val e11 = pickEmoji()
        val w11 = dressTelegramWord(input, miaoGlow, crownPool, rng, "\uABED", 2)
        results.add(StyledNameResult("Winged Blade Crown", "$e11 𓆩꯭〬${w11}𓆪꯭ꪾ $e11"))

        val e12 = pickEmoji()
        val w12 = dressTelegramWord(input, greekVelvet, crownPool, rng, null, 1, spaced = true)
        results.add(StyledNameResult("Clean Crowned Vibe", "$e12 ${tightJoin(pickCleanIntro(), " $w12 ", pickCleanOutro())} $e12"))

        val e13 = pickEmoji()
        val w13 = dressTelegramWord(input, vipBlend, crownPool, rng, null, 2)
        results.add(StyledNameResult("Symbol Frame Crown", "$e13 ⌜ $w13 ⌝ $e13"))

        val e14 = pickEmoji()
        val w14 = dressTelegramWord(input, smallCaps, crownPool, rng, null, 1, spaced = true)
        results.add(StyledNameResult("Minimalist Crown Spaced", "$e14 ${pickCleanIntro()} $w14 ${pickCleanOutro()} $e14"))

        // 15..20: Dedicated Bio Frames, Cards & Quote Stylers (for Profiles & Bios)
        val tightBioWord = tightJoin(pickComplexIntro(false), dressTelegramWord(input, vipBlend, crownPool, rng, "\uABED", 1), pickComplexOutro(false))
        val italicBioWord = dressTelegramWord(input, boldItalic, crownPool, rng, "\uABED", 1)

        results.add(StyledNameResult("Aesthetic Bio Ribbon", "╭─── 𓆩♡𓆪 ───╮\n  ${tightBioWord}\n╰─── 𓆩♡𓆪 ───╯"))
        results.add(StyledNameResult("VIP Royal Bio Box", "╔══ ≪ 👑 ≫ ══╗\n  ${tightBioWord}\n╚══ ≪ 👑 ≫ ══╝"))
        results.add(StyledNameResult("Celestial Quote Bio", "❝ ${italicBioWord} ❞ 𓂃𝅄 ݂ ✧"))
        results.add(StyledNameResult("Social Bio Divider", "«─── « ⋅ʚ♡ɞ⋅ » ───»\n${tightBioWord}\n«─── « ⋅ʚ♡ɞ⋅ » ───»"))
        results.add(StyledNameResult("Star Ribbon Bio Banner", "ᯓ★ ${tightBioWord} 𝅅༎꯭"))
        results.add(StyledNameResult("Gothic Crown Bio Seal", "☠︎ ⎯⎯꯭̽ ${italicBioWord} ꯭̽⎯⎯ ☠︎"))

        return results
    }
}
