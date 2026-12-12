package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.model.BusinessMode
import com.example.data.model.ShopBrand
import com.example.data.model.UserRole
import com.example.data.repository.CrmRepository
import com.example.data.repository.HospitalityRepository
import com.example.data.repository.ShopRepository
import com.example.data.repository.SubscriptionRepository
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.MainWorkspaceHost
import com.example.ui.screens.SubscriptionScreen
import com.example.ui.theme.OmzooCrmTheme
import com.example.ui.viewmodel.CrmViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OmzooCrmTheme {
                OmzooAppRoot()
            }
        }
    }
}

@Composable
private fun OmzooAppRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val databaseId = context.getString(R.string.firestore_database_id)
    val db = remember { FirebaseFirestore.getInstance(databaseId) }
    val subscriptionRepository = remember { SubscriptionRepository(db) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var hasCompletedRoleLogin by rememberSaveable { mutableStateOf(false) }
    var selectedEntryMode by rememberSaveable { mutableStateOf(BusinessMode.SECURITY) }
    var selectedEntryBrand by rememberSaveable { mutableStateOf(ShopBrand.ICECREAM) }
    var selectedEntryRole by rememberSaveable { mutableStateOf(UserRole.OWNER) }
    var pendingMobile by remember { mutableStateOf("") }
    var pendingPassword by remember { mutableStateOf("") }
    var pendingClientName by remember { mutableStateOf("") }
    var verifyPendingCredentials by remember { mutableStateOf(false) }

    var showAdminPanel by remember { mutableStateOf(false) }
    val plans by subscriptionRepository.observePlans().collectAsStateWithLifecycle(initialValue = emptyList())
    val ownerSub by subscriptionRepository.observeOwnerSubscription(currentUser?.uid ?: "").collectAsStateWithLifecycle(initialValue = null)

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser == null) {
                hasCompletedRoleLogin = false
                showAdminPanel = false
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    val user = currentUser
    val isOwnerRole = selectedEntryRole in setOf(
        UserRole.OWNER,
        UserRole.BRANCH_OWNER,
        UserRole.SUPER_OWNER,
        UserRole.GROCERY_OWNER
    )

    if (user == null || !hasCompletedRoleLogin) {
        AuthScreen(
            onAuthSuccess = { mode, brand, role, mobile, password, clientName, verify ->
                selectedEntryMode = mode
                selectedEntryBrand = brand
                selectedEntryRole = role
                pendingMobile = mobile
                pendingPassword = password
                pendingClientName = clientName
                verifyPendingCredentials = verify
                currentUser = Firebase.auth.currentUser
                hasCompletedRoleLogin = Firebase.auth.currentUser != null
                showAdminPanel = false
            }
        )
    } else if (showAdminPanel) {
        AdminPanelScreen(
            plans = plans,
            onSavePlan = { id, name, price, days, desc, feats, active, upi ->
                scope.launch {
                    subscriptionRepository.adminSavePlan(id, name, price, days, desc, feats, active, upi)
                }
            },
            onDeletePlan = { planId ->
                scope.launch {
                    subscriptionRepository.adminDeletePlan(planId)
                }
            },
            onBack = { showAdminPanel = false }
        )
    } else if (isOwnerRole && (ownerSub == null || ownerSub?.isExpired() == true)) {
        // Owner subscription required screen
        SubscriptionScreen(
            plans = plans,
            isExpired = ownerSub != null && ownerSub?.isExpired() == true,
            onActivatePlan = { plan ->
                scope.launch {
                    val uid = user.uid
                    subscriptionRepository.activateSubscription(uid, plan)
                }
            },
            onOpenAdminPanel = { showAdminPanel = true }
        )
    } else {
        val uid = user.uid
        val displayName = user.displayName?.takeIf { it.isNotBlank() } ?: "Owner"
        key(uid, selectedEntryMode, selectedEntryBrand, selectedEntryRole) {
            val viewModel: CrmViewModel = viewModel(
                key = "${uid}_${selectedEntryMode.name}_${selectedEntryBrand.name}_${selectedEntryRole.name}",
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val dbInst = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                        CrmViewModel(
                            repository = CrmRepository(dbInst),
                            hospitalityRepository = HospitalityRepository(dbInst),
                            shopRepository = ShopRepository(dbInst),
                            currentUserId = uid,
                            defaultDisplayName = displayName,
                            initialMode = selectedEntryMode,
                            initialBrand = selectedEntryBrand,
                            initialRole = selectedEntryRole,
                            pendingMobile = pendingMobile,
                            pendingPassword = pendingPassword,
                            pendingClientName = pendingClientName,
                            verifyPendingCredentials = verifyPendingCredentials
                        )
                    }
                }
            )
            MainWorkspaceHost(
                viewModel = viewModel,
                onSignedOut = {
                    hasCompletedRoleLogin = false
                    pendingMobile = ""
                    pendingPassword = ""
                    pendingClientName = ""
                    verifyPendingCredentials = false
                    currentUser = Firebase.auth.currentUser
                    showAdminPanel = false
                }
            )
        }
    }
}
