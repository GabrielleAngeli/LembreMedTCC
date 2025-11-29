package br.ifsp.lembremed.home.di

import android.os.Build
import androidx.annotation.RequiresApi
import br.ifsp.lembremed.home.data.datasource.AlarmDataSource
import br.ifsp.lembremed.home.data.datasource.HomeDataSource
import br.ifsp.lembremed.home.data.repository.HomeRepositoryImpl
import br.ifsp.lembremed.home.domain.repository.HomeRepository
import br.ifsp.lembremed.home.domain.usecase.ComposeMedicationsForDateUseCase
import br.ifsp.lembremed.home.domain.usecase.GetAssistedUseCase
import br.ifsp.lembremed.home.domain.usecase.GetMedicationsUseCase
import br.ifsp.lembremed.home.presentation.viewModel.HomeViewModel
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.auth.FirebaseAuth
import org.koin.dsl.module
import org.koin.androidx.viewmodel.dsl.viewModel
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
val homeModule = module {
    single { FirebaseFirestore.getInstance() }
    factory { FirebaseAuth.getInstance() }

    factory { HomeDataSource(get(), get()) }

    single<HomeRepository> { HomeRepositoryImpl(get()) }

    single { GetAssistedUseCase(get()) }

    single { GetMedicationsUseCase(get()) }

    single { AlarmDataSource(get()) }
    single<DateTimeFormatter> { DateTimeFormatter.ofPattern("HH:mm") }

    factory { ComposeMedicationsForDateUseCase() }

    viewModel { HomeViewModel(get(), get(), get()) }
}