package br.ifsp.lembremed.features.progress.di

import android.os.Build
import androidx.annotation.RequiresApi
import br.ifsp.lembremed.features.progress.data.datasource.ProgressFirebaseDataSource
import br.ifsp.lembremed.features.progress.data.datasource.ProgressLocalDataSource
import br.ifsp.lembremed.features.progress.data.datasource.ProgressLocalDataSourceImpl
import br.ifsp.lembremed.features.progress.data.repository.ProgressRepository
import br.ifsp.lembremed.features.progress.presentation.viewmodel.ProgressViewModel
import com.google.firebase.firestore.FirebaseFirestore
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

@RequiresApi(Build.VERSION_CODES.O)
val progressModule = module {
    single {
        ProgressFirebaseDataSource(
            firestore = FirebaseFirestore.getInstance(),
            auth = get()
        )
    }

    single<ProgressLocalDataSource> {
        ProgressLocalDataSourceImpl(
            database = get(),
            auth = get()
        )
    }

    single {
        ProgressRepository(
            firebaseDataSource = get(),
            localDataSource = get(),
            database = get(),
            auth = get()
        )
    }

    viewModel {
        ProgressViewModel(
            repository = get()
        )
    }
}
