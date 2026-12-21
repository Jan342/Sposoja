package com.example.pametnipaketnik.flocic

import java.io.ByteArrayOutputStream

class BitWriter {
    private val bytes = ByteArrayOutputStream()
    private var current = 0
    private var bitPos = 0

    fun write(value: Long, bitCount: Int) {
        for (i in bitCount - 1 downTo 0) {
            val bit = ((value shr i) and 1L).toInt()
            current = current or (bit shl (7 - bitPos))
            bitPos++
            if (bitPos == 8) {
                bytes.write(current)
                current = 0
                bitPos = 0
            }
        }
    }

    fun toByteArray(): ByteArray {
        if (bitPos > 0) {
            bytes.write(current)
            current = 0
            bitPos = 0
        }
        return bytes.toByteArray()
    }
}
