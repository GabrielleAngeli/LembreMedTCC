package br.ifsp.lembremed.assistedDetails.data.repository

import br.ifsp.lembremed.assistedDetails.data.datasource.AssistedDetailsRemoteDataSource
import br.ifsp.lembremed.assistedDetails.data.model.Assisted
import br.ifsp.lembremed.assistedDetails.domain.repository.AssistedDetailsRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AssistedDetailsRepositoryImpl(
    private val remoteDataSource: AssistedDetailsRemoteDataSource
) : AssistedDetailsRepository {
    override suspend fun getAssistedById(id: String) = remoteDataSource.getAssistedById(id)
    override suspend fun updateAssisted(assisted: Assisted) = remoteDataSource.updateAssisted(assisted)
    override suspend fun deleteAssisted(id: String) = remoteDataSource.deleteAssisted(id)
}