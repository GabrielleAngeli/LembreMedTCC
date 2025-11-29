package br.ifsp.lembremed.dispenserconfig.data.model

data class BluetoothDevice(
    val name: String,
    val address: String,
    val isPaired: Boolean = false,
    val isConnected: Boolean = false
)

