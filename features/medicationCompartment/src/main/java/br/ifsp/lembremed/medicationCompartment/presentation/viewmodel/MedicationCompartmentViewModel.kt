package br.ifsp.lembremed.medicationCompartment.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.ifsp.lembred.core.database.entities.MedicationCompartmentAssignmentEntity
import br.ifsp.lembremed.medicationCompartment.data.datasource.CompartmentRemoteDataSource
import br.ifsp.lembremed.medicationCompartment.domain.usecase.ClearLocalAssignmentsUseCase
import br.ifsp.lembremed.medicationCompartment.domain.usecase.DeleteAssignmentUseCase
import br.ifsp.lembremed.medicationCompartment.domain.usecase.GetLocalAssignmentsUseCase
import br.ifsp.lembremed.medicationCompartment.domain.usecase.SaveLocalAssignmentUseCase
import br.ifsp.lembremed.medicationCompartment.presentation.screens.Compartment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MedicationCompartmentViewModel(
    private val saveLocalUseCase: SaveLocalAssignmentUseCase,
    private val getLocalUseCase: GetLocalAssignmentsUseCase,
    private val clearLocalUseCase: ClearLocalAssignmentsUseCase,
    private val deleteAssignmentUseCase: DeleteAssignmentUseCase,
    private val remoteDataSource: CompartmentRemoteDataSource
) : ViewModel() {
    private val _assistedId = MutableStateFlow<String?>(null)
    val assistedId: StateFlow<String?> = _assistedId

    private val _medicationId = MutableStateFlow<String?>(null)
    val medicationId: StateFlow<String?> = _medicationId

    private val _compartments = MutableStateFlow<List<Compartment>>(emptyList())
    val compartments: StateFlow<List<Compartment>> = _compartments

    var selectedCompartment by mutableStateOf<Compartment?>(null)
        private set

    private var lastCreatedCompartmentId: String? = null

    private val defaultCompartments = listOf(
        Compartment("1", "Compartimento 1", Color(0xFFFFC0CB)),
        Compartment("2", "Compartimento 2", Color.Blue),
        Compartment("3", "Compartimento 3", Color.Yellow),
        Compartment("4", "Compartimento 4", Color.Green)
    )

    fun setLastCreatedCompartment(compartmentId: String) {
        lastCreatedCompartmentId = compartmentId
    }

    fun setAssistedIdAndMedicationId(assistedId: String, medicationId: String) {
        _assistedId.value = assistedId
        _medicationId.value = medicationId
        loadCompartments(assistedId)
    }

    private fun loadCompartments(userId: String) {
        _compartments.value = defaultCompartments
    }

    fun deleteLastCreatedCompartment(medicationId: String, assistedId: String) {
        val userId = assistedId

        viewModelScope.launch(Dispatchers.IO) {
            try {
                // Pegar o compartimento antes de deletar
                val assignment = getLocalUseCase().find { 
                    it.userId == userId && it.medicationId == medicationId 
                }
                
                // Deletar localmente
                deleteAssignmentUseCase(medicationId, userId)
                
                // Liberar no Firebase
                assignment?.let {
                    try {
                        remoteDataSource.releaseCompartment(userId, it.compartmentId)
                    } catch (e: Exception) {
                        println("Erro ao liberar compartimento no Firebase: ${e.message}")
                    }
                }
                
                lastCreatedCompartmentId = null
            } catch (e: Exception) {
                println("Erro ao deletar compartimento: ${e.message}")
                println("Causa: ${e.cause}")
            }
        }
    }


    fun selectCompartment(compartment: Compartment) {
        selectedCompartment = compartment
    }

    fun saveLocally(userId: String, medicationId: String, onResult: (Boolean, String?) -> Unit) {
        val compartment = selectedCompartment ?: return

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val assignments = getLocalUseCase()
                val isCompartmentUsedLocally = assignments.any {
                    it.userId == userId && it.compartmentId == compartment.id
                }
                val isCompartmentAvailable = try {
                    remoteDataSource.isCompartmentAvailable(userId, compartment.id)
                } catch (e: Exception) {
                    true
                }
                val isMedicationAssigned = try {
                    remoteDataSource.isMedicationAlreadyAssigned(userId, medicationId)
                } catch (e: Exception) {
                    false
                }

                when {
                    isMedicationAssigned -> onResult(false, "Este medicamento já está cadastrado em um compartimento.")
                    !isCompartmentAvailable ->
                        onResult(false, "Este compartimento já está ocupado por outro medicamento.")
                    else -> {
                        val entity = MedicationCompartmentAssignmentEntity(
                            userId = userId,
                            medicationId = medicationId,
                            compartmentId = compartment.id
                        )
                        saveLocalUseCase(entity)
                        onResult(true, null)
                    }
                }
            } catch (e: Exception) {
                onResult(false, "Erro ao salvar compartimento: ${e.message}")
            }
        }
    }

    fun onBackPressed(currentMedicationId: String, userId: String) {
        viewModelScope.launch {
            try {
                // Pegar o compartimento antes de deletar
                val assignment = getLocalUseCase().find { 
                    it.userId == userId && it.medicationId == currentMedicationId 
                }
                
                // Deletar localmente
                deleteAssignmentUseCase(currentMedicationId, userId)
                
                // Liberar no Firebase
                assignment?.let {
                    try {
                        remoteDataSource.releaseCompartment(userId, it.compartmentId)
                    } catch (e: Exception) {
                        println("Erro ao liberar compartimento no Firebase: ${e.message}")
                    }
                }
            } catch (e: Exception) {
                println("Erro ao deletar compartimento: ${e.message}")
            }
        }
    }

    fun getAllAssignments(onResult: (List<MedicationCompartmentAssignmentEntity>) -> Unit) {
        viewModelScope.launch {
            onResult(getLocalUseCase())
        }
    }

    fun clearAssignments() {
        viewModelScope.launch {
            clearLocalUseCase()
        }
    }
}