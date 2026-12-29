package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GameCatalog
import com.example.model.CargoJob
import com.example.ui.theme.AsphaltDeep
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CockpitDark
import com.example.ui.theme.DashboardSlate
import com.example.ui.theme.HighwayGreen
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VermilionAccent
import com.example.viewmodel.CareerUiState
import com.example.viewmodel.GameViewModel

@Composable
fun JobsScreen(
  career: CareerUiState,
  onBack: () -> Unit,
  onAcceptJob: (CargoJob) -> Unit,
) {
  BackHandler { onBack() }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(AsphaltDeep)
      .windowInsetsPadding(WindowInsets.statusBars)
      .windowInsetsPadding(WindowInsets.navigationBars),
  ) {
    ScreenHeader("CARGO JOB BOARD", "Active Rig: ${career.activeTruck.wheelers}-Wheeler (${career.activeTruck.maxPayloadTons}t max)", onBack)

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      items(GameCatalog.cargoJobs, key = { it.id }) { job ->
        val eligible = career.activeTruck.wheelers >= job.minWheelers
        Surface(
          color = DashboardSlate,
          shape = RoundedCornerShape(16.dp),
          border = androidx.compose.foundation.BorderStroke(1.dp, if (eligible) SaffronPrimary.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.08f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Surface(color = CockpitDark, shape = RoundedCornerShape(6.dp)) {
                Text(
                  job.category.uppercase(),
                  style = MaterialTheme.typography.labelSmall,
                  color = BrassGold,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                )
              }
              Text(
                "₹${GameViewModel.formatInr(job.payRupees)}",
                style = MaterialTheme.typography.headlineMedium,
                color = HighwayGreen,
              )
            }
            Text(job.title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            Text("${job.origin}  →  ${job.destination} (${job.distanceKm.toInt()} km)", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              JobTag("${job.weightTons}t")
              JobTag("Fragility ${job.fragilityPct}%")
              JobTag("Deadline ${job.deadlineSec}s")
              JobTag("Min ${job.minWheelers}W", highlight = !eligible)
            }
            Text(job.hazardNote, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
            Spacer(Modifier.height(2.dp))
            Button(
              onClick = { onAcceptJob(job) },
              enabled = eligible,
              colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary, contentColor = AsphaltDeep),
              modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("accept_job_${job.id}"),
            ) {
              Text(
                if (eligible) "ACCEPT & HIT HIGHWAY" else "BUY ${job.minWheelers}W TRUCK IN GARAGE",
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun JobTag(text: String, highlight: Boolean = false) {
  Surface(color = if (highlight) VermilionAccent.copy(alpha = 0.2f) else CockpitDark, shape = RoundedCornerShape(6.dp)) {
    Text(
      text,
      style = MaterialTheme.typography.labelSmall,
      color = if (highlight) VermilionAccent else TextSecondary,
      fontWeight = FontWeight.Medium,
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
    )
  }
}

@Composable
fun ScreenHeader(title: String, subtitle: String, onBack: () -> Unit) {
  Surface(color = CockpitDark, modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 6.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = onBack, modifier = Modifier.testTag("back_button")) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(title, style = MaterialTheme.typography.headlineMedium, color = BrassGold)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
      }
    }
  }
}
