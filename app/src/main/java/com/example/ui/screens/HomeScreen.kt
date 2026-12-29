package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AppScreen
import com.example.ui.theme.AsphaltDeep
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CockpitDark
import com.example.ui.theme.DashboardSlate
import com.example.ui.theme.HighwayGreen
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.CareerUiState
import com.example.viewmodel.GameViewModel

@Composable
fun HomeScreen(
  career: CareerUiState,
  onDriveNow: () -> Unit,
  onNavigate: (AppScreen) -> Unit,
) {
  val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_hero_highway) else null
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(AsphaltDeep),
  ) {
    // Full-bleed Hero Highway Backdrop
    AsyncImage(
      model = R.drawable.img_hero_highway,
      contentDescription = "Mumbai Pune Expressway Khandala Ghat hero truck",
      placeholder = previewPainter,
      error = previewPainter,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
    // Atmospheric Dusk Vignette
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            listOf(
              AsphaltDeep.copy(alpha = 0.58f),
              AsphaltDeep.copy(alpha = 0.25f),
              AsphaltDeep.copy(alpha = 0.88f),
              AsphaltDeep.copy(alpha = 0.98f),
            ),
          ),
        ),
    )

    Column(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.statusBars)
        .windowInsetsPadding(WindowInsets.navigationBars)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // Top Stats Pill Bar
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          color = AsphaltDeep.copy(alpha = 0.78f),
          shape = RoundedCornerShape(12.dp),
          border = androidx.compose.foundation.BorderStroke(1.dp, BrassGold.copy(alpha = 0.45f)),
        ) {
          Text(
            "₹${GameViewModel.formatInr(career.cashRupees)}",
            style = MaterialTheme.typography.headlineMedium,
            color = BrassGold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
          )
        }
        Surface(
          color = AsphaltDeep.copy(alpha = 0.78f),
          shape = RoundedCornerShape(12.dp),
          border = androidx.compose.foundation.BorderStroke(1.dp, HighwayGreen.copy(alpha = 0.6f)),
        ) {
          Text(
            "LVL ${career.level} • ${career.jobsCompleted} HAULS",
            style = MaterialTheme.typography.labelMedium,
            color = HighwayGreen,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
          )
        }
      }

      Spacer(Modifier.height(140.dp))

      // Title Hero Lockup + Quick Launch
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
          color = HighwayGreen,
          shape = RoundedCornerShape(6.dp),
          border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.8f)),
        ) {
          Text(
            "NH-48  •  मुंबई — पुणे EXPRESSWAY",
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
          )
        }
        Text(
          "INDIA TRUCK\nSIMULATOR",
          style = MaterialTheme.typography.displayLarge,
          color = TextPrimary,
        )
        Text(
          "Active Rig: ${career.activeTruck.brand} ${career.activeTruck.name} (${career.activeTruck.wheelers}W) • Fuel ${career.activeWear.fuelLiters.toInt()}L • ${career.settings.seasonMode.label}",
          style = MaterialTheme.typography.bodyLarge,
          color = TextSecondary,
        )

        Spacer(Modifier.height(6.dp))

        Button(
          onClick = onDriveNow,
          colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary, contentColor = AsphaltDeep),
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .testTag("drive_now_button"),
        ) {
          Icon(Icons.Default.PlayArrow, contentDescription = "Start Driving", modifier = Modifier.size(28.dp))
          Spacer(Modifier.width(8.dp))
          Text("DRIVE NOW  •  20 KM VERTICAL SLICE", style = MaterialTheme.typography.labelLarge)
        }

        Spacer(Modifier.height(6.dp))

        // Action Hub Grid
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          HubTile("Cargo Jobs", "FMCG, Tankers, Steel", Icons.Default.Route, SaffronPrimary, Modifier.weight(1f).testTag("nav_jobs")) {
            onNavigate(AppScreen.JOBS)
          }
          HubTile("Garage & Art", "Fleet, EMI, Decals", Icons.Default.Build, BrassGold, Modifier.weight(1f).testTag("nav_garage")) {
            onNavigate(AppScreen.GARAGE)
          }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          HubTile("Driver HQ", "Hire AI, FASTag, RTO", Icons.Default.Business, HighwayGreen, Modifier.weight(1f).testTag("nav_company")) {
            onNavigate(AppScreen.COMPANY)
          }
          HubTile("Settings", "Weather, Low/Med/High", Icons.Default.Settings, Color(0xFF63B3ED), Modifier.weight(1f).testTag("nav_settings")) {
            onNavigate(AppScreen.SETTINGS)
          }
        }

        // Secondary UE5 Blueprint hub card
        Surface(
          color = DashboardSlate.copy(alpha = 0.88f),
          shape = RoundedCornerShape(14.dp),
          border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onNavigate(AppScreen.BLUEPRINT) }
            .testTag("nav_blueprint"),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(Icons.Default.MenuBook, contentDescription = "Blueprint", tint = BrassGold, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text("UE5 Production Blueprint (8 Docs)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
              Text("GDD, Architecture, INR Roadmap, C++ Code, Assets, Perf & Legal", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun HubTile(
  title: String,
  subtitle: String,
  icon: ImageVector,
  accent: Color,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  Surface(
    onClick = onClick,
    color = CockpitDark.copy(alpha = 0.90f),
    shape = RoundedCornerShape(16.dp),
    border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
    modifier = modifier.height(82.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(12.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(22.dp))
      Column {
        Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextMuted, maxLines = 1)
      }
    }
  }
}
