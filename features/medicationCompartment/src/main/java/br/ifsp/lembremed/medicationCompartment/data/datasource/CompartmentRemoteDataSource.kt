package br.ifsp.lembremed.medicationCompartment.data.datasource

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class CompartmentRemoteDataSource(
    private val firestore: FirebaseFirestore
) {
    suspend fun getAllCompartmentStatus(userId: String): Map<String, Boolean> {
        val snapshot = firestore.collection("users")
            .document(userId)
            .collection("compartments")
            .get()
            .await()
            
        val status = mutableMapOf<String, Boolean>()
        for (doc in snapshot.documents) {
            val compartmentId = doc.id
            val inUse = doc.data?.get("inUse") as? Boolean ?: false
            status[compartmentId] = !inUse
        }
        
        // Adiciona compartimentos que não existem no Firebase como disponíveis
        for (i in 1..4) {
            if (!status.containsKey(i.toString())) {
                status[i.toString()] = true
            }
        }
        
        return status
    }

    suspend fun isMedicationAlreadyAssigned(userId: String, medicationId: String): Boolean {
        val snapshot = firestore.collection("users")
            .document(userId)
            .collection("medications")
            .document(medicationId)
            .get()
            .await()
            
        return snapshot.exists() && snapshot.data?.get("compartment") != null
    }

    suspend fun isCompartmentAvailable(userId: String, compartmentId: String): Boolean {
        // Primeiro, verifica se o compartimento está registrado na coleção "compartments"
        val compartmentsDoc = firestore.collection("users")
            .document(userId)
            .collection("compartments")
            .document(compartmentId)
            .get()
            .await()

        // Se o compartimento estiver em uso na coleção "compartments", retorna false
        if (compartmentsDoc.exists() && compartmentsDoc.data?.get("inUse") == true) {
            return false
        }

        // Verifica também se há algum medicamento que está usando este compartimento
        val medicationsSnapshot = firestore.collection("users")
            .document(userId)
            .collection("medications")
            .get()
            .await()

        // Procura em todos os medicamentos por um que esteja usando este compartimento
        for (doc in medicationsSnapshot.documents) {
            val compartmentData = doc.data?.get("compartment") as? Map<*, *>
            if (compartmentData != null && compartmentData["compartmentId"] == compartmentId) {
                return false // O compartimento já está sendo usado
            }
        }

        return true // O compartimento está disponível
    }

    suspend fun assignCompartment(userId: String, compartmentId: String, medicationId: String) {
        firestore.collection("users")
            .document(userId)
            .collection("compartments")
            .document(compartmentId)
            .set(mapOf(
                "medicationId" to medicationId,
                "inUse" to true
            ))
            .await()
    }

    suspend fun releaseCompartment(userId: String, compartmentId: String) {
        firestore.collection("users")
            .document(userId)
            .collection("compartments")
            .document(compartmentId)
            .delete()
            .await()
    }
}
