package com.example.util

object TerbilangHelper {

    private val units = arrayOf(
        "", "SATU", "DUA", "TIGA", "EMPAT", "LIMA",
        "ENAM", "TUJUH", "DELAPAN", "SEMBILAN", "SEPULUH", "SEBELAS"
    )

    fun toWords(number: Long): String {
        if (number == 0L) return "NOL RUPIAH"
        val words = convert(number).trim().replace("\\s+".toRegex(), " ")
        return "#$words RUPIAH#"
    }

    private fun convert(number: Long): String {
        return when {
            number < 0 -> "MINUS " + convert(-number)
            number < 12 -> units[number.toInt()]
            number < 20 -> convert(number - 10) + " BELAS"
            number < 100 -> convert(number / 10) + " PULUH " + convert(number % 10)
            number < 200 -> "SERATUS " + convert(number - 100)
            number < 1000 -> convert(number / 100) + " RATUS " + convert(number % 100)
            number < 2000 -> "SERIBU " + convert(number - 1000)
            number < 1000000 -> convert(number / 1000) + " RIBU " + convert(number % 1000)
            number < 1000000000 -> convert(number / 1000000) + " JUTA " + convert(number % 1000000)
            number < 1000000000000L -> convert(number / 1000000000) + " MILYAR " + convert(number % 1000000000)
            else -> convert(number / 1000000000000L) + " TRILIUN " + convert(number % 1000000000000L)
        }
    }
}
