package com.example.estiamapp.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AuthViewModel: ViewModel() {
    private val auth = FirebaseAuth.getInstance()

    private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        _isAuthenticated.value = firebaseAuth.currentUser != null
    }

    val userEmail: StateFlow<String> = auth.authStateFlow()
        .map { it?.email ?: "N/A" } // Prend l'email ou "N/A" s'il est null
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), "Chargement...")
    val creationDate: StateFlow<String> = auth.authStateFlow()
        .map { it?.metadata?.creationTimestamp } // Récupère le timestamp (Long)
        .map { timestamp ->
            if (timestamp != null) {
                formatTimestamp(timestamp) // Formate le timestamp
            } else {
                "N/A"
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), "Chargement...")

    private fun formatTimestamp(timestamp: Long): String {
        try {
            val sdf = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
            val date = Date(timestamp)
            return sdf.format(date)
        } catch (e: Exception) {
            return "Date inconnue"
        }
    }

    private fun FirebaseAuth.authStateFlow(): StateFlow<FirebaseUser?> {
        return callbackFlow {
            val listener = FirebaseAuth.AuthStateListener { auth ->
                trySend(auth.currentUser)
            }
            addAuthStateListener(listener)
            awaitClose { removeAuthStateListener(listener) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), auth.currentUser)
    }
    private val _isAuthenticated = MutableStateFlow(auth.currentUser != null)
    val isAuthenticated = _isAuthenticated.asStateFlow()

    init {
        auth.addAuthStateListener(authStateListener)
    }

    val currentUser get() = auth.currentUser

    fun login(email: String, password: String, onError: (String) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnFailureListener { onError(it.message ?: "Login failure!") }
    }

    fun register(email: String, password: String, onError: (String) -> Unit) {
        auth.createUserWithEmailAndPassword(email.trim(), password)
            .addOnFailureListener { onError(it.message ?: "Register failure!") }
    }

    fun logout() {
        auth.signOut()
    }

    override fun onCleared() {
        auth.removeAuthStateListener(authStateListener)
        super.onCleared()
    }
}