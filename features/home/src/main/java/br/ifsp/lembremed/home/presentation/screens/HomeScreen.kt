package br.ifsp.lembremed.home.presentation.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.ifsp.lembremed.home.R
import br.ifsp.lembremed.home.presentation.components.HomeDropDownMenu
import br.ifsp.lembremed.home.presentation.components.HomeLoadingList
import br.ifsp.lembremed.home.presentation.components.HomePlaceholderUnregisteredAttendee
import br.ifsp.lembremed.home.presentation.components.MedicationList
import br.ifsp.lembremed.home.presentation.viewModel.HomeViewModel
import br.ifsp.lembremed.features.progress.presentation.screens.ProgressScreen
import org.koin.androidx.compose.koinViewModel

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onAddNewAssisted: () -> Unit = {},
    onNavigateToDetails: (String, String) -> Unit = { medicationId: String, assistedId: String -> },
    onNavigateToMedicationSearch: (String, String) -> Unit = { id: String, name: String -> },
    onNavigateToSettings: () -> Unit = {},
    viewModel: HomeViewModel = koinViewModel(),
    shouldRefreshUserData: Boolean = false,
    shouldRefreshAssistedList: Boolean = false
) {
    LaunchedEffect(Unit) {
        viewModel.fetchAssisted()
    }

    LaunchedEffect(shouldRefreshUserData) {
        if (shouldRefreshUserData) {
            viewModel.refreshUserName()
        }
    }

    LaunchedEffect(shouldRefreshAssistedList) {
        if (shouldRefreshAssistedList) {
            viewModel.fetchAssisted()
        }
    }

    val assistedList by viewModel.assistedList.collectAsState()
    val selectedAssisted by viewModel.selectedAssisted.collectAsState()
    val userName by viewModel.userName.collectAsState()

    val medsToday by viewModel.medicationsToday.collectAsState()
    val medsTomorrow by viewModel.medicationsTomorrow.collectAsState()

    val isAssistedSelected = selectedAssisted != null
    val hasMedications = medsToday.isNotEmpty() || medsTomorrow.isNotEmpty()

    val isLoading by viewModel.isLoadingTreatments.collectAsState()

    var selectedTab by remember { mutableStateOf(0) }

    Scaffold(
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(
                    onClick = {
                        if (isAssistedSelected) {
                            onNavigateToMedicationSearch(
                                selectedAssisted?.id ?: "",
                                selectedAssisted?.name ?: ""
                            )
                        }
                    },
                    containerColor = if (isAssistedSelected) Color(0xFF4CAF50) else Color.LightGray,
                    shape = CircleShape
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.home_title_button_add_watched),
                        tint = Color.White
                    )
                }
            }
        },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.home_title_user_name, userName),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color(0xff635C5C)
                    )
                },
                actions = {
                    IconButton(onClick = { onNavigateToSettings() }) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = stringResource(R.string.home_title_icon_profile)
                        )
                    }
                }
            )
        },
        bottomBar = {
            if (isAssistedSelected) {
                NavigationBar {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Home, contentDescription = "Hoje") },
                        label = { Text("Hoje") },
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 }
                    )
                    NavigationBarItem(
                        icon = {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = "Progresso"
                            )
                        },
                        label = { Text("Progresso") },
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 }
                    )
                }
            }
        }
    ) { paddingValues ->
        // Conteúdo baseado na tab selecionada
        when (selectedTab) {
            0 -> {
                // Tab "Hoje" - conteúdo original
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.home_title_treatment),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(bottom = 16.dp),
                        color = Color(0xff635C5C),
                        thickness = 1.dp
                    )

                    HomeDropDownMenu(
                        assistidos = assistedList,
                        onAddNewAssisted = onAddNewAssisted,
                        onAssistedSelected = {
                            viewModel.selectAssisted(it)
                        },
                        selectedAssisted = selectedAssisted
                    )

                    when {
                        selectedAssisted == null -> {
                            HomePlaceholderUnregisteredAttendee(
                                paddingValues = paddingValues,
                                text = "Por favor, selecione um assistido para continuar."
                            )
                        }

                        isLoading -> {
                            HomeLoadingList(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = 24.dp)
                            )
                        }

                        !hasMedications -> {
                            HomePlaceholderUnregisteredAttendee(
                                paddingValues = paddingValues,
                                text = "Não há medicamentos cadastrados."
                            )
                        }

                        else -> {
                            MedicationList(
                                today = medsToday,
                                tomorrow = medsTomorrow,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = 24.dp),
                                onMedicationClick = { medicationId ->
                                    onNavigateToDetails(medicationId, selectedAssisted?.id ?: "")
                                }
                            )
                        }
                    }
                }
            }

            1 -> {
                when {
                    selectedAssisted == null -> {
                        HomePlaceholderUnregisteredAttendee(
                            paddingValues = paddingValues,
                            text = "Por favor, selecione um assistido para continuar."
                        )
                    }

                    else -> {
                        ProgressScreen(
                            paddingValues = paddingValues,
                            assistedId = selectedAssisted?.id
                        )
                    }
                }
            }
        }
    }
}



@RequiresApi(Build.VERSION_CODES.O)
@Preview
@Composable
fun HomeScreenPreview() {
    HomeScreen()
}
