package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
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
fun CompanyScreen(
  career: CareerUiState,
  vm: GameViewModel,
  onBack: () -> Unit,
) {
  BackHandler { onBack() }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(AsphaltDeep)
      .windowInsetsPadding(WindowInsets.statusBars)
      .windowInsetsPadding(WindowInsets.navigationBars),
  ) {
    ScreenHeader("DRIVER & COMPANY HQ", "Cash ₹${GameViewModel.formatInr(career.cashRupees)} • ${career.drivers.count { it.hired }} Drivers Hired", onBack)

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Permits, FASTag & Lifetime stats
      item {
        Surface(color = DashboardSlate, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("COMPLIANCE & FASTAG WALLET", style = MaterialTheme.typography.titleMedium, color = BrassGold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              StatBlock("FASTag Balance", "₹${GameViewModel.formatInr(career.fastagBalance)}", HighwayGreen)
              StatBlock("RTO Permits", "${career.permitValidTrips} trips", if (career.permitValidTrips <= 1) VermilionAccent else BrassGold)
              StatBlock("Total KM", "${career.totalKmDriven.toInt()}", TextPrimary)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Button(
                onClick = { vm.topUpFastag(1_000L) },
                colors = ButtonDefaults.buttonColors(containerColor = HighwayGreen, contentColor = Color.White),
                modifier = Modifier.weight(1f).height(48.dp),
              ) { Text("FASTAG +₹1,000", style = MaterialTheme.typography.labelSmall) }
              Button(
                onClick = { vm.renewPermits() },
                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary, contentColor = AsphaltDeep),
                modifier = Modifier.weight(1f).height(48.dp),
              ) { Text("RENEW PERMIT ₹2.5K", style = MaterialTheme.typography.labelSmall) }
            }
          }
        }
      }

      item {
        Text("HIRE AI FLEET DRIVERS (PASSIVE INCOME PER HAUL)", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
      }

      items(career.drivers, key = { it.id }) { drv ->
        Surface(color = DashboardSlate, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(drv.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
              Text("${drv.region} • Safety ${drv.skillPct}% • +₹${GameViewModel.formatInr(drv.tripIncome)}/trip", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
            if (drv.hired) {
              Surface(color = HighwayGreen.copy(alpha = 0.22f), shape = RoundedCornerShape(8.dp)) {
                Text("ON DUTY", style = MaterialTheme.typography.labelSmall, color = HighwayGreen, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
              }
            } else {
              Button(
                onClick = { vm.hireDriver(drv.id) },
                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary, contentColor = AsphaltDeep),
                modifier = Modifier.height(48.dp),
              ) { Text("HIRE ₹${GameViewModel.formatInr(drv.hireCost)}", style = MaterialTheme.typography.labelSmall) }
            }
          }
        }
      }

      item {
        Text("RECENT TRIP LEDGER", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
      }

      if (career.recentTrips.isEmpty()) {
        item {
          Surface(color = CockpitDark, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
            Text(
              "No completed deliveries yet. Hit the Mumbai–Pune Expressway to earn your first haul payout!",
              style = MaterialTheme.typography.bodyMedium,
              color = TextMuted,
              modifier = Modifier.padding(16.dp),
            )
          }
        }
      } else {
        items(career.recentTrips, key = { it.id }) { trip ->
          Surface(color = CockpitDark, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(trip.jobTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text("${trip.season} • ${trip.weightTons}t • Integrity ${trip.cargoIntegrityPct}%", style = MaterialTheme.typography.labelSmall, color = TextMuted)
              }
              Text("+₹${GameViewModel.formatInr(trip.netEarned)}", style = MaterialTheme.typography.titleMedium, color = HighwayGreen)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun StatBlock(label: String, value: String, color: Color) {
  Column {
    Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    Text(value, style = MaterialTheme.typography.titleMedium, color = color)
  }
}
