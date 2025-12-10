package com.ade.ebookrpal

data class Materi(
    val id: Int,
    val judulBab: String,
    val isiMateri: String
)

object DataProvider {
    val daftarMateri = listOf(
        Materi(
            id = 1,
            judulBab = "Bab 1: Makhluk Hidup",
            isiMateri = """
                A. Ciri-ciri Makhluk Hidup
                Makhluk hidup mempunyai ciri-ciri yang membedakannya dengan benda mati. 
                Ciri-ciri makhluk hidup adalah bernapas, bergerak, mengalami pertumbuhan, 
                dapat berkembang biak, memerlukan makanan, peka terhadap rangsangan, 
                dan mengeluarkan zat sisa.
                
                1. Bernapas
                Bernapas adalah suatu proses pengambilan udara dari luar atau oksigen 
                dan mengeluarkan udara dari dalam tubuh atau karbon dioksida. 
                Tujuan makhluk hidup bernapas adalah mengambil energi.
                
                2. Bergerak
                Setiap makhluk hidup bergerak. Cara bergerak setiap makhluk hidup berbeda-beda.
                Manusia berjalan dengan kaki, ikan berenang dengan sirip, dan burung terbang dengan sayap.
            """.trimIndent()
            // Teks ini diringkas dari halaman 1-2 PDF kamu
        ),
        Materi(
            id = 2,
            judulBab = "Bab 2: Hewan",
            isiMateri = """
                A. Pengelompokan Hewan
                Hewan dapat dikelompokkan berdasarkan tulang belakangnya.
                
                1. Vertebrata
                Hewan bertulang belakang atau vertebrata adalah hewan yang memiliki punggung atau tulang belakang.
                Contohnya adalah sapi, kambing, dan kucing.
                
                2. Invertebrata
                Hewan tidak bertulang belakang. Contohnya cacing dan serangga.
            """.trimIndent()
            // Teks diringkas dari Bab 2 PDF
        )
        // Kamu bisa menambahkan Bab 3 (Manusia), Bab 4 (Tumbuhan) dst di sini.
    )
}