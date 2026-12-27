package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/**
 * Pure-Kotlin ISO/IEC 18004 QR Code encoder (Byte mode, ECC Level M, Versions 1..6).
 * Generates genuinely scannable QR codes with zero external dependencies.
 */
object QrCodeEncoder {

    private data class VersionSpec(
        val version: Int,
        val size: Int,
        val dataCodewords: Int,
        val ecCodewordsPerBlock: Int,
        val blocks: Int,
        val alignmentCenters: IntArray
    )

    // Exact ISO/IEC 18004 ECC Level M parameters for Versions 1..6
    private val versions = listOf(
        VersionSpec(1, 21, 16, 10, 1, intArrayOf()),
        VersionSpec(2, 25, 28, 16, 1, intArrayOf(6, 18)),
        VersionSpec(3, 29, 44, 26, 1, intArrayOf(6, 22)),
        VersionSpec(4, 33, 64, 18, 2, intArrayOf(6, 26)),
        VersionSpec(5, 37, 86, 24, 2, intArrayOf(6, 30)),
        VersionSpec(6, 41, 108, 16, 4, intArrayOf(6, 34))
    )

    // Precomputed GF(256) exp/log tables using primitive polynomial 0x11D
    private val gfExp = IntArray(512)
    private val gfLog = IntArray(256)

    init {
        var x = 1
        for (i in 0 until 255) {
            gfExp[i] = x
            gfLog[x] = i
            x = x shl 1
            if (x and 0x100 != 0) x = x xor 0x11D
        }
        for (i in 255 until 512) {
            gfExp[i] = gfExp[i - 255]
        }
    }

    private fun gfMul(a: Int, b: Int): Int =
        if (a == 0 || b == 0) 0 else gfExp[gfLog[a] + gfLog[b]]

    private fun rsGeneratorPoly(degree: Int): IntArray {
        var poly = intArrayOf(1)
        for (i in 0 until degree) {
            val next = IntArray(poly.size + 1)
            val root = gfExp[i]
            for (j in poly.indices) {
                next[j] = next[j] xor poly[j]
                next[j + 1] = next[j + 1] xor gfMul(poly[j], root)
            }
            poly = next
        }
        return poly
    }

    private fun rsRemainder(data: IntArray, ecCount: Int): IntArray {
        val gen = rsGeneratorPoly(ecCount)
        val buffer = IntArray(data.size + ecCount)
        System.arraycopy(data, 0, buffer, 0, data.size)
        for (i in data.indices) {
            val factor = buffer[i]
            if (factor != 0) {
                for (j in 1 until gen.size) {
                    buffer[i + j] = buffer[i + j] xor gfMul(gen[j], factor)
                }
            }
        }
        return buffer.copyOfRange(data.size, data.size + ecCount)
    }

    fun encode(text: String): Array<BooleanArray> {
        val rawBytes = text.toByteArray(Charsets.UTF_8)
        // Pick smallest version that fits Byte-mode header (4 + 8 = 12 bits) + payload bytes
        val spec = versions.firstOrNull { rawBytes.size + 2 <= it.dataCodewords } ?: versions.last()
        val payload = if (rawBytes.size + 2 > spec.dataCodewords) {
            rawBytes.copyOf(spec.dataCodewords - 2)
        } else {
            rawBytes
        }

        // Build bitstream
        val bits = ArrayList<Int>(spec.dataCodewords * 8)
        fun appendBits(value: Int, count: Int) {
            for (i in count - 1 downTo 0) {
                bits.add((value shr i) and 1)
            }
        }
        appendBits(0b0100, 4) // Byte mode
        appendBits(payload.size, 8) // Count for V1..V9
        for (b in payload) appendBits(b.toInt() and 0xFF, 8)
        val totalDataBits = spec.dataCodewords * 8
        val terminator = minOf(4, totalDataBits - bits.size)
        repeat(terminator) { bits.add(0) }
        while (bits.size % 8 != 0) bits.add(0)

        val dataCodewords = IntArray(spec.dataCodewords)
        var cwIndex = 0
        var bitPos = 0
        while (bitPos < bits.size && cwIndex < dataCodewords.size) {
            var byte = 0
            for (k in 0 until 8) {
                byte = (byte shl 1) or bits[bitPos + k]
            }
            dataCodewords[cwIndex++] = byte
            bitPos += 8
        }
        var padToggle = true
        while (cwIndex < dataCodewords.size) {
            dataCodewords[cwIndex++] = if (padToggle) 0xEC else 0x11
            padToggle = !padToggle
        }

        // Split into equal blocks (all V1..V6 ECC-M divide evenly!) and compute Reed-Solomon ECC
        val blockSize = spec.dataCodewords / spec.blocks
        val dataBlocks = Array(spec.blocks) { i ->
            dataCodewords.copyOfRange(i * blockSize, (i + 1) * blockSize)
        }
        val ecBlocks = Array(spec.blocks) { i ->
            rsRemainder(dataBlocks[i], spec.ecCodewordsPerBlock)
        }

        // Interleave data codewords, then EC codewords
        val finalStream = ArrayList<Int>(spec.dataCodewords + spec.blocks * spec.ecCodewordsPerBlock)
        for (i in 0 until blockSize) {
            for (b in 0 until spec.blocks) finalStream.add(dataBlocks[b][i])
        }
        for (i in 0 until spec.ecCodewordsPerBlock) {
            for (b in 0 until spec.blocks) finalStream.add(ecBlocks[b][i])
        }

        val allBits = BooleanArray(finalStream.size * 8)
        for (i in finalStream.indices) {
            val v = finalStream[i]
            for (k in 0 until 8) {
                allBits[i * 8 + k] = ((v shr (7 - k)) and 1) == 1
            }
        }

        // Construct base function-pattern matrix
        val n = spec.size
        val base = Array(n) { BooleanArray(n) }
        val reserved = Array(n) { BooleanArray(n) }

        fun setFunc(r: Int, c: Int, value: Boolean) {
            if (r in 0 until n && c in 0 until n) {
                base[r][c] = value
                reserved[r][c] = true
            }
        }

        fun drawFinder(top: Int, left: Int) {
            for (r in -1..7) {
                for (c in -1..7) {
                    val rr = top + r
                    val cc = left + c
                    if (rr !in 0 until n || cc !in 0 until n) continue
                    val inBox = r in 0..6 && c in 0..6
                    val dark = inBox && (
                        r == 0 || r == 6 || c == 0 || c == 6 || (r in 2..4 && c in 2..4)
                    )
                    setFunc(rr, cc, dark)
                }
            }
        }

        drawFinder(0, 0)
        drawFinder(0, n - 7)
        drawFinder(n - 7, 0)

        // Timing patterns
        for (i in 8 until n - 8) {
            setFunc(6, i, i % 2 == 0)
            setFunc(i, 6, i % 2 == 0)
        }

        // Alignment patterns
        val centers = spec.alignmentCenters
        for (cy in centers) {
            for (cx in centers) {
                if (reserved[cy][cx]) continue
                for (dr in -2..2) {
                    for (dc in -2..2) {
                        val dark = maxOf(abs(dr), abs(dc)) != 1
                        setFunc(cy + dr, cx + dc, dark)
                    }
                }
            }
        }

        // Dark module
        setFunc(4 * spec.version + 9, 8, true)

        // Reserve format info areas
        for (i in 0..8) {
            if (i != 6) {
                reserved[8][i] = true
                reserved[i][8] = true
            }
        }
        for (i in 0..7) {
            reserved[8][n - 1 - i] = true
        }
        for (i in 0..6) {
            reserved[n - 1 - i][8] = true
        }

        // Place data bits in zigzag column pairs
        var bitCursor = 0
        var col = n - 1
        var upward = true
        while (col > 0) {
            if (col == 6) col-- // Skip vertical timing pattern
            val rowRange = if (upward) (n - 1 downTo 0) else (0 until n)
            for (row in rowRange) {
                for (dc in 0..1) {
                    val cc = col - dc
                    if (!reserved[row][cc]) {
                        val bit = if (bitCursor < allBits.size) allBits[bitCursor++] else false
                        base[row][cc] = bit
                    }
                }
            }
            upward = !upward
            col -= 2
        }

        // Evaluate all 8 mask patterns and select lowest penalty
        var bestMatrix: Array<BooleanArray>? = null
        var bestPenalty = Int.MAX_VALUE
        for (mask in 0..7) {
            val candidate = Array(n) { r ->
                BooleanArray(n) { c ->
                    val v = base[r][c]
                    if (reserved[r][c]) v else if (maskMatch(mask, r, c)) !v else v
                }
            }
            applyFormatInfo(candidate, n, mask)
            val p = penalty(candidate, n)
            if (p < bestPenalty) {
                bestPenalty = p
                bestMatrix = candidate
            }
        }
        return bestMatrix ?: base
    }

    private fun maskMatch(mask: Int, r: Int, c: Int): Boolean = when (mask) {
        0 -> (r + c) % 2 == 0
        1 -> r % 2 == 0
        2 -> c % 3 == 0
        3 -> (r + c) % 3 == 0
        4 -> ((r / 2) + (c / 3)) % 2 == 0
        5 -> ((r * c) % 2) + ((r * c) % 3) == 0
        6 -> (((r * c) % 2) + ((r * c) % 3)) % 2 == 0
        else -> (((r + c) % 2) + ((r * c) % 3)) % 2 == 0
    }

    private fun formatBits(ecLevelBits: Int, mask: Int): Int {
        val data = (ecLevelBits shl 3) or mask
        var rem = data shl 10
        val poly = 0b10100110111
        for (i in 14 downTo 10) {
            if ((rem shr i) and 1 != 0) {
                rem = rem xor (poly shl (i - 10))
            }
        }
        return ((data shl 10) or rem) xor 0b101010000010010
    }

    private fun applyFormatInfo(m: Array<BooleanArray>, n: Int, mask: Int) {
        // ECC Level M = 00
        val bits = formatBits(0b00, mask)
        fun bit(i: Int): Boolean = ((bits shr i) and 1) == 1

        // Around top-left finder
        for (i in 0..5) m[8][i] = bit(14 - i)
        m[8][7] = bit(8)
        m[8][8] = bit(7)
        m[7][8] = bit(6)
        for (i in 9..14) m[14 - i][8] = bit(14 - i)

        // Around bottom-left & top-right finders
        for (i in 0..6) m[n - 1 - i][8] = bit(14 - i)
        for (i in 7..14) m[8][n - 15 + i] = bit(14 - i)
    }

    private fun penalty(m: Array<BooleanArray>, n: Int): Int {
        var score = 0
        // Rule 1: consecutive runs >= 5
        for (r in 0 until n) {
            var run = 1
            for (c in 1 until n) {
                if (m[r][c] == m[r][c - 1]) run++ else {
                    if (run >= 5) score += 3 + (run - 5)
                    run = 1
                }
            }
            if (run >= 5) score += 3 + (run - 5)
        }
        for (c in 0 until n) {
            var run = 1
            for (r in 1 until n) {
                if (m[r][c] == m[r - 1][c]) run++ else {
                    if (run >= 5) score += 3 + (run - 5)
                    run = 1
                }
            }
            if (run >= 5) score += 3 + (run - 5)
        }
        // Rule 2: 2x2 blocks
        for (r in 0 until n - 1) {
            for (c in 0 until n - 1) {
                val v = m[r][c]
                if (v == m[r][c + 1] && v == m[r + 1][c] && v == m[r + 1][c + 1]) score += 3
            }
        }
        // Rule 4: dark ratio balance
        var darkCount = 0
        for (r in 0 until n) for (c in 0 until n) if (m[r][c]) darkCount++
        val pct = (darkCount * 100) / (n * n)
        score += (abs(pct - 50) / 5) * 10
        return score
    }
}

@Composable
fun DemoQrCodeView(
    payload: String,
    size: Dp,
    contentDescriptionText: String,
    modifier: Modifier = Modifier,
    foreground: Color = Color(0xFF0A1D3B),
    background: Color = Color.White,
    quietZoneModules: Int = 2
) {
    val matrix = remember(payload) { QrCodeEncoder.encode(payload) }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(background)
            .padding(6.dp)
            .semantics { contentDescription = contentDescriptionText }
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val count = matrix.size
            val totalModules = count + quietZoneModules * 2
            val cell = minOf(this.size.width, this.size.height) / totalModules
            val offsetX = (this.size.width - cell * totalModules) / 2f
            val offsetY = (this.size.height - cell * totalModules) / 2f
            drawRect(color = background)
            for (r in 0 until count) {
                for (c in 0 until count) {
                    if (matrix[r][c]) {
                        drawRect(
                            color = foreground,
                            topLeft = Offset(
                                x = offsetX + (c + quietZoneModules) * cell,
                                y = offsetY + (r + quietZoneModules) * cell
                            ),
                            size = Size(cell + 0.4f, cell + 0.4f)
                        )
                    }
                }
            }
        }
    }
}
