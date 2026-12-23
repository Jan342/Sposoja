from math import floor
from math import ceil
from math import log2

import numpy as np

class BinReader:
    def __init__(self,filename):
        self.bytes = bytearray(open(filename,'rb').read())
        self.pos = 0

    def read(self,bitCount):
        value = 0
        for i in range(bitCount):
            if self.pos / 8 >= len(self.bytes):
                return 0
            byte = self.bytes[int(self.pos / 8)]
            bit = (byte >> (7 - self.pos % 8)) & 1
            value = (value << 1) | bit
            self.pos += 1
        return value

class FlocicDecompression:
    def __init__(self,filename):
        self.file = filename
        self.HEIGHT_BITS = 16
        self.FIRST_BITS = 8
        self.LAST_BITS = 32
        self.COUNT_BITS = 32

    def __decode(self,reader, c, l, h):
        if h - l <= 1:
            return

        if c[l] == c[h]:
            for i in range(l + 1, h):
                c[i] = c[l]
            return

        m = floor(0.5 * (h + l))
        g = ceil(log2(c[h] - c[l] + 1))
        c[m] = c[l] + reader.read(g)
        #c[m] = c[l] + self.__from_bits_to_value(reader, g)
        if l < m:
            self.__decode(reader, c, l, m)
        if m < h:
            self.__decode(reader, c, m, h)

    def __deaccumulate(self,c):
        n = np.zeros(len(c), dtype=np.int32)
        n[0] = c[0]
        for i in range(1, len(c)):
            n[i] = c[i] - c[i - 1]
        return n

    def __deinterleave(self,n):
        e = np.zeros(len(n), dtype=np.int32)
        e[0] = n[0]
        for i in range(1, len(n)):
            val = n[i] / 2 if n[i] % 2 == 0 else -(n[i] + 1) / 2
            e[i] = val
        return e

    def __predict_pixel(self,image, x, y):
        if x == 0:
            return image[0][y - 1]
        if y == 0:
            return image[x - 1][0]

        topLeft = image[x - 1][y - 1]
        top = image[x - 1][y]
        left = image[x][y - 1]

        if topLeft >= max([top, left]):
            return min(top, left)
        if topLeft <= min([top, left]):
            return max(top, left)

        return left + top - topLeft

    def __predictInverse(self,e, width, height):
        image = np.zeros([height, width], dtype=np.uint8)
        image[0][0] = e[0]

        index = 1
        for y in range(height):
            for x in range(width):
                if y == 0 and x == 0: continue
                if y > 0 and x > 0:
                    pass

                image[x][y] = self.__predict_pixel(image, x, y) - e[index]
                index += 1

        return image

    def decompress_image(self):
        br = BinReader(self.file)

        height = br.read(self.HEIGHT_BITS)
        first = br.read(self.FIRST_BITS)
        last = br.read(self.LAST_BITS)
        count = br.read(self.COUNT_BITS)

        c = np.zeros(count, dtype=np.int32)
        c[0] = first
        c[len(c) - 1] = last

        self.__decode(br, c, 0, count - 1)
        return self.__predictInverse(self.__deinterleave(self.__deaccumulate(c)), int(count / height), height)