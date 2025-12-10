package com.ade.hybridrecom

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
// Import binding yang benar sesuai nama package kamu
import com.ade.hybridrecom.databinding.ActivityMainBinding
import kotlin.math.pow
import kotlin.math.sqrt

// --- 1. DATA MODELS ---
data class User(val id: Int, val name: String)
data class Product(val id: String, val name: String, val price: Double, val category: String)
data class Transaction(val userId: Int, val productId: String, val amount: Double, val dateIndex: Int)

// Model untuk fitur RFM
data class UserRFM(
    val userId: Int,
    val recency: Int,
    val frequency: Int,
    val monetary: Double
)

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // --- 2. DUMMY DATA ---
    private val products = listOf(
        Product("P1", "50 Diamond MLBB", 15000.0, "MLBB"),
        Product("P2", "250 Diamond MLBB (Bonus)", 75000.0, "MLBB"),
        Product("P3", "1000 Diamond MLBB (Sultan)", 300000.0, "MLBB"),
        Product("P4", "60 UC PUBG", 14000.0, "PUBG"),
        Product("P5", "300 UC PUBG", 70000.0, "PUBG"),
        Product("P6", "Weekly Diamond Pass", 30000.0, "MLBB")
    )

    private val users = listOf(
        User(1, "Budi (Newbie)"),
        User(2, "Siti (Regular)"),
        User(3, "Dewi (Sultan/Whale)"),
        User(4, "Andi (Regular)"),
        User(5, "Eko (Newbie)"),
        User(6, "Fajar (Sultan/Whale)")
    )

    private val transactions = listOf(
        Transaction(3, "P3", 300000.0, 1),
        Transaction(3, "P3", 300000.0, 5),
        Transaction(3, "P2", 75000.0, 2),
        Transaction(6, "P3", 300000.0, 2),
        Transaction(6, "P6", 30000.0, 1),
        Transaction(2, "P1", 15000.0, 2),
        Transaction(2, "P6", 30000.0, 10),
        Transaction(2, "P4", 14000.0, 5),
        Transaction(4, "P1", 15000.0, 1),
        Transaction(4, "P2", 75000.0, 3),
        Transaction(1, "P1", 15000.0, 20),
        Transaction(5, "P4", 14000.0, 25)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inisialisasi Binding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSpinner()

        binding.btnRunAlgo.setOnClickListener {
            val selectedUserName = binding.spinnerUser.selectedItem.toString()
            val selectedUser = users.find { it.name == selectedUserName }

            if (selectedUser != null) {
                runHybridRecommendation(selectedUser.id)
            }
        }
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, users.map { it.name })
        binding.spinnerUser.adapter = adapter
    }

    // --- 3. IMPLEMENTASI LOGIKA UTAMA (HYBRID SYSTEM) ---

    private fun runHybridRecommendation(targetUserId: Int) {
        val rfmList = calculateRFM()
        val targetRFM = rfmList.find { it.userId == targetUserId } ?: return

        binding.tvUserProfile.text = "R: ${targetRFM.recency} hari | F: ${targetRFM.frequency}x | M: Rp${targetRFM.monetary}"

        val clusters = performSimpleKMeans(rfmList, k = 3)

        val userClusterIndex = clusters.indexOfFirst { cluster -> cluster.any { it.userId == targetUserId } }

        // Handle jika user entah kenapa tidak masuk cluster manapun (defensive coding)
        if (userClusterIndex == -1) {
            binding.tvClusterResult.text = "Error: User tidak masuk cluster manapun."
            return
        }

        val clusterName = when(userClusterIndex) {
            0 -> "Cluster 0 (High Spender/Sultan)"
            1 -> "Cluster 1 (Regular)"
            else -> "Cluster 2 (Low/Newbie)"
        }

        binding.tvClusterResult.text = "Terdeteksi Masuk: $clusterName"

        val sameClusterUsers = clusters[userClusterIndex].filter { it.userId != targetUserId }

        if (sameClusterUsers.isEmpty()) {
            binding.tvRecommendations.text = "Tidak ada user lain di cluster ini untuk dibandingkan."
            return
        }

        val recommendations = mutableMapOf<String, Int>()

        for (otherUser in sameClusterUsers) {
            val otherUserTx = transactions.filter { it.userId == otherUser.userId }
            for (tx in otherUserTx) {
                val count = recommendations.getOrDefault(tx.productId, 0)
                recommendations[tx.productId] = count + 1
            }
        }

        val sortedRecs = recommendations.entries.sortedByDescending { it.value }

        val sb = StringBuilder()
        if (sortedRecs.isEmpty()) {
            sb.append("Belum ada pola belanja yang cukup dari user lain di cluster ini.")
        } else {
            sb.append("Berdasarkan perilaku user lain di $clusterName:\n\n")
            var rank = 1
            for ((prodId, score) in sortedRecs) {
                val product = products.find { it.id == prodId }
                if (product != null) {
                    sb.append("$rank. ${product.name}\n")
                    sb.append("   (Dibeli oleh $score user mirip Anda)\n\n")
                    rank++
                }
            }
        }
        binding.tvRecommendations.text = sb.toString()

        Toast.makeText(this, "Rekomendasi Selesai", Toast.LENGTH_SHORT).show()
    }

    // --- ALGORITMA HELPER ---

    private fun calculateRFM(): List<UserRFM> {
        val rfmList = mutableListOf<UserRFM>()
        for (user in users) {
            val userTx = transactions.filter { it.userId == user.id }
            if (userTx.isNotEmpty()) {
                val r = userTx.minOf { it.dateIndex }
                val f = userTx.size
                val m = userTx.sumOf { it.amount }
                rfmList.add(UserRFM(user.id, r, f, m))
            } else {
                rfmList.add(UserRFM(user.id, 999, 0, 0.0))
            }
        }
        return rfmList
    }

    private fun performSimpleKMeans(data: List<UserRFM>, k: Int): List<List<UserRFM>> {
        val sortedByMoney = data.sortedByDescending { it.monetary }

        val centroids = mutableListOf<UserRFM>()
        // Pastikan data tidak kosong sebelum mengakses index
        if (sortedByMoney.isNotEmpty()) centroids.add(sortedByMoney[0])
        if (sortedByMoney.size > 2) centroids.add(sortedByMoney[sortedByMoney.size / 2])
        if (sortedByMoney.size > 1) centroids.add(sortedByMoney[sortedByMoney.size - 1])

        val clusters = MutableList(k) { mutableListOf<UserRFM>() }

        if (centroids.isEmpty()) return clusters

        for (item in data) {
            var closestIndex = 0
            var minDistance = Double.MAX_VALUE

            for (i in centroids.indices) {
                val dist = euclideanDistance(item, centroids[i])
                if (dist < minDistance) {
                    minDistance = dist
                    closestIndex = i
                }
            }
            // Pastikan index valid
            if (closestIndex < clusters.size) {
                clusters[closestIndex].add(item)
            }
        }
        return clusters
    }

    private fun euclideanDistance(p1: UserRFM, p2: UserRFM): Double {
        val dR = (p1.recency - p2.recency).toDouble().pow(2)
        val dF = (p1.frequency - p2.frequency).toDouble().pow(2)
        val dM = (p1.monetary - p2.monetary).div(10000).pow(2)
        return sqrt(dR + dF + dM)
    }
}