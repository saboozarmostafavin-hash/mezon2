fun isLeapYear(jy: Int): Boolean {
        if (jy < breaks.first() || jy >= breaks.last()) {
            return false
        }

        var jp = breaks[0]
        var jump = 0
        var leapJ = -14

        for (i in 1 until breaks.size) {
            val jm = breaks[i]
            jump = jm - jp

            if (jy < jm) break

            leapJ += (jump / 33) * 8 + (jump % 33) / 4
            jp = jm
        }

        val n = jy - jp
        leapJ += (n / 33) * 8 + ((n % 33) + 3) / 4

        if (jump % 33 == 4 && jump - n == 4) {
            leapJ++
        }

        val gy = jy + 621
        val leapG =
            gy / 4 - ((gy / 100 + 1) * 3) / 4 - 150

        val march = 20 + leapJ - leapG

        var remainder = n
        if (jump - n < 6) {
            remainder = n - jump + ((jump + 4) / 33) * 33
        }

        var leap = (((remainder + 1) % 33) - 1) % 4
        if (leap == -1) leap = 4

        @Suppress("UNUSED_VARIABLE")
        val unusedMarch = march

        return leap == 0
    }
}
