package br.ifsp.lembremed.home.presentation.viewModel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.ifsp.lembremed.home.data.datasource.AlarmDataSource
import br.ifsp.lembremed.home.data.datasource.HomeDataSource
import br.ifsp.lembremed.home.data.model.Assisted
import br.ifsp.lembremed.home.data.model.Medication
import br.ifsp.lembremed.home.domain.usecase.ComposeMedicationsForDateUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.time.LocalDate

class HomeViewModel(
    private val homeDataSource: HomeDataSource,
    private val alarmDataSource: AlarmDataSource,
    private val composeForDate: ComposeMedicationsForDateUseCase
) : ViewModel() {

    private val _assistedList = MutableStateFlow<List<Assisted>>(emptyList())
    val assistedList = _assistedList.asStateFlow()

    private val _selectedAssisted = MutableStateFlow<Assisted?>(null)
    val selectedAssisted = _selectedAssisted.asStateFlow()

    private val _medications = MutableStateFlow<List<Medication>>(emptyList())
    val medications = _medications.asStateFlow()

    private val _medicationsToday = MutableStateFlow<List<Medication>>(emptyList())
    val medicationsToday = _medicationsToday.asStateFlow()

    private val _medicationsTomorrow = MutableStateFlow<List<Medication>>(emptyList())
    val medicationsTomorrow = _medicationsTomorrow.asStateFlow()


    private val _isLoadingTreatments = MutableStateFlow(false)
    val isLoadingTreatments: StateFlow<Boolean> = _isLoadingTreatments.asStateFlow()


    private val _userName = MutableStateFlow<String>("Usuário")
    val userName = _userName.asStateFlow()

    fun fetchAssisted() {
        viewModelScope.launch {
            val assisteds = homeDataSource.fetchAssisteds()
            _assistedList.value = assisteds
            fetchUserName()
        }
    }

    fun refreshUserName() {
        fetchUserName()
    }

    private fun fetchUserName() {
        viewModelScope.launch {
            try {
                val currentUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
                if (currentUser != null) {
                    // Primeiro tenta obter o displayName
                    val displayName = currentUser.displayName
                    if (!displayName.isNullOrEmpty()) {
                        _userName.value = displayName
                        return@launch
                    }

                    // Se não tiver displayName, tenta buscar do Firestore
                    val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                    val userDoc = firestore.collection("users")
                        .document(currentUser.uid)
                        .get()
                        .await()

                    if (userDoc.exists()) {
                        val name = userDoc.getString("name") ?: userDoc.getString("username")
                        if (!name.isNullOrEmpty()) {
                            _userName.value = name
                        }
                    }
                }
            } catch (e: Exception) {
                // Log.e("HomeViewModel", "Erro ao buscar nome do usuário: ${e.message}")
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun selectAssisted(assisted: Assisted) {
        _selectedAssisted.value = assisted
        refreshForAssisted(assisted.id)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun refreshForAssisted(assistedId: String) {
        viewModelScope.launch {
            _isLoadingTreatments.value = true
            try {
                val meds = homeDataSource.fetchMedicationsForAssisted(assistedId)
                val alarms = alarmDataSource.fetchAlarmsForAssisted(assistedId)

                val currentDate = LocalDate.now()

                val tomorrow = currentDate.plusDays(1)

                _medications.value = meds
                _medicationsToday.value = composeForDate.execute(meds, alarms, currentDate)
                _medicationsTomorrow.value = composeForDate.execute(meds, alarms, tomorrow)
            } finally {
                _isLoadingTreatments.value = false
            }
        }
    }
}
