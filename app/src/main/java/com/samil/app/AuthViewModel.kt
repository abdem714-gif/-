package com.samil.app

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.google.firebase.FirebaseException
import com.google.firebase.auth.*
import java.util.concurrent.TimeUnit

class AuthViewModel : ViewModel() {

    private val auth: FirebaseAuth? by lazy {
        runCatching { FirebaseAuth.getInstance() }.getOrNull()
    }

    private var verificationId: String? = null

    var isLoading = mutableStateOf(false)
    var error = mutableStateOf<String?>(null)

    fun sendCode(number: String, activity: android.app.Activity, onSent: () -> Unit) {
        val a = auth
        if (a == null) {
            error.value = MISSING_FIREBASE
            return
        }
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
        val opts = PhoneAuthOptions.newBuilder(a)
            .setPhoneNumber(number)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .build()
        PhoneAuthProvider.verifyPhoneNumber(opts)
    }

    fun confirmCode(code: String, onSuccess: () -> Unit) {
        val a = auth
        val id = verificationId
        if (a == null || id == null) {
            error.value = MISSING_FIREBASE
            return
        }
        isLoading.value = true
        val cred = PhoneAuthProvider.getCredential(id, code)
        a.signInWithCredential(cred).addOnCompleteListener {
            isLoading.value = false
            if (it.isSuccessful) onSuccess() else error.value = it.exception?.message
        }
    }

    private fun signIn(c: PhoneAuthCredential) {
        auth?.signInWithCredential(c)?.addOnCompleteListener { isLoading.value = false }
    }

    companion object {
        const val MISSING_FIREBASE =
            "إعدادات Firebase غير موجودة. أضف ملف google-services.json داخل مجلد app ثم أعد بناء التطبيق."
    }
}
