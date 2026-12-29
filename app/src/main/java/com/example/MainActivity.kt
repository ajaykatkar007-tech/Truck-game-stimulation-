package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppScreen
import com.example.ui.drive.DriveScreen
import com.example.ui.screens.BlueprintScreen
import com.example.ui.screens.CompanyScreen
import com.example.ui.screens.GarageScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JobsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AsphaltDeep
import com.example.ui.theme.IndiaTruckSimTheme
import com.example.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      IndiaTruckSimTheme {
        IndiaTruckSimApp()
      }
    }
  }
}

@Composable
fun IndiaTruckSimApp(vm: GameViewModel = viewModel()) {
  val career by vm.career.collectAsStateWithLifecycle()
  val drive by vm.drive.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }

  LaunchedEffect(career.toastMessage) {
    val msg = career.toastMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      vm.clearToast()
    }
  }

  Scaffold(
    containerColor = AsphaltDeep,
    snackbarHost = { SnackbarHost(snackbarHostState) },
    modifier = Modifier.fillMaxSize(),
  ) { _ ->
    Box(modifier = Modifier.fillMaxSize()) {
      Crossfade(targetState = career.currentScreen, label = "screen_crossfade") { screen ->
        when (screen) {
          AppScreen.HOME ->
            HomeScreen(
              career = career,
              onDriveNow = { vm.startJobOrQuickDrive() },
              onNavigate = { vm.navigate(it) },
            )
          AppScreen.DRIVE ->
            DriveScreen(
              career = career,
              drive = drive,
              vm = vm,
            )
          AppScreen.JOBS ->
            JobsScreen(
              career = career,
              onBack = { vm.navigate(AppScreen.HOME) },
              onAcceptJob = { vm.startJobOrQuickDrive(it) },
            )
          AppScreen.GARAGE ->
            GarageScreen(
              career = career,
              vm = vm,
              onBack = { vm.navigate(AppScreen.HOME) },
            )
          AppScreen.COMPANY ->
            CompanyScreen(
              career = career,
              vm = vm,
              onBack = { vm.navigate(AppScreen.HOME) },
            )
          AppScreen.SETTINGS ->
            SettingsScreen(
              career = career,
              vm = vm,
              onBack = { vm.navigate(AppScreen.HOME) },
            )
          AppScreen.BLUEPRINT ->
            BlueprintScreen(
              onBack = { vm.navigate(AppScreen.HOME) },
            )
        }
      }
    }
  }
}
