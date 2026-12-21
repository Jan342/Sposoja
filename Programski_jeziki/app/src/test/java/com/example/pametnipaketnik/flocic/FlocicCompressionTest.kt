package com.example.pametnipaketnik.flocic

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

class FlocicCompressionTest {

    @Test
    fun compress_exampleFromInstructions() {
        val pixels = intArrayOf(
            23, 21, 21, 23, 23,
            24, 22, 22, 20, 24,
            23, 22, 22, 19, 23,
            26, 25, 21, 19, 22,
        ).map { it.toByte() }.toByteArray()

        val e = FlocicCompression.predict(pixels, 5, 4)
        val n = FlocicCompression.interleave(e)
        val c = FlocicCompression.accumulate(n)

        assertArrayEquals(
            intArrayOf(23, -1, 1, -3, 2, 0, 0, 0, 0, 0, 0, 4, -2, 3, 1, 0, 0, -4, 0, 1),
            e,
        )
        assertArrayEquals(
            longArrayOf(23, 1, 2, 5, 4, 0, 0, 0, 0, 0, 0, 8, 3, 6, 2, 0, 0, 7, 0, 2),
            n,
        )
        assertArrayEquals(
            longArrayOf(23, 24, 26, 31, 35, 35, 35, 35, 35, 35, 35, 43, 46, 52, 54, 54, 54, 61, 61, 63),
            c,
        )
        assertEquals(18, FlocicCompression.compress(pixels, 5, 4).size)
    }

    @Test
    fun compress_cameramanMatchesCpp() {
        val (pixels, width, height) = readGrayscaleBmp(resource("Cameraman.bmp"))
        val expected = resource("Cameraman.bmp.flocic")

        val actual = FlocicCompression.compress(pixels, width, height)

        assertArrayEquals(expected, actual)
    }

    private fun resource(name: String): ByteArray =
        File("src/test/resources/flocic/$name").readBytes()

    private fun readGrayscaleBmp(file: ByteArray): Triple<ByteArray, Int, Int> {
        val buffer = ByteBuffer.wrap(file).order(ByteOrder.LITTLE_ENDIAN)
        val offset = buffer.getInt(10)
        val width = buffer.getInt(18)
        val height = buffer.getInt(22)

        val rowSize = (width + 3) / 4 * 4
        val pixels = ByteArray(width * height)
        for (row in 0 until height) {
            val y = height - 1 - row
            System.arraycopy(file, offset + row * rowSize, pixels, y * width, width)
        }
        return Triple(pixels, width, height)
    }
}
