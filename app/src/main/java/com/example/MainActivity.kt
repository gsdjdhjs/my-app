package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.repository.DayRepository
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOut
import com.example.ui.locale.AppLanguage
import com.example.ui.locale.AppStrings
import com.example.ui.locale.LocalAppLanguage
import com.example.ui.screens.DayScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.DayViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var currentLanguage by remember { mutableStateOf(AppLanguage.ENGLISH) }
            val layoutDirection = if (currentLanguage == AppLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr

            MyApplicationTheme {
                CompositionLocalProvider(
                    LocalAppLanguage provides currentLanguage,
                    LocalLayoutDirection provides layoutDirection
                ) {
                    AppContent(
                        currentLanguage = currentLanguage,
                        onToggleLanguage = {
                            currentLanguage = if (currentLanguage == AppLanguage.ARABIC) {
                                AppLanguage.ENGLISH
                            } else {
                                AppLanguage.ARABIC
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AppContent(
    currentLanguage: AppLanguage,
    onToggleLanguage: () -> Unit
) {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var isOfflineMode by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser != null) {
                isOfflineMode = false
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        if (currentUser == null && !isOfflineMode) {
            AuthScreen(
                onAuthSuccess = {
                    isOfflineMode = false
                    currentUser = Firebase.auth.currentUser
                },
                onEnterOfflineMode = {
                    isOfflineMode = true
                },
                onToggleLanguage = onToggleLanguage
            )
        } else {
            val uid = currentUser?.uid ?: "local_offline_user"
            key(uid) {
                val viewModel: DayViewModel = viewModel(
                    key = uid,
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T {
                            val databaseId = context.getString(R.string.firestore_database_id)
                            val db = FirebaseFirestore.getInstance(databaseId)
                            val repository = DayRepository(db)
                            return DayViewModel(repository, uid) as T
                        }
                    }
                )

                DayScreen(
                    viewModel = viewModel,
                    userDisplayName = if (isOfflineMode) AppStrings.offlineUser(currentLanguage) else (currentUser?.displayName ?: ""),
                    isOfflineMode = isOfflineMode,
                    onSignOutClicked = {
                        if (isOfflineMode) {
                            isOfflineMode = false
                        } else {
                            signOut(
                                credentialManager = credentialManager,
                                scope = coroutineScope,
                                onSignOutComplete = {
                                    currentUser = null
                                }
                            )
                        }
                    },
                    onToggleLanguage = onToggleLanguage
                )
            }
        }
    }
}
