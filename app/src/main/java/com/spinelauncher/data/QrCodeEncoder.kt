package com.spinelauncher.data

/**
 * Pure-Kotlin, zero-dependency ISO/IEC 18004 Byte-mode QR Code encoder (Error Correction Level L,
 * Versions 1..10 supporting up to 271 UTF-8 bytes).
 * Produces 100% standard scannable QR codes for Spine Setup sharing without external dependencies.
 */
object QrCodeEncoder {

    data class QrMatrix(
        val version: Int,
        val size: Int,
        val modules: BooleanArray
    ) {
        operator fun get(x: Int, y: Int): Boolean = modules[y * size + x]
    }

    // ISO/IEC 18004 Table 9 for Error Correction Level L (Versions 1..10):
    // Triple(totalDataCodewords, ecCodewordsPerBlock, Pair(group1Blocks, group2Blocks))
    private data class VersionSpec(
        val version: Int,
        val totalCodewords: Int,
        val dataCodewords: Int,
        val ecPerBlock: Int,
        val group1Blocks: Int,
        val group1DataCw: Int,
        val group2Blocks: Int,
        val group2DataCw: Int,
        val alignmentCenters: IntArray
    )

    private val VERSION_SPECS = listOf(
        VersionSpec(1, 26, 19, 7, 1, 19, 0, 0, intArrayOf()),
        VersionSpec(2, 44, 34, 10, 1, 34, 0, 0, intArrayOf(6, 18)),
        VersionSpec(3, 70, 55, 15, 1, 55, 0, 0, intArrayOf(6, 22)),
        VersionSpec(4, 100, 80, 20, 1, 80, 0, 0, intArrayOf(6, 26)),
        VersionSpec(5, 134, 108, 26, 1, 108, 0, 0, intArrayOf(6, 30)),
        VersionSpec(6, 172, 136, 18, 2, 68, 0, 0, intArrayOf(6, 34)),
        VersionSpec(7, 196, 156, 20, 2, 78, 0, 0, intArrayOf(6, 22, 38)),
        VersionSpec(8, 242, 194, 24, 2, 97, 0, 0, intArrayOf(6, 24, 42)),
        VersionSpec(9, 292, 232, 30, 2, 116, 0, 0, intArrayOf(6, 26, 46)),
        VersionSpec(10, 346, 274, 18, 2, 68, 2, 69, intArrayOf(6, 28, 50))
    )

    // Precomputed 15-bit format strings for Level L (01) and masks 0..7 (ISO/IEC 18004 Annex C)
    private val FORMAT_INFO_L = intArrayOf(
        0x77C4, 0x72F3, 0x7DAA, 0x789D, 0x662F, 0x6318, 0x6C41, 0x6976
    )

    // Precomputed 18-bit version info strings for Versions 7..10 (ISO/IEC 18004 Annex D)
    private val VERSION_INFO = mapOf(
        7 to 0x07C94,
        8 to 0x085BC,
        9 to 0x09A99,
        10 to 0x0A4D3
    )

    // GF(256) exp/log tables with primitive polynomial x^8 + x^4 + x^3 + x^2 + 1 (0x11D)
    private val GF_EXP = IntArray(512)
    private val GF_LOG = IntArray(256)

    init {
        var v = 1
        for (i in 0 until 255) {
            GF_EXP[i] = v
            GF_LOG[v] = i
            v = v shl 1
            if (v and 0x100 != 0) v = v xor 0x11D
        }
        for (i in 255 until 512) {
            GF_EXP[i] = GF_EXP[i - 255]
        }
    }

    fun encode(text: String): QrMatrix {
        val payload = text.toByteArray(Charsets.UTF_8)
        val spec = selectVersion(payload.size)
        val dataCodewords = buildDataCodewords(payload, spec)
        val fullCodewords = interleaveWithEcc(dataCodewords, spec)

        val size = 17 + 4 * spec.version
        val isFunction = BooleanArray(size * size)
        val baseModules = BooleanArray(size * size)

        drawFunctionPatterns(baseModules, isFunction, spec, size)
        placeDataBits(baseModules, isFunction, fullCodewords, size)

        var bestMask = 0
        var bestPenalty = Int.MAX_VALUE
        var bestModules = baseModules
        for (mask in 0..7) {
            val candidate = baseModules.copyOf()
            applyMask(candidate, isFunction, size, mask)
            drawFormatBits(candidate, size, FORMAT_INFO_L[mask])
            val penalty = computePenalty(candidate, size)
            if (penalty < bestPenalty) {
                bestPenalty = penalty
                bestMask = mask
                bestModules = candidate
            }
        }
        // Ensure format bits match winning mask
        drawFormatBits(bestModules, size, FORMAT_INFO_L[bestMask])
        return QrMatrix(version = spec.version, size = size, modules = bestModules)
    }

    private fun selectVersion(byteCount: Int): VersionSpec {
        for (spec in VERSION_SPECS) {
            val countBits = if (spec.version <= 9) 8 else 16
            val neededBits = 4 + countBits + byteCount * 8
            if (neededBits <= spec.dataCodewords * 8) {
                return spec
            }
        }
        return VERSION_SPECS.last()
    }

    private fun buildDataCodewords(payload: ByteArray, spec: VersionSpec): ByteArray {
        val maxBytes = spec.dataCodewords
        val countBits = if (spec.version <= 9) 8 else 16
        val safeLen = payload.size.coerceAtMost((maxBytes * 8 - 4 - countBits) / 8)
        val bits = ArrayList<Boolean>(maxBytes * 8)

        fun appendBits(value: Int, length: Int) {
            for (i in length - 1 downTo 0) {
                bits.add(((value ushr i) and 1) != 0)
            }
        }

        // Byte mode indicator = 0100
        appendBits(0b0100, 4)
        appendBits(safeLen, countBits)
        for (i in 0 until safeLen) {
            appendBits(payload[i].toInt() and 0xFF, 8)
        }
        // Terminator (up to 4 zero bits)
        val capacityBits = maxBytes * 8
        val terminatorLen = minOf(4, capacityBits - bits.size)
        appendBits(0, terminatorLen)
        // Pad to byte boundary
        while (bits.size % 8 != 0) bits.add(false)
        // Alternating pad codewords 0xEC, 0x11
        var padToggle = true
        while (bits.size < capacityBits) {
            appendBits(if (padToggle) 0xEC else 0x11, 8)
            padToggle = !padToggle
        }

        val out = ByteArray(maxBytes)
        for (i in 0 until maxBytes) {
            var b = 0
            for (j in 0 until 8) {
                b = (b shl 1) or if (bits[i * 8 + j]) 1 else 0
            }
            out[i] = b.toByte()
        }
        return out
    }

    private fun interleaveWithEcc(data: ByteArray, spec: VersionSpec): ByteArray {
        val dataBlocks = ArrayList<ByteArray>()
        val eccBlocks = ArrayList<ByteArray>()
        val gen = rsGeneratorPoly(spec.ecPerBlock)
        var offset = 0

        for (i in 0 until spec.group1Blocks) {
            val block = data.copyOfRange(offset, offset + spec.group1DataCw)
            offset += spec.group1DataCw
            dataBlocks.add(block)
            eccBlocks.add(rsComputeEcc(block, gen, spec.ecPerBlock))
        }
        for (i in 0 until spec.group2Blocks) {
            val block = data.copyOfRange(offset, offset + spec.group2DataCw)
            offset += spec.group2DataCw
            dataBlocks.add(block)
            eccBlocks.add(rsComputeEcc(block, gen, spec.ecPerBlock))
        }

        val out = ByteArray(spec.totalCodewords)
        var idx = 0
        val maxDataLen = maxOf(spec.group1DataCw, spec.group2DataCw)
        for (col in 0 until maxDataLen) {
            for (block in dataBlocks) {
                if (col < block.size) out[idx++] = block[col]
            }
        }
        for (col in 0 until spec.ecPerBlock) {
            for (ecc in eccBlocks) {
                out[idx++] = ecc[col]
            }
        }
        return out
    }

    private fun gfMul(a: Int, b: Int): Int {
        if (a == 0 || b == 0) return 0
        return GF_EXP[GF_LOG[a] + GF_LOG[b]]
    }

    private fun rsGeneratorPoly(degree: Int): IntArray {
        var poly = intArrayOf(1)
        for (i in 0 until degree) {
            val next = IntArray(poly.size + 1)
            val root = GF_EXP[i]
            for (j in poly.indices) {
                next[j] = next[j] xor poly[j]
                next[j + 1] = next[j + 1] xor gfMul(poly[j], root)
            }
            poly = next
        }
        return poly
    }

    private fun rsComputeEcc(data: ByteArray, gen: IntArray, ecLen: Int): ByteArray {
        val rem = IntArray(ecLen)
        for (b in data) {
            val factor = (b.toInt() and 0xFF) xor rem[0]
            for (i in 0 until ecLen - 1) {
                rem[i] = rem[i + 1] xor gfMul(gen[i + 1], factor)
            }
            rem[ecLen - 1] = gfMul(gen[ecLen], factor)
        }
        return ByteArray(ecLen) { rem[it].toByte() }
    }

    private fun drawFunctionPatterns(
        modules: BooleanArray,
        isFunction: BooleanArray,
        spec: VersionSpec,
        size: Int
    ) {
        fun setFn(x: Int, y: Int, dark: Boolean) {
            if (x in 0 until size && y in 0 until size) {
                modules[y * size + x] = dark
                isFunction[y * size + x] = true
            }
        }

        // Finder patterns + 1-module white separators
        fun drawFinder(cx: Int, cy: Int) {
            for (dy in -4..4) {
                for (dx in -4..4) {
                    val dist = maxOf(kotlin.math.abs(dx), kotlin.math.abs(dy))
                    val dark = dist != 2 && dist != 4
                    setFn(cx + dx, cy + dy, dark)
                }
            }
        }
        drawFinder(3, 3)
        drawFinder(size - 4, 3)
        drawFinder(3, size - 4)

        // Timing patterns
        for (i in 8 until size - 8) {
            val dark = (i % 2) == 0
            if (!isFunction[6 * size + i]) setFn(i, 6, dark)
            if (!isFunction[i * size + 6]) setFn(6, i, dark)
        }

        // Alignment patterns (Versions 2..10)
        val centers = spec.alignmentCenters
        for (cy in centers) {
            for (cx in centers) {
                val overlapsFinder =
                    (cx == centers.first() && cy == centers.first()) ||
                        (cx == centers.last() && cy == centers.first()) ||
                        (cx == centers.first() && cy == centers.last())
                if (overlapsFinder) continue
                for (dy in -2..2) {
                    for (dx in -2..2) {
                        val dist = maxOf(kotlin.math.abs(dx), kotlin.math.abs(dy))
                        setFn(cx + dx, cy + dy, dist != 1)
                    }
                }
            }
        }

        // Dark module
        setFn(8, size - 8, true)

        // Reserve format info strips
        for (i in 0..8) {
            if (i != 6) {
                isFunction[8 * size + i] = true
                isFunction[i * size + 8] = true
            }
        }
        for (i in 0..7) {
            isFunction[8 * size + (size - 1 - i)] = true
            if (i < 7) isFunction[(size - 1 - i) * size + 8] = true
        }

        // Version info blocks (Versions 7..10)
        val vBits = VERSION_INFO[spec.version]
        if (vBits != null) {
            for (i in 0 until 18) {
                val dark = ((vBits ushr i) and 1) != 0
                val a = size - 11 + (i % 3)
                val b = i / 3
                setFn(a, b, dark)
                setFn(b, a, dark)
            }
        }
    }

    private fun placeDataBits(
        modules: BooleanArray,
        isFunction: BooleanArray,
        codewords: ByteArray,
        size: Int
    ) {
        var bitIndex = 0
        val totalBits = codewords.size * 8
        var upward = true
        var right = size - 1
        while (right >= 1) {
            if (right == 6) right-- // skip vertical timing column
            for (step in 0 until size) {
                val y = if (upward) size - 1 - step else step
                for (dx in 0..1) {
                    val x = right - dx
                    val idx = y * size + x
                    if (!isFunction[idx]) {
                        val dark = if (bitIndex < totalBits) {
                            val cw = codewords[bitIndex ushr 3].toInt() and 0xFF
                            ((cw ushr (7 - (bitIndex and 7))) and 1) != 0
                        } else {
                            false
                        }
                        modules[idx] = dark
                        bitIndex++
                    }
                }
            }
            upward = !upward
            right -= 2
        }
    }

    private fun applyMask(
        modules: BooleanArray,
        isFunction: BooleanArray,
        size: Int,
        mask: Int
    ) {
        for (y in 0 until size) {
            for (x in 0 until size) {
                val idx = y * size + x
                if (isFunction[idx]) continue
                val invert = when (mask) {
                    0 -> (x + y) % 2 == 0
                    1 -> y % 2 == 0
                    2 -> x % 3 == 0
                    3 -> (x + y) % 3 == 0
                    4 -> ((y / 2) + (x / 3)) % 2 == 0
                    5 -> ((x * y) % 2) + ((x * y) % 3) == 0
                    6 -> (((x * y) % 2) + ((x * y) % 3)) % 2 == 0
                    else -> (((x + y) % 2) + ((x * y) % 3)) % 2 == 0
                }
                if (invert) modules[idx] = !modules[idx]
            }
        }
    }

    private fun drawFormatBits(modules: BooleanArray, size: Int, formatBits: Int) {
        fun bit(i: Int): Boolean = ((formatBits ushr i) and 1) != 0
        // Copy 1: around top-left finder (bits 14..0)
        for (i in 0..5) modules[8 * size + i] = bit(14 - i)
        modules[8 * size + 7] = bit(8)
        modules[8 * size + 8] = bit(7)
        modules[7 * size + 8] = bit(6)
        for (i in 9..14) modules[(14 - i) * size + 8] = bit(14 - i)

        // Copy 2: top-right & bottom-left
        for (i in 0..6) modules[(size - 1 - i) * size + 8] = bit(14 - i)
        for (i in 7..14) modules[8 * size + (size - 15 + i)] = bit(14 - i)
    }

    private fun computePenalty(modules: BooleanArray, size: Int): Int {
        var score = 0
        // Rule 1: adjacent modules in row/col with same color
        for (y in 0 until size) {
            var runLen = 1
            var prev = modules[y * size]
            for (x in 1 until size) {
                val cur = modules[y * size + x]
                if (cur == prev) {
                    runLen++
                } else {
                    if (runLen >= 5) score += 3 + (runLen - 5)
                    prev = cur
                    runLen = 1
                }
            }
            if (runLen >= 5) score += 3 + (runLen - 5)
        }
        for (x in 0 until size) {
            var runLen = 1
            var prev = modules[x]
            for (y in 1 until size) {
                val cur = modules[y * size + x]
                if (cur == prev) {
                    runLen++
                } else {
                    if (runLen >= 5) score += 3 + (runLen - 5)
                    prev = cur
                    runLen = 1
                }
            }
            if (runLen >= 5) score += 3 + (runLen - 5)
        }
        // Rule 2: 2x2 blocks of same color
        for (y in 0 until size - 1) {
            for (x in 0 until size - 1) {
                val c = modules[y * size + x]
                if (c == modules[y * size + x + 1] &&
                    c == modules[(y + 1) * size + x] &&
                    c == modules[(y + 1) * size + x + 1]
                ) {
                    score += 3
                }
            }
        }
        // Rule 4: dark/light balance
        var dark = 0
        for (m in modules) if (m) dark++
        val total = size * size
        val k = kotlin.math.abs(dark * 20 - total * 10) / total
        score += k * 10
        return score
    }
}
