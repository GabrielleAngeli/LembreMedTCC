package br.ifsp.lembremed.dispenserconfig.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.ifsp.lembremed.dispenserconfig.data.model.BluetoothDevice
import br.ifsp.lembremed.dispenserconfig.data.repository.BluetoothManager
import br.ifsp.lembremed.dispenserconfig.domain.repository.MedicationRepository
import br.ifsp.lembremed.dispenserconfig.presentation.state.DispenserConfigUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DispenserConfigViewModel(
    private val bluetoothManager: BluetoothManager,
    private val medicationRepository: MedicationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DispenserConfigUiState())
    val uiState: StateFlow<DispenserConfigUiState> = _uiState.asStateFlow()

    init {
        observeConnectionState()
        observeDiscoveredDevices()
        observeScanningState()
        observeReceivedMessages()
    }

    private fun observeConnectionState() {
        viewModelScope.launch {
            bluetoothManager.connectionState.collect { state ->
                _uiState.update { it.copy(connectionState = state) }
            }
        }
    }

    private fun observeDiscoveredDevices() {
        viewModelScope.launch {
            bluetoothManager.discoveredDevices.collect { devices ->
                _uiState.update {
                    it.copy(
                        pairedDevices = devices,
                        isBluetoothEnabled = bluetoothManager.isBluetoothEnabled()
                    )
                }
            }
        }
    }

    private fun observeScanningState() {
        viewModelScope.launch {
            bluetoothManager.isScanning.collect { isScanning ->
                _uiState.update { it.copy(isLoading = isScanning) }
            }
        }
    }

    private fun observeReceivedMessages() {
        viewModelScope.launch {
            bluetoothManager.receivedMessages.collect { messages ->
                _uiState.update { it.copy(receivedMessages = messages) }
            }
        }
    }

    fun startDeviceDiscovery() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val isEnabled = bluetoothManager.isBluetoothEnabled()
            _uiState.update { it.copy(isBluetoothEnabled = isEnabled) }

            if (isEnabled) {
                bluetoothManager.startDiscovery()
            } else {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun stopDeviceDiscovery() {
        bluetoothManager.stopDiscovery()
    }

    fun loadPairedDevices() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val isEnabled = bluetoothManager.isBluetoothEnabled()
            val devices = if (isEnabled) {
                bluetoothManager.getPairedDevices()
            } else {
                emptyList()
            }

            _uiState.update {
                it.copy(
                    pairedDevices = devices,
                    isBluetoothEnabled = isEnabled,
                    isLoading = false
                )
            }
        }
    }

    fun pairDevice(device: BluetoothDevice) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            val result = bluetoothManager.pairDevice(device.address)

            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        testResult = "Pareamento iniciado com ${device.name}"
                    )
                }
                // Aguardar um pouco e reconectar para atualizar a lista
                kotlinx.coroutines.delay(2000)
                startDeviceDiscovery()
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Erro ao parear: ${result.exceptionOrNull()?.message}"
                    )
                }
            }
        }
    }

    fun connectToDevice(device: BluetoothDevice) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    selectedDevice = device,
                    errorMessage = null
                )
            }

            val result = bluetoothManager.connectToDevice(device.address)

            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = result.exceptionOrNull()?.message
                )
            }
        }
    }

    fun disconnect() {
        bluetoothManager.disconnect()
        _uiState.update {
            it.copy(
                selectedDevice = null,
                testResult = null
            )
        }
    }

    fun sendTestCommand() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, testResult = null) }

            val result = bluetoothManager.sendCommand("TEST\n")

            _uiState.update {
                it.copy(
                    isLoading = false,
                    testResult = if (result.isSuccess) {
                        "Comando enviado com sucesso!"
                    } else {
                        "Erro ao enviar comando: ${result.exceptionOrNull()?.message}"
                    }
                )
            }
        }
    }

    fun dispenseCompartment(compartmentNumber: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val command = "DISPENSE:$compartmentNumber\n"
            val result = bluetoothManager.sendCommand(command)

            _uiState.update {
                it.copy(
                    isLoading = false,
                    testResult = if (result.isSuccess) {
                        "Compartimento $compartmentNumber dispensado!"
                    } else {
                        "Erro: ${result.exceptionOrNull()?.message}"
                    }
                )
            }
        }
    }

    fun syncMedications(medications: List<br.ifsp.lembremed.dispenserconfig.data.model.MedicationSchedule>) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, testResult = null) }

            val result = bluetoothManager.syncMedicationsWithDispenser(medications)

            _uiState.update {
                it.copy(
                    isLoading = false,
                    testResult = if (result.isSuccess) {
                        "Medicamentos sincronizados com sucesso!"
                    } else {
                        "Erro ao sincronizar: ${result.exceptionOrNull()?.message}"
                    }
                )
            }
        }
    }

    fun syncMedicationsFromFirebase() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, testResult = null) }

            android.util.Log.d("DispenserConfigViewModel", "Iniciando sincronização do Firebase")

            // Buscar medicamentos do Firebase
            val medicationsResult = medicationRepository.getMedicationsForSync()

            if (medicationsResult.isFailure) {
                val error = medicationsResult.exceptionOrNull()?.message ?: "Erro desconhecido"
                android.util.Log.e("DispenserConfigViewModel", "Erro ao buscar medicamentos: $error")
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Erro ao buscar medicamentos: $error"
                    )
                }
                return@launch
            }

            val medications = medicationsResult.getOrNull() ?: emptyList()
            android.util.Log.d("DispenserConfigViewModel", "Medicamentos obtidos: ${medications.size}")

            if (medications.isEmpty()) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Nenhum medicamento configurado encontrado"
                    )
                }
                return@launch
            }

            // Enviar para o Arduino
            val syncResult = bluetoothManager.syncMedicationsWithDispenser(medications)

            _uiState.update {
                it.copy(
                    isLoading = false,
                    testResult = if (syncResult.isSuccess) {
                        "✅ ${medications.size} medicamento(s) sincronizado(s) com sucesso!"
                    } else {
                        "Erro ao enviar para Arduino: ${syncResult.exceptionOrNull()?.message}"
                    }
                )
            }
        }
    }

    fun sendCustomJson(jsonString: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, testResult = null) }

            val result = bluetoothManager.sendMedicationData(jsonString)

            _uiState.update {
                it.copy(
                    isLoading = false,
                    testResult = if (result.isSuccess) {
                        "Dados enviados com sucesso!"
                    } else {
                        "Erro ao enviar: ${result.exceptionOrNull()?.message}"
                    }
                )
            }
        }
    }

    fun clearTestResult() {
        _uiState.update { it.copy(testResult = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun clearReceivedMessages() {
        bluetoothManager.clearReceivedMessages()
    }

    override fun onCleared() {
        super.onCleared()
        bluetoothManager.cleanup()
    }
}
