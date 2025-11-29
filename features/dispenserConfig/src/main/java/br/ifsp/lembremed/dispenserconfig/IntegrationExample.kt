package br.ifsp.lembremed.dispenserconfig.example

/**
 * EXEMPLO DE INTEGRAÇÃO DA FEATURE DISPENSER CONFIG
 *
 * Este arquivo mostra como integrar a feature de configuração do dispensador
 * no seu aplicativo LembreMed.
 */

// ==========================================
// 1. INICIALIZAÇÃO NO APPLICATION OU MAIN ACTIVITY
// ==========================================

/*
import android.app.Application
import br.ifsp.lembremed.dispenserconfig.DispenserConfigInitializer
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class LembreMedApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        // Inicializar Koin (se ainda não estiver)
        startKoin {
            androidContext(this@LembreMedApplication)
            modules(/* outros módulos */)
        }

        // Inicializar o módulo de Dispenser Config
        DispenserConfigInitializer.initialize(this)
    }
}
*/

// ==========================================
// 2. NAVEGAÇÃO COM COMPOSE NAVIGATION
// ==========================================

/*
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import br.ifsp.lembremed.dispenserconfig.presentation.screens.DispenserConfigScreen

fun NavGraphBuilder.dispenserConfigNavigation(navController: NavHostController) {
    composable("dispenser_config") {
        DispenserConfigScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }
}

// No seu NavHost:
NavHost(navController = navController, startDestination = "home") {
    // ... outras rotas
    dispenserConfigNavigation(navController)
}

// Para navegar:
navController.navigate("dispenser_config")
*/

// ==========================================
// 3. SOLICITAÇÃO DE PERMISSÕES BLUETOOTH
// ==========================================

/*
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

@Composable
fun RequestBluetoothPermissions(onPermissionsGranted: () -> Unit) {
    val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        arrayOf(
            Manifest.permission.BLUETOOTH_CONNECT,
            Manifest.permission.BLUETOOTH_SCAN
        )
    } else {
        arrayOf(
            Manifest.permission.BLUETOOTH,
            Manifest.permission.BLUETOOTH_ADMIN
        )
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissionsMap ->
        if (permissionsMap.values.all { it }) {
            onPermissionsGranted()
        }
    }

    LaunchedEffect(Unit) {
        launcher.launch(permissions)
    }
}
*/

// ==========================================
// 4. INTEGRAÇÃO COM OUTRAS FEATURES
// ==========================================

/*
// Se você quiser usar o BluetoothManager em outras partes do app:
import br.ifsp.lembremed.dispenserconfig.data.repository.BluetoothManager
import org.koin.android.ext.android.inject

class MedicationReminderActivity : ComponentActivity() {
    private val bluetoothManager: BluetoothManager by inject()

    fun dispenseNow(compartmentNumber: Int) {
        lifecycleScope.launch {
            if (bluetoothManager.isConnected()) {
                bluetoothManager.sendCommand("DISPENSE:$compartmentNumber\n")
            } else {
                // Navegar para tela de configuração
            }
        }
    }
}
*/

// ==========================================
// 5. EXEMPLO DE USO COM VIEWMODEL PERSONALIZADO
// ==========================================

/*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.ifsp.lembremed.dispenserconfig.data.repository.BluetoothManager
import kotlinx.coroutines.launch

class MedicationViewModel(
    private val bluetoothManager: BluetoothManager
) : ViewModel() {

    fun dispenseMedication(compartment: Int) {
        viewModelScope.launch {
            if (!bluetoothManager.isConnected()) {
                // Mostrar mensagem para conectar primeiro
                return@launch
            }

            val result = bluetoothManager.sendCommand("DISPENSE:$compartment\n")
            if (result.isSuccess) {
                // Registrar que medicamento foi dispensado
                // Atualizar histórico, etc.
            }
        }
    }

    fun checkConnection(): Boolean {
        return bluetoothManager.isConnected()
    }
}
*/

// ==========================================
// 6. BOTÃO DE ACESSO RÁPIDO NAS CONFIGURAÇÕES
// ==========================================

/*
@Composable
fun SettingsScreen(navController: NavHostController) {
    Column {
        // ... outras configurações

        SettingsItem(
            title = "Configurar Dispensador",
            subtitle = "Conectar Arduino via Bluetooth",
            icon = Icons.Filled.Bluetooth,
            onClick = {
                navController.navigate("dispenser_config")
            }
        )
    }
}
*/

// ==========================================
// 7. MONITORAMENTO DE STATUS DE CONEXÃO
// ==========================================

/*
import br.ifsp.lembremed.dispenserconfig.data.model.ConnectionState
import br.ifsp.lembremed.dispenserconfig.data.repository.BluetoothManager
import kotlinx.coroutines.flow.collect

@Composable
fun HomeScreen() {
    val bluetoothManager: BluetoothManager = koinInject()
    val connectionState by bluetoothManager.connectionState.collectAsState()

    Column {
        // Mostrar indicador de conexão
        when (connectionState) {
            is ConnectionState.Connected -> {
                ConnectionIndicator(
                    text = "Dispensador Conectado",
                    color = Color.Green
                )
            }
            is ConnectionState.Disconnected -> {
                ConnectionIndicator(
                    text = "Dispensador Desconectado",
                    color = Color.Gray
                )
            }
            else -> { /* ... */ }
        }

        // ... resto da tela
    }
}
*/

