package com.example.pametnipaketnik.flocic

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

object FlocicCompression {
    private const val HEIGHT_BITS = 16
    private const val FIRST_BITS = 8
    private const val LAST_BITS = 32
    private const val COUNT_BITS = 32
    private const val MAX_UINT32 = 0xFFFF_FFFFL

    fun compress(pixels: ByteArray, width: Int, height: Int): ByteArray {
        require(width > 0 && height > 0) { "Image is empty" }
        require(pixels.size == width * height) { "Pixel count does not match image size" }
        require(height <= 65535) { "Image is too big" }

        val c = accumulate(interleave(predict(pixels, width, height)))

        val writer = BitWriter()
        writer.write(height.toLong(), HEIGHT_BITS)
        writer.write(c.first(), FIRST_BITS)
        writer.write(c.last(), LAST_BITS)
        writer.write(c.size.toLong(), COUNT_BITS)
        encode(writer, c, 0, c.size - 1)

        return writer.toByteArray()
    }

    internal fun predict(pixels: ByteArray, width: Int, height: Int): IntArray {
        fun get(x: Int, y: Int) = pixels[y * width + x].toInt() and 0xFF

        val e = IntArray(pixels.size)
        e[0] = get(0, 0)

        var i = 1
        for (x in 0 until width) {
            for (y in 0 until height) {
                if (x == 0 && y == 0) continue

                val predicted = when {
                    x == 0 -> get(0, y - 1)
                    y == 0 -> get(x - 1, 0)
                    else -> {
                        val a = get(x - 1, y)
                        val b = get(x, y - 1)
                        val c = get(x - 1, y - 1)
                        when {
                            c >= max(a, b) -> min(a, b)
                            c <= min(a, b) -> max(a, b)
                            else -> a + b - c
                        }
                    }
                }

                e[i] = predicted - get(x, y)
                i++
            }
        }

        return e
    }

    internal fun interleave(e: IntArray): LongArray {
        val n = LongArray(e.size)
        n[0] = e[0].toLong()
        for (i in 1 until e.size) {
            n[i] = if (e[i] >= 0) 2L * e[i] else 2L * abs(e[i]) - 1
        }
        return n
    }

    internal fun accumulate(n: LongArray): LongArray {
        val c = LongArray(n.size)
        c[0] = n[0]
        for (i in 1 until n.size) {
            c[i] = c[i - 1] + n[i]
            if (c[i] > MAX_UINT32) throw IllegalArgumentException("Image is too big")
        }
        return c
    }

    private fun encode(writer: BitWriter, c: LongArray, low: Int, high: Int) {
        if (high - low <= 1 || c[high] == c[low]) return

        val m = (high + low) / 2
        writer.write(c[m] - c[low], bitsNeeded(c[high] - c[low]))
        encode(writer, c, low, m)
        encode(writer, c, m, high)
    }

    private fun bitsNeeded(value: Long): Int {
        var bits = 1
        while (value > (1L shl bits) - 1) bits++
        return bits
    }
}
