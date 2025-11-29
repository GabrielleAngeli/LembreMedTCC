package br.ifsp.lembremed.dispenserconfig.presentation.state

import br.ifsp.lembremed.dispenserconfig.data.model.BluetoothDevice
import br.ifsp.lembremed.dispenserconfig.data.model.ConnectionState

data class DispenserConfigUiState(
    val pairedDevices: List<BluetoothDevice> = emptyList(),
    val connectionState: ConnectionState = ConnectionState.Disconnected,
    val isBluetoothEnabled: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val selectedDevice: BluetoothDevice? = null,
    val testResult: String? = null,
    val receivedMessages: List<String> = emptyList()
)
