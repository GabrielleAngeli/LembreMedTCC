package br.ifsp.lembremed.dispenserconfig.data.repository

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import br.ifsp.lembremed.dispenserconfig.data.model.ConnectionState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID

class BluetoothManager(private val context: Context) {

    private val bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()
    private var bluetoothSocket: BluetoothSocket? = null
    private var inputStream: InputStream? = null
    private var outputStream: OutputStream? = null

    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    val connectionState: StateFlow<ConnectionState> = _connectionState

    private val _discoveredDevices = MutableStateFlow<List<br.ifsp.lembremed.dispenserconfig.data.model.BluetoothDevice>>(emptyList())
    val discoveredDevices: StateFlow<List<br.ifsp.lembremed.dispenserconfig.data.model.BluetoothDevice>> = _discoveredDevices

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning

    private val _receivedMessages = MutableStateFlow<List<String>>(emptyList())
    val receivedMessages: StateFlow<List<String>> = _receivedMessages

    private var listeningJob: kotlinx.coroutines.Job? = null

    // UUID padrão para comunicação serial SPP (Serial Port Profile)
    private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    companion object {
        private const val TAG = "BluetoothManager"
    }

    private val deviceDiscoveryReceiver = object : BroadcastReceiver() {
        @SuppressLint("MissingPermission")
        override fun onReceive(context: Context?, intent: Intent?) {
            android.util.Log.d(TAG, "BroadcastReceiver onReceive chamado: ${intent?.action}")

            when (intent?.action) {
                BluetoothDevice.ACTION_FOUND -> {
                    android.util.Log.d(TAG, "Dispositivo encontrado!")

                    if (!hasBluetoothPermissions()) {
                        android.util.Log.e(TAG, "Sem permissões Bluetooth no receiver")
                        return
                    }

                    val device: BluetoothDevice? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                    }

                    device?.let {
                        val deviceName = it.name ?: "Dispositivo Desconhecido"
                        val deviceAddress = it.address
                        val isPaired = it.bondState == BluetoothDevice.BOND_BONDED

                        android.util.Log.d(TAG, "Dispositivo: $deviceName ($deviceAddress), Pareado: $isPaired")

                        val newDevice = br.ifsp.lembremed.dispenserconfig.data.model.BluetoothDevice(
                            name = deviceName,
                            address = deviceAddress,
                            isPaired = isPaired,
                            isConnected = false
                        )

                        // Adicionar dispositivo se ainda não estiver na lista
                        val currentList = _discoveredDevices.value.toMutableList()
                        if (currentList.none { d -> d.address == deviceAddress }) {
                            currentList.add(newDevice)
                            _discoveredDevices.value = currentList
                            android.util.Log.d(TAG, "Dispositivo adicionado à lista. Total: ${currentList.size}")
                        }
                    }
                }
                BluetoothAdapter.ACTION_DISCOVERY_STARTED -> {
                    android.util.Log.d(TAG, "Descoberta iniciada (via broadcast)")
                    _isScanning.value = true
                }
                BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> {
                    android.util.Log.d(TAG, "Descoberta finalizada (via broadcast)")
                    _isScanning.value = false
                }
            }
        }
    }

    fun isBluetoothEnabled(): Boolean {
        return bluetoothAdapter?.isEnabled == true
    }

    @SuppressLint("MissingPermission")
    fun getPairedDevices(): List<br.ifsp.lembremed.dispenserconfig.data.model.BluetoothDevice> {
        if (!hasBluetoothPermissions()) {
            return emptyList()
        }

        val pairedDevices = bluetoothAdapter?.bondedDevices ?: return emptyList()
        return pairedDevices.map { device ->
            br.ifsp.lembremed.dispenserconfig.data.model.BluetoothDevice(
                name = device.name ?: "Dispositivo Desconhecido",
                address = device.address,
                isPaired = true,
                isConnected = false
            )
        }
    }

    @SuppressLint("MissingPermission")
    fun startDiscovery() {
        if (!hasBluetoothPermissions()) {
            android.util.Log.e(TAG, "Permissões Bluetooth não concedidas")
            return
        }

        android.util.Log.d(TAG, "Iniciando descoberta de dispositivos")

        // Parar descoberta anterior se existir
        try {
            context.unregisterReceiver(deviceDiscoveryReceiver)
            android.util.Log.d(TAG, "Receiver anterior desregistrado")
        } catch (e: IllegalArgumentException) {
            // Receiver não estava registrado
        }

        // Cancelar descoberta anterior se existir
        if (bluetoothAdapter?.isDiscovering == true) {
            android.util.Log.d(TAG, "Cancelando descoberta anterior")
            bluetoothAdapter.cancelDiscovery()
            Thread.sleep(500) // Aguardar cancelamento
        }

        // Registrar o BroadcastReceiver
        val filter = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_FOUND)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_STARTED)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
            priority = IntentFilter.SYSTEM_HIGH_PRIORITY
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(
                    deviceDiscoveryReceiver,
                    filter,
                    Context.RECEIVER_EXPORTED
                )
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.registerReceiver(
                    deviceDiscoveryReceiver,
                    filter,
                    null,
                    null,
                    Context.RECEIVER_EXPORTED
                )
            } else {
                context.registerReceiver(deviceDiscoveryReceiver, filter)
            }
            android.util.Log.d(TAG, "BroadcastReceiver registrado com sucesso")
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Erro ao registrar receiver: ${e.message}", e)
            return
        }

        // Limpar lista anterior
        _discoveredDevices.value = emptyList()

        // Adicionar dispositivos pareados primeiro
        val pairedDevices = getPairedDevices()
        android.util.Log.d(TAG, "Dispositivos pareados: ${pairedDevices.size}")
        _discoveredDevices.value = pairedDevices

        // Iniciar descoberta
        val started = bluetoothAdapter?.startDiscovery() ?: false
        android.util.Log.d(TAG, "Descoberta iniciada pelo adapter: $started")

        if (started) {
            _isScanning.value = true
            android.util.Log.d(TAG, "Estado de scanning ativado manualmente")
        } else {
            android.util.Log.e(TAG, "FALHA ao iniciar descoberta!")
        }
    }

    @SuppressLint("MissingPermission")
    fun stopDiscovery() {
        if (!hasBluetoothPermissions()) {
            return
        }

        try {
            context.unregisterReceiver(deviceDiscoveryReceiver)
        } catch (e: IllegalArgumentException) {
            // Receiver não estava registrado
        }

        bluetoothAdapter?.cancelDiscovery()
        _isScanning.value = false
    }

    @SuppressLint("MissingPermission")
    suspend fun pairDevice(deviceAddress: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            if (!hasBluetoothPermissions()) {
                return@withContext Result.failure(SecurityException("Permissões necessárias não concedidas"))
            }

            val device = bluetoothAdapter?.getRemoteDevice(deviceAddress)
                ?: return@withContext Result.failure(Exception("Dispositivo não encontrado"))

            // Tentar parear
            val method = device.javaClass.getMethod("createBond")
            val result = method.invoke(device) as Boolean

            if (result) {
                Result.success(true)
            } else {
                Result.failure(Exception("Falha ao parear dispositivo"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun connectToDevice(deviceAddress: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            if (!hasBluetoothPermissions()) {
                _connectionState.value = ConnectionState.Error("Permissões de Bluetooth não concedidas")
                return@withContext Result.failure(SecurityException("Permissões necessárias não concedidas"))
            }

            _connectionState.value = ConnectionState.Connecting

            val device = bluetoothAdapter?.getRemoteDevice(deviceAddress)
                ?: return@withContext Result.failure(Exception("Dispositivo não encontrado"))

            // Criar socket Bluetooth
            bluetoothSocket = device.createRfcommSocketToServiceRecord(SPP_UUID)

            // Cancelar descoberta para melhorar performance
            bluetoothAdapter?.cancelDiscovery()

            // Conectar ao dispositivo
            bluetoothSocket?.connect()

            // Obter streams de entrada e saída
            inputStream = bluetoothSocket?.inputStream
            outputStream = bluetoothSocket?.outputStream

            _connectionState.value = ConnectionState.Connected(device.name ?: "Arduino")

            // Iniciar escuta contínua de mensagens
            startListening()

            Result.success(true)
        } catch (e: IOException) {
            _connectionState.value = ConnectionState.Error("Falha na conexão: ${e.message}")
            disconnect()
            Result.failure(e)
        } catch (e: Exception) {
            _connectionState.value = ConnectionState.Error("Erro: ${e.message}")
            disconnect()
            Result.failure(e)
        }
    }

    /**
     * Inicia escuta contínua de mensagens do Arduino
     */
    private fun startListening() {
        listeningJob?.cancel() // Cancelar job anterior se existir

        listeningJob = CoroutineScope(Dispatchers.IO).launch {
            android.util.Log.d(TAG, "Iniciando escuta contínua de mensagens do Arduino")

            try {
                val buffer = ByteArray(1024)
                val stringBuilder = StringBuilder()

                while (bluetoothSocket?.isConnected == true && isActive) {
                    try {
                        val bytesAvailable = inputStream?.available() ?: 0

                        if (bytesAvailable > 0) {
                            val bytes = inputStream?.read(buffer) ?: 0
                            if (bytes > 0) {
                                val receivedData = String(buffer, 0, bytes)
                                stringBuilder.append(receivedData)

                                // Processar mensagens completas (terminadas com \n)
                                val messages = stringBuilder.toString().split("\n")

                                // Processar todas as mensagens completas
                                for (i in 0 until messages.size - 1) {
                                    val message = messages[i].trim()
                                    if (message.isNotEmpty()) {
                                        android.util.Log.d(TAG, "Mensagem recebida do Arduino: $message")
                                        addReceivedMessage(message)
                                    }
                                }

                                // Manter a última parte incompleta no buffer
                                stringBuilder.clear()
                                stringBuilder.append(messages.last())
                            }
                        } else {
                            // Pequeno delay para evitar uso excessivo de CPU
                            delay(100)
                        }
                    } catch (e: IOException) {
                        android.util.Log.e(TAG, "Erro ao ler dados durante escuta: ${e.message}")
                        break
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e(TAG, "Erro na escuta contínua: ${e.message}", e)
            }

            android.util.Log.d(TAG, "Escuta contínua finalizada")
        }
    }

    /**
     * Adiciona mensagem recebida à lista (mantém últimas 50 mensagens)
     */
    private fun addReceivedMessage(message: String) {
        val currentMessages = _receivedMessages.value.toMutableList()
        val timestamp = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
            .format(java.util.Date())
        val formattedMessage = "[$timestamp] $message"

        currentMessages.add(0, formattedMessage) // Adiciona no início da lista

        // Manter apenas as últimas 50 mensagens
        if (currentMessages.size > 50) {
            currentMessages.removeLast()
        }

        _receivedMessages.value = currentMessages
    }

    /**
     * Limpa o histórico de mensagens recebidas
     */
    fun clearReceivedMessages() {
        _receivedMessages.value = emptyList()
    }

    suspend fun sendCommand(command: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            if (bluetoothSocket?.isConnected != true) {
                return@withContext Result.failure(Exception("Dispositivo não conectado"))
            }

            outputStream?.write(command.toByteArray())
            outputStream?.flush()

            Result.success(true)
        } catch (e: IOException) {
            _connectionState.value = ConnectionState.Error("Erro ao enviar comando: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun sendMedicationData(jsonData: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            if (bluetoothSocket?.isConnected != true) {
                android.util.Log.e(TAG, "Tentando enviar dados sem conexão")
                return@withContext Result.failure(Exception("Dispositivo não conectado"))
            }

            android.util.Log.d(TAG, "Enviando JSON para Arduino: $jsonData")

            // Enviar marcador de início
            outputStream?.write("START_JSON\n".toByteArray())
            outputStream?.flush()
            Thread.sleep(100)

            // Enviar dados em chunks para evitar overflow do buffer
            val chunkSize = 128
            val chunks = jsonData.chunked(chunkSize)

            android.util.Log.d(TAG, "Total de chunks: ${chunks.size}")

            chunks.forEachIndexed { index, chunk ->
                outputStream?.write(chunk.toByteArray())
                outputStream?.flush()
                android.util.Log.d(TAG, "Chunk $index enviado (${chunk.length} bytes)")
                Thread.sleep(50) // Pequeno delay entre chunks
            }

            // Enviar marcador de fim
            Thread.sleep(100)
            outputStream?.write("\nEND_JSON\n".toByteArray())
            outputStream?.flush()

            android.util.Log.d(TAG, "JSON enviado com sucesso")
            Result.success(true)
        } catch (e: IOException) {
            android.util.Log.e(TAG, "Erro ao enviar dados: ${e.message}", e)
            _connectionState.value = ConnectionState.Error("Erro ao enviar dados: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun syncMedicationsWithDispenser(medications: List<br.ifsp.lembremed.dispenserconfig.data.model.MedicationSchedule>): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            if (medications.isEmpty()) {
                android.util.Log.w(TAG, "Nenhum medicamento para sincronizar")
                return@withContext Result.failure(Exception("Nenhum medicamento para sincronizar"))
            }

            val dispenserData = br.ifsp.lembremed.dispenserconfig.data.model.DispenserData(
                medications = medications,
                timestamp = System.currentTimeMillis(),
                tzOffsetMinutes = -180  // UTC-3 (Brasil)
            )

            // Converter para JSON (com configuração para não omitir valores padrão)
            val json = kotlinx.serialization.json.Json {
                encodeDefaults = true  // Incluir valores padrão na serialização
                prettyPrint = false
            }

            val jsonString = json.encodeToString(
                br.ifsp.lembremed.dispenserconfig.data.model.DispenserData.serializer(),
                dispenserData
            )

            android.util.Log.d(TAG, "Sincronizando ${medications.size} medicamentos")
            sendMedicationData(jsonString)
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Erro ao sincronizar medicamentos: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun readData(): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (bluetoothSocket?.isConnected != true) {
                return@withContext Result.failure(Exception("Dispositivo não conectado"))
            }

            val buffer = ByteArray(1024)
            val bytes = inputStream?.read(buffer) ?: 0
            val data = String(buffer, 0, bytes)

            Result.success(data)
        } catch (e: IOException) {
            _connectionState.value = ConnectionState.Error("Erro ao ler dados: ${e.message}")
            Result.failure(e)
        }
    }

    fun disconnect() {
        try {
            inputStream?.close()
            outputStream?.close()
            bluetoothSocket?.close()

            inputStream = null
            outputStream = null
            bluetoothSocket = null

            _connectionState.value = ConnectionState.Disconnected
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }

    fun isConnected(): Boolean {
        return bluetoothSocket?.isConnected == true
    }

    fun cleanup() {
        stopDiscovery()
        disconnect()
    }

    private fun hasBluetoothPermissions(): Boolean {
        val hasLocationPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        }

        android.util.Log.d(TAG, "Verificando permissões - Localização: $hasLocationPermission")

        val bluetoothPermissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val hasConnect = ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
            val hasScan = ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_SCAN
            ) == PackageManager.PERMISSION_GRANTED

            android.util.Log.d(TAG, "Android 12+: BLUETOOTH_CONNECT=$hasConnect, BLUETOOTH_SCAN=$hasScan")
            hasConnect && hasScan && hasLocationPermission
        } else {
            val hasBluetooth = ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH
            ) == PackageManager.PERMISSION_GRANTED
            val hasAdmin = ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_ADMIN
            ) == PackageManager.PERMISSION_GRANTED

            android.util.Log.d(TAG, "Android <12: BLUETOOTH=$hasBluetooth, BLUETOOTH_ADMIN=$hasAdmin")
            hasBluetooth && hasAdmin && hasLocationPermission
        }

        android.util.Log.d(TAG, "Resultado final permissões: $bluetoothPermissions")
        return bluetoothPermissions
    }
}
