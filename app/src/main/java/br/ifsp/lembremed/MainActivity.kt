package br.ifsp.lembremed

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.MutableLiveData
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import br.ifsp.lembred.core.navigation.Routes
import br.ifsp.lembremed.assistedDetails.presentation.screens.AssistedDetailsScreen
import br.ifsp.lembremed.assistedregistration.presentation.screens.AssistedRegistrationScreen
import br.ifsp.lembremed.features.assistedhome.presentation.screens.AssistedHomeScreen
import br.ifsp.lembremed.dispenserconfig.presentation.screens.DispenserConfigScreen
import br.ifsp.lembremed.login.presentation.screens.AssistedLoginScreen
import br.ifsp.lembremed.login.presentation.screens.LoginScreen
import br.ifsp.lembremed.login.presentation.screens.RegisterScreen
import br.ifsp.lembremed.medicationCompartment.presentation.screens.MedicationCompartmentScreen
import br.ifsp.lembremed.medicationCompartment.presentation.viewmodel.MedicationCompartmentViewModel
import br.ifsp.lembremed.medicationdetails.presentation.screens.MedicationDetailsScreen
import br.ifsp.lembremed.medicationdetails.presentation.screens.MedicationProgramDetailsScreen
import br.ifsp.lembremed.medicationfrequency.presentation.screens.MedicationAlarmScreen
import br.ifsp.lembremed.medicationfrequency.presentation.viewmodel.MedicationAlarmViewModel
import br.ifsp.lembremed.medicationsearch.presentation.screens.MedicationSearchScreen
import br.ifsp.lembremed.medicationsearch.presentation.screens.StockReminderScreen
import br.ifsp.lembremed.medicationsearch.presentation.viewmodel.MedicationSearchViewModel
import br.ifsp.lembremed.medicationsearch.presentation.viewmodel.StockReminderViewModel
import br.ifsp.lembremed.settings.presentation.screens.SettingsScreen
import br.ifsp.lembremed.settings.presentation.screens.TreatmentsScreen
import br.ifsp.lembremed.home.presentation.screens.HomeScreen
import br.ifsp.lembremed.profile.presentation.screens.ProfileScreen
import br.ifsp.lembremed.ui.theme.LembreMedTheme
import br.ifsp.lembremed.welcome.presentation.ui.SplashScreen
import br.ifsp.lembremed.welcome.screens.WelcomeScreen
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {
    private val navigationEvent = MutableLiveData<NavigationCommand?>()

    sealed class NavigationCommand {
        data class NavigateToAssistedHomeWithBottomSheet(val medicationId: String, val showBottomSheet: Boolean = true) : NavigationCommand()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseApp.initializeApp(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestNotificationPermission()
        }

        onBackPressedDispatcher.addCallback(
            this,
            object : androidx.activity.OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    val currentUser = FirebaseAuth.getInstance().currentUser
                    if (currentUser != null) {
                        finish()
                    } else {
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                    }
                }
            }
        )

        registerFcmToken()
        processNotificationExtras(intent)

        setContent {
            LembreMedTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { paddingValues ->
                    Column(modifier = Modifier.padding(paddingValues)) {
                        val navController = rememberNavController()
                        val navEvent by navigationEvent.observeAsState()

                        // Estado para controlar quando dados do perfil foram alterados
                        var shouldRefreshUserData by remember { mutableStateOf(false) }
                        var shouldRefreshAssistedList by remember { mutableStateOf(false) }

                        NavHost(
                            navController = navController,
                            startDestination = "splash"
                        ) {
                            composable("splash") {
                                SplashScreen(
                                    onNavigateToLogin = {
                                        navController.navigate(Routes.Welcome) {
                                            popUpTo("splash") { inclusive = true }
                                        }
                                    },
                                    onNavigateToHome = {
                                        navController.navigate(Routes.Home) {
                                            popUpTo("splash") { inclusive = true }
                                        }
                                    },
                                    onNavigateToAssistedHome = {
                                        navController.navigate(Routes.AssistedHome(medicationId = null)) {
                                            popUpTo("splash") { inclusive = true }
                                        }
                                    }
                                )
                            }

                            composable<Routes.Welcome> {
                                WelcomeScreen(
                                    onClickCaregiver = {
                                        navController.navigate(Routes.Login)
                                    },
                                    onClickPatient = {
                                        navController.navigate(Routes.AssistedLogin)
                                    }
                                )
                            }
                            composable<Routes.Login> {
                                LoginScreen(
                                    onLoginSuccess = {
                                        navController.navigate(Routes.Home) {
                                            popUpTo("splash") { inclusive = true }
                                        }
                                    },
                                    onClickRegister = {
                                        navController.navigate(Routes.Register)
                                    },
                                    onBackClick = { navController.navigateUp() }
                                )
                            }

                            composable<Routes.AssistedLogin> {
                                AssistedLoginScreen(
                                    onLoginSuccess = {
                                        navController.navigate(Routes.AssistedHome(medicationId = null)) {
                                            popUpTo("splash") { inclusive = true }
                                        }
                                    },
                                    onBackClick = { navController.navigateUp() }
                                )
                            }

                            composable<Routes.Register> {
                                RegisterScreen(
                                    onRegistrationComplete = {
                                        navController.navigate(Routes.Login) {
                                            popUpTo(Routes.Register) { inclusive = true }
                                        }
                                    },
                                    onBackClick = {
                                        navController.navigateUp()
                                    }
                                )
                            }
                            composable<Routes.Home> {
                                HomeScreen(
                                    onAddNewAssisted = {
                                        navController.navigate(Routes.AssistedRegistration)
                                    },
                                    onNavigateToMedicationSearch = { id: String, name: String ->
                                        navController.navigate(
                                            Routes.MedicationSearch(id, name)
                                        )
                                    },
                                    onNavigateToDetails = { medicationId, assistedId ->
                                        navController.navigate(
                                            Routes.MedicationDetails(
                                                userId = assistedId,
                                                medicationId = medicationId
                                            )
                                        )
                                    },
                                    onNavigateToSettings = {
                                        navController.navigate(Routes.Settings)
                                    },
                                    shouldRefreshUserData = shouldRefreshUserData,
                                    shouldRefreshAssistedList = shouldRefreshAssistedList
                                )

                                // Resetar flags após uso
                                LaunchedEffect(shouldRefreshUserData) {
                                    if (shouldRefreshUserData) {
                                        shouldRefreshUserData = false
                                    }
                                }

                                LaunchedEffect(shouldRefreshAssistedList) {
                                    if (shouldRefreshAssistedList) {
                                        shouldRefreshAssistedList = false
                                    }
                                }
                            }
                            composable<Routes.AssistedRegistration> {
                                AssistedRegistrationScreen(
                                    onBackClick = {
                                        navController.navigateUp()
                                        shouldRefreshAssistedList = true

                                    },
                                    onRegistrationSuccess = {
                                        shouldRefreshAssistedList = true
                                        navController.navigateUp()
                                    }
                                )
                            }

                            composable<Routes.AssistedDetails> { backStackEntry ->
                                val assistedDetails: Routes.AssistedDetails =
                                    backStackEntry.toRoute()
                                AssistedDetailsScreen(assistedId = assistedDetails.assistedId)
                            }

                            composable<Routes.MedicationSearch> { backStackEntry ->
                                val args = backStackEntry.arguments
                                val assistedId = args?.getString("id") ?: ""
                                val assistedName = args?.getString("name") ?: ""

                                val viewModel: MedicationSearchViewModel = koinViewModel()
                                MedicationSearchScreen(
                                    assistedId = assistedId,
                                    assistedName = assistedName,
                                    query = viewModel.query.collectAsState().value,
                                    medications = viewModel.medications.collectAsState().value,
                                    isLoading = viewModel.isLoading.collectAsState().value,
                                    selectedMedication = viewModel.selectedMedication.collectAsState().value,
                                    onQueryChange = { viewModel.onQueryChanged(it) },
                                    onMedicationSelected = { viewModel.onMedicationSelected(it) },
                                    onNextClick = {
                                        navController.navigate(
                                            Routes.MedicationCompartmentAssignment(
                                                assistedId = assistedId,
                                                assistedName = assistedName,
                                                medicationId = viewModel.selectedMedication.value?.id
                                                    ?: "",
                                                medicationName = viewModel.selectedMedication.value?.name
                                                    ?: ""
                                            )
                                        )
                                    },
                                    onBackClick = { navController.popBackStack() }
                                )
                            }

                            composable<Routes.MedicationCompartmentAssignment> { backStackEntry ->
                                val viewModel: MedicationCompartmentViewModel = koinViewModel()

                                val args = backStackEntry.arguments
                                val assistedId = args?.getString("assistedId") ?: ""
                                val assistedName = args?.getString("assistedName") ?: ""
                                val medicationName = args?.getString("medicationName") ?: ""
                                val medicationId = args?.getString("medicationId") ?: ""

                                viewModel.setAssistedIdAndMedicationId(assistedId, medicationId)

                                val availableCompartments by viewModel.compartments.collectAsState()

                                MedicationCompartmentScreen(
                                    medicationName = medicationName,
                                    assistedName = assistedName,
                                    compartments = availableCompartments,
                                    selectedCompartment = viewModel.selectedCompartment,
                                    onCompartmentSelected = { viewModel.selectCompartment(it) },
                                    onBackClick = { navController.popBackStack() },
                                    onNextClick = {
                                        viewModel.saveLocally(
                                            assistedId,
                                            medicationId
                                        ) { success, errorMessage ->
                                            Handler(Looper.getMainLooper()).post {
                                                if (success) {
                                                    viewModel.setLastCreatedCompartment(
                                                        viewModel.selectedCompartment?.id ?: ""
                                                    )

                                                    navController.navigate(
                                                        Routes.MedicationAlarm(
                                                            assistedId = assistedId,
                                                            assistedName = assistedName,
                                                            medicationId = medicationId,
                                                            medicationName = medicationName
                                                        )
                                                    )
                                                } else {
                                                    Toast.makeText(
                                                        this@MainActivity,
                                                        errorMessage ?: "Erro ao salvar",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            }
                                        }

                                    }
                                )
                            }

                            composable<Routes.MedicationAlarm> { backStackEntry ->
                                val viewModel: MedicationAlarmViewModel = koinViewModel()

                                val viewModelCompartment: MedicationCompartmentViewModel =
                                    koinViewModel()

                                val args = backStackEntry.arguments
                                val assistedId = args?.getString("assistedId") ?: ""
                                val assistedName = args?.getString("assistedName") ?: ""
                                val medicationName = args?.getString("medicationName") ?: ""
                                val medicationId = args?.getString("medicationId") ?: ""


                                MedicationAlarmScreen(
                                    medicationId = medicationId,
                                    userId = assistedId,
                                    medicationName = medicationName,
                                    assistedName = assistedName,
                                    uiState = viewModel.uiState,
                                    alarms = viewModel.alarms,
                                    onAddAlarmClick = viewModel::onAddAlarmClick,
                                    hour = viewModel.draftHour,
                                    minute = viewModel.draftMinute,
                                    isAM = viewModel.draftIsAM,
                                    days = viewModel.draftDays,
                                    dose = viewModel.draftDose,
                                    onHourChange = viewModel::setHour,
                                    onMinuteChange = viewModel::setMinute,
                                    onIsAMChange = viewModel::setIsAM,
                                    onDayToggle = viewModel::toggleDay,
                                    onDoseChange = viewModel::setDose,
                                    onCancel = viewModel::onCancelAddAlarm,
                                    onSave = viewModel::onSaveAlarm,
                                    onBack = {
                                        navController.popBackStack()
                                        viewModelCompartment.deleteLastCreatedCompartment(
                                            medicationId,
                                            assistedId
                                        )
                                    },
                                    onDeleteCompartment = {
                                        viewModelCompartment.deleteLastCreatedCompartment(
                                            medicationId,
                                            assistedId
                                        )
                                    },
                                    viewModel = viewModel,
                                    onNextScreen = {
                                        navController.navigate(
                                            Routes.StockReminder(
                                                assistedName = assistedName,
                                                medicationName = medicationName,
                                                assistedId = assistedId,
                                                medicationId = medicationId
                                            )
                                        )
                                    }
                                )
                            }

                            composable<Routes.StockReminder> { backStackEntry ->
                                val stockViewModel: StockReminderViewModel = koinViewModel()
                                val alarmViewModel: MedicationAlarmViewModel = koinViewModel()
                                val coroutineScope = rememberCoroutineScope()

                                val args = backStackEntry.arguments
                                val assistedName = args?.getString("assistedName") ?: ""
                                val medicationName = args?.getString("medicationName") ?: ""
                                val assistedId = args?.getString("assistedId") ?: ""
                                val medicationId = args?.getString("medicationId") ?: ""

                                alarmViewModel.setMedicationAndUser(medicationId, assistedId)

                                StockReminderScreen(
                                    medicationName = medicationName,
                                    assistedName = assistedName,
                                    onBack = {},
                                    onSave = { remindersEnabled, quantity, limit, durationType, startDate, endDate, durationDays ->
                                        coroutineScope.launch(Dispatchers.IO) {
                                            // Salva as configurações do estoque e obtém os IDs dos alarmes do Firebase
                                            val alarmIds = stockViewModel.saveStockAndSync(
                                                userId = assistedId,
                                                medicationId = medicationId,
                                                remindersEnabled = remindersEnabled,
                                                quantity = quantity,
                                                limit = limit,
                                                durationType = durationType,
                                                startDate = startDate,
                                                endDate = endDate,
                                                durationDays = durationDays
                                            )

                                            // Verificar se a data de início é anterior à data atual
                                            val currentDateMillis = System.currentTimeMillis()
                                            val startCalendar = java.util.Calendar.getInstance().apply {
                                                timeInMillis = startDate
                                                set(java.util.Calendar.HOUR_OF_DAY, 0)
                                                set(java.util.Calendar.MINUTE, 0)
                                                set(java.util.Calendar.SECOND, 0)
                                                set(java.util.Calendar.MILLISECOND, 0)
                                            }
                                            val todayCalendar = java.util.Calendar.getInstance().apply {
                                                timeInMillis = currentDateMillis
                                                set(java.util.Calendar.HOUR_OF_DAY, 0)
                                                set(java.util.Calendar.MINUTE, 0)
                                                set(java.util.Calendar.SECOND, 0)
                                                set(java.util.Calendar.MILLISECOND, 0)
                                            }

                                            val isStartDateBeforeToday = startCalendar.timeInMillis < todayCalendar.timeInMillis

                                            // Criar histórico para cada alarme
                                            if (alarmViewModel.alarms.isNotEmpty() && alarmIds.isNotEmpty() && alarmViewModel.alarms.size == alarmIds.size) {
                                                alarmViewModel.alarms.forEachIndexed { index, alarm ->
                                                    val alarmId = alarmIds[index]
                                                    val hour = if (alarm.isAM) {
                                                        if (alarm.hour == 12) 0 else alarm.hour
                                                    } else {
                                                        if (alarm.hour == 12) 12 else alarm.hour + 12
                                                    }
                                                    val scheduledTime = String.format("%02d:%02d", hour, alarm.minute)

                                                    if (isStartDateBeforeToday) {
                                                        // Se a data de início for anterior, criar histórico retroativo
                                                        stockViewModel.createMedicationHistoryFromStartDate(
                                                            userId = assistedId,
                                                            medicationId = medicationId,
                                                            alarmId = alarmId,
                                                            scheduledTime = scheduledTime,
                                                            startDateMillis = startDate,
                                                            daysOfWeek = alarm.days
                                                        )
                                                    } else {
                                                        // Se a data de início for hoje ou futura, criar apenas para hoje (se aplicável)
                                                        val shouldCreateHistory = shouldCreateHistoryForToday(alarm.days)
                                                        if (shouldCreateHistory) {
                                                            stockViewModel.createMedicationHistoryForToday(
                                                                userId = assistedId,
                                                                medicationId = medicationId,
                                                                alarmId = alarmId,
                                                                scheduledTime = scheduledTime
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            withContext(Dispatchers.Main) {
                                                navController.navigate(Routes.Home)
                                            }
                                        }
                                    }
                                )
                            }

                            composable<Routes.MedicationDetails> { backStackEntry ->
                                val medicationDetails: Routes.MedicationDetails = backStackEntry.toRoute()

                                MedicationDetailsScreen(
                                    medicationId = medicationDetails.medicationId,
                                    userId = medicationDetails.userId,
                                    onBackClick = { navController.navigateUp() },
                                    onDeleteSuccess = {
                                        navController.navigate(Routes.Home) {
                                            popUpTo(Routes.Home) { inclusive = true }
                                        }
                                    },
                                    onNavigateToProgramDetails = { userId, medicationId ->
                                        navController.navigate(
                                            Routes.MedicationProgramDetails(
                                                userId = userId,
                                                medicationId = medicationId
                                            )
                                        )
                                    }
                                )
                            }

                            composable<Routes.MedicationProgramDetails> { backStackEntry ->
                                val programDetails: Routes.MedicationProgramDetails = backStackEntry.toRoute()

                                MedicationProgramDetailsScreen(
                                    medicationId = programDetails.medicationId,
                                    userId = programDetails.userId,
                                    onBackClick = { navController.navigateUp() }
                                )
                            }

                            composable<Routes.Settings> {
                                SettingsScreen(
                                    isAssisted = false,
                                    onBackClick = { navController.navigateUp() },
                                    onTreatmentsClick = {
                                        navController.navigate(Routes.Treatments)
                                    },
                                    onDispenserConfigClick = {
                                        navController.navigate(Routes.DispenserConfig)
                                    },
                                    onProfileClick = {
                                        navController.navigate(Routes.Profile)
                                    },
                                    onLogout = {
                                        navController.navigate("splash") {
                                            popUpTo(navController.graph.startDestinationId) { inclusive = true }
                                        }
                                    },
                                    shouldRefreshUserData = shouldRefreshUserData
                                )

                                // Resetar flag após uso
                                LaunchedEffect(shouldRefreshUserData) {
                                    if (shouldRefreshUserData) {
                                        shouldRefreshUserData = false
                                    }
                                }
                            }

                            composable<Routes.Treatments> {
                                TreatmentsScreen(
                                    onBackClick = { navController.navigateUp() },
                                    onNavigateToMedicationDetails = { userId, medicationId ->
                                        navController.navigate(
                                            Routes.MedicationDetails(
                                                userId = userId,
                                                medicationId = medicationId
                                            )
                                        )
                                    }
                                )
                            }

                            composable<Routes.DispenserConfig> {
                                DispenserConfigScreen(
                                    onNavigateBack = { navController.navigateUp() }
                                )
                            }

                            composable<Routes.Profile> {
                                ProfileScreen(
                                    userId = FirebaseAuth.getInstance().currentUser?.uid ?: "",
                                    onBackClick = { navController.navigateUp() },
                                    onDataChanged = {
                                        // Marca que dados foram alterados
                                        shouldRefreshUserData = true
                                    }
                                )
                            }

                            composable<Routes.AssistedSettings> {
                                SettingsScreen(
                                    isAssisted = true,
                                    onBackClick = { navController.navigateUp() },
                                    onTreatmentsClick = {
                                        navController.navigate(Routes.AssistedHome(null))
                                    },
                                    onProfileClick = {
                                        navController.navigate(Routes.Profile)
                                    },
                                    onLogout = {
                                        navController.navigate("splash") {
                                            popUpTo(navController.graph.startDestinationId) { inclusive = true }
                                        }
                                    },
                                    shouldRefreshUserData = shouldRefreshUserData
                                )

                                // Resetar flag após uso
                                LaunchedEffect(shouldRefreshUserData) {
                                    if (shouldRefreshUserData) {
                                        shouldRefreshUserData = false
                                    }
                                }
                            }

                            composable<Routes.AssistedHome> { backStackEntry ->
                                val assistedHome: Routes.AssistedHome = backStackEntry.toRoute()
                                val medicationIdToShow = assistedHome.medicationId

                                AssistedHomeScreen(
                                    initialMedicationIdToShow = medicationIdToShow,
                                    onNavigateToSettings = {
                                        navController.navigate(Routes.AssistedSettings)
                                    },
                                    shouldRefreshUserData = shouldRefreshUserData
                                )

                                // Resetar flag após uso
                                LaunchedEffect(shouldRefreshUserData) {
                                    if (shouldRefreshUserData) {
                                        shouldRefreshUserData = false
                                    }
                                }
                            }
                        }

                        LaunchedEffect(navEvent) {
                            navEvent?.let { event ->
                                when (event) {
                                    is NavigationCommand.NavigateToAssistedHomeWithBottomSheet -> {
                                        val medicationId = event.medicationId

                                        val currentRoute = navController.currentDestination?.route

                                        if (currentRoute?.contains("AssistedHome") == true) {
                                            navController.navigate(Routes.AssistedHome(medicationId = medicationId)) {
                                                popUpTo(Routes.AssistedHome(medicationId = null)) {
                                                    inclusive = true
                                                }
                                                launchSingleTop = true
                                            }
                                        } else {
                                            navController.navigate(Routes.AssistedHome(medicationId = medicationId)) {
                                                popUpTo(0) { inclusive = false }
                                                launchSingleTop = true
                                            }
                                        }
                                    }
                                }
                                navigationEvent.value = null
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        processNotificationExtras(intent)
    }

    // Função que verifica se o dia atual está entre os dias configurados para o alarme
    private fun shouldCreateHistoryForToday(days: List<String>): Boolean {
        // Obtendo o dia da semana atual
        val calendar = java.util.Calendar.getInstance()
        val dayOfWeek = calendar.get(java.util.Calendar.DAY_OF_WEEK)

        // Convertendo o índice do Calendar para o nome do dia em português
        val today = when (dayOfWeek) {
            java.util.Calendar.SUNDAY -> "domingo"
            java.util.Calendar.MONDAY -> "segunda"
            java.util.Calendar.TUESDAY -> "terça"
            java.util.Calendar.WEDNESDAY -> "quarta"
            java.util.Calendar.THURSDAY -> "quinta"
            java.util.Calendar.FRIDAY -> "sexta"
            java.util.Calendar.SATURDAY -> "sábado"
            else -> ""
        }

        // Verificando se algum dos dias configurados contém o dia atual
        return days.any { day ->
            day.lowercase().contains(today)
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permission = android.Manifest.permission.POST_NOTIFICATIONS
            when {
                checkSelfPermission(permission) == android.content.pm.PackageManager.PERMISSION_GRANTED -> {
                    // Permissão já concedida
                }
                else -> {
                    registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
                        if (isGranted) {
                            // Permissão concedida
                        } else {
                            // Permissão negada
                        }
                    }.launch(permission)
                }
            }
        }
    }

    private fun registerFcmToken() {
        val firebaseMessaging = FirebaseMessaging.getInstance()

        firebaseMessaging.token.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val token = task.result

                val userId = FirebaseAuth.getInstance().currentUser?.uid
                if (userId != null) {
                    val db = FirebaseFirestore.getInstance()
                    db.collection("users").document(userId)
                        .update("fcmToken", token)
                        .addOnSuccessListener {
                        }
                        .addOnFailureListener { e ->
                        }
                }
            }
        }
    }

    private fun processNotificationExtras(intent: Intent?) {
        if (intent == null) return

        val isFromNotification = intent.action == "br.ifsp.lembremed.OPEN_MEDICATION" ||
                                 (intent.hasExtra("medicationId") && intent.hasExtra("from"))

        if (intent.hasExtra("medicationId")) {
            val medicationId = intent.getStringExtra("medicationId") ?: ""

            if (medicationId.isNotEmpty() && isFromNotification) {
                navigationEvent.value = NavigationCommand.NavigateToAssistedHomeWithBottomSheet(
                    medicationId = medicationId
                )

                intent.action = Intent.ACTION_MAIN
                intent.data = null
                intent.removeExtra("medicationId")
                intent.removeExtra("userId")
                intent.removeExtra("medicationName")
                intent.removeExtra("from")
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    LembreMedTheme {
        Greeting("Android")
    }
}