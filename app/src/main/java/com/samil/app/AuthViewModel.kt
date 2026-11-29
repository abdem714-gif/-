package com.samil.app

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.google.firebase.FirebaseException
import com.google.firebase.auth.*
import java.util.concurrent.TimeUnit

class AuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()
    private var verificationId: String? = null

    var isLoading = mutableStateOf(false)
    var error = mutableStateOf<String?>(null)

    fun sendCode(number: String, activity: android.app.Activity, onSent: () -> Unit) {
        isLoading.value = true
        error.value = null
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(c: PhoneAuthCredential) = signIn(c)
            override fun onVerificationFailed(e: FirebaseException) {
                isLoading.value = false
                error.value = e.message
            }
            override fun onCodeSent(id: String, t: PhoneAuthProvider.ForceResendingToken) {
                verificationId = id
                isLoading.value = false
                onSent()
            }
        }
        val opts = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(number)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .build()
        PhoneAuthProvider.verifyPhoneNumber(opts)
    }

    fun confirmCode(code: String, onSuccess: () -> Unit) {
        val id = verificationId ?: return
        isLoading.value = true
        val cred = PhoneAuthProvider.getCredential(id, code)
        auth.signInWithCredential(cred).addOnCompleteListener {
            isLoading.value = false
            if (it.isSuccessful) onSuccess() else error.value = it.exception?.message
        }
    }

    private fun signIn(c: PhoneAuthCredential) {
        auth.signInWithCredential(c).addOnCompleteListener { isLoading.value = false }
    }
}
