package com.samil.app

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestore
import com.samil.app.models.Ad

class AdViewModel : ViewModel() {

    private val col: CollectionReference? by lazy {
        runCatching { FirebaseFirestore.getInstance().collection("ads") }.getOrNull()
    }

    val ads = mutableStateListOf<Ad>()
    var error = mutableStateOf<String?>(null)
    var isLoading = mutableStateOf(false)

    fun loadByCategory(category: String) {
        val c = col
        ads.clear()
        if (c == null) {
            error.value = AuthViewModel.MISSING_FIREBASE
            return
        }
        isLoading.value = true
        error.value = null
        c.whereEqualTo("category", category)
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
        val c = col
        if (c == null) {
            error.value = AuthViewModel.MISSING_FIREBASE
            return
        }
        val id = c.document().id
        val user = runCatching { FirebaseAuth.getInstance().currentUser?.phoneNumber }.getOrNull() ?: ""
        isLoading.value = true
        error.value = null
        c.document(id)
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
