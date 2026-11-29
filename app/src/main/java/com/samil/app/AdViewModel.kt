package com.samil.app

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.samil.app.models.Ad

class AdViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val col = db.collection("ads")
    val ads = mutableStateListOf<Ad>()
    var error = androidx.compose.runtime.mutableStateOf<String?>(null)
    var isLoading = androidx.compose.runtime.mutableStateOf(false)

    fun loadByCategory(category: String) {
        ads.clear()
        isLoading.value = true
        col.whereEqualTo("category", category)
            .get()
            .addOnSuccessListener { snap ->
                val list = snap.documents.mapNotNull { d ->
                    d.toObject(Ad::class.java)?.let { it.copy(id = d.id) }
                }
                ads.clear()
                ads.addAll(list.sortedByDescending { it.timestamp })
                isLoading.value = false
            }
            .addOnFailureListener {
                isLoading.value = false
                error.value = it.message
            }
    }

    fun addAd(ad: Ad, onDone: () -> Unit) {
        val id = col.document().id
        val user = FirebaseAuth.getInstance().currentUser?.phoneNumber ?: ""
        isLoading.value = true
        col.document(id)
            .set(ad.copy(id = id, sellerPhone = user, timestamp = System.currentTimeMillis()))
            .addOnSuccessListener {
                isLoading.value = false
                onDone()
            }
            .addOnFailureListener {
                isLoading.value = false
                error.value = it.message
            }
    }
}
