package br.ifsp.lembremed

import android.app.Application
import android.os.Build
import androidx.annotation.RequiresApi
import br.ifsp.lembred.core.di.CoreModule
import br.ifsp.lembremed.assistedDetails.di.assistedDetailsModule
import br.ifsp.lembremed.assistedregistration.di.assistedRegistrationModule
import br.ifsp.lembremed.dispenserconfig.di.dispenserConfigModule
import br.ifsp.lembremed.features.assistedhome.di.assistedHomeModule
import br.ifsp.lembremed.features.progress.di.progressModule
import br.ifsp.lembremed.features.assistedprogressdetails.di.assistedProgressDetailsModule
import br.ifsp.lembremed.features.assistedtreatment.di.assistedTreatmentModule
import br.ifsp.lembremed.home.di.homeModule
import br.ifsp.lembremed.login.di.loginModule
import br.ifsp.lembremed.login.di.registerModule
import br.ifsp.lembremed.medicationCompartment.di.medicationCompartmentModule
import br.ifsp.lembremed.medicationdetails.di.medicationDetailsModule
import br.ifsp.lembremed.medicationfrequency.di.medicationAlarmModule
import br.ifsp.lembremed.medicationsearch.di.medicationSearchModule
import br.ifsp.lembremed.medicationsearch.di.stockReminderModule
import br.ifsp.lembremed.profile.di.profileModule
import br.ifsp.lembremed.settings.di.settingsModule
import br.ifsp.lembremed.settings.di.treatmentsModule
import br.ifsp.lembremed.welcome.di.welcomeModule
import com.google.firebase.firestore.FirebaseFirestore
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.dsl.module

class Application : Application() {

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate() {
        super.onCreate()

        // Inicializa o ThreeTenABP para suporte a datas
        com.jakewharton.threetenabp.AndroidThreeTen.init(this)

        val firebaseModule = module {
            single { FirebaseFirestore.getInstance() }
        }

        // Inicializa o Koin
        startKoin {
            // Contexto do Android
            androidContext(this@Application)

            // Módulos do Koin
            modules(
                CoreModule,
                firebaseModule,
                assistedRegistrationModule,
                homeModule,
                assistedDetailsModule,
                medicationSearchModule,
                medicationCompartmentModule,
                medicationAlarmModule,
                stockReminderModule,
                registerModule,
                loginModule,
                medicationDetailsModule,
                settingsModule,
                treatmentsModule,
                assistedHomeModule,
                welcomeModule,
                progressModule,
                assistedProgressDetailsModule,
                assistedTreatmentModule,
                dispenserConfigModule,
                profileModule
            )
        }
    }
}