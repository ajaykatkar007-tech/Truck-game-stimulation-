package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.GameCatalog
import com.example.model.BackSlogan
import com.example.model.TruckArtTheme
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
import kotlin.math.roundToInt

@Composable
fun GarageScreen(
  career: CareerUiState,
  vm: GameViewModel,
  onBack: () -> Unit,
) {
  BackHandler { onBack() }
  val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_garage_bay) else null
  val wear = career.activeWear

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(AsphaltDeep)
      .windowInsetsPadding(WindowInsets.statusBars)
      .windowInsetsPadding(WindowInsets.navigationBars),
  ) {
    ScreenHeader("GARAGE & FLEET", "Cash: ₹${GameViewModel.formatInr(career.cashRupees)} • Active: ${career.activeTruck.name}", onBack)

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      // Hero Workshop Banner
      item {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(145.dp),
        ) {
          Surface(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxSize()) {
            AsyncImage(
              model = R.drawable.img_garage_bay,
              contentDescription = "Indian truck workshop garage",
              placeholder = previewPainter,
              error = previewPainter,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color.Transparent, CockpitDark.copy(alpha = 0.92f)))),
            )
          }
          Column(modifier = Modifier.align(Alignment.BottomStart).padding(14.dp)) {
            Text("${career.activeTruck.brand} ${career.activeTruck.name}", style = MaterialTheme.typography.headlineMedium, color = BrassGold)
            Text(
              "Fuel ${wear.fuelLiters.roundToInt()}/${career.activeTruck.fuelTankLiters.roundToInt()}L • Engine ${wear.engineHealth.roundToInt()}% • Tyres ${wear.tireHealth.roundToInt()}%${if (wear.flatTire) " (FLAT!)" else ""}",
              style = MaterialTheme.typography.labelSmall,
              color = if (wear.flatTire) VermilionAccent else TextPrimary,
            )
          }
        }
      }

      // Maintenance buttons
      item {
        Surface(color = DashboardSlate, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("MAINTENANCE BAY", style = MaterialTheme.typography.titleMedium, color = BrassGold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Button(
                onClick = { vm.repairActiveTruck("fuel") },
                colors = ButtonDefaults.buttonColors(containerColor = HighwayGreen, contentColor = Color.White),
                modifier = Modifier.weight(1f).height(48.dp),
              ) { Text("FILL DIESEL", style = MaterialTheme.typography.labelSmall) }
              Button(
                onClick = { vm.repairActiveTruck("service") },
                colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary, contentColor = AsphaltDeep),
                modifier = Modifier.weight(1f).height(48.dp),
              ) { Text("SERVICE ₹2.4K", style = MaterialTheme.typography.labelSmall) }
              Button(
                onClick = { vm.repairActiveTruck("tires") },
                colors = ButtonDefaults.buttonColors(containerColor = CockpitDark, contentColor = TextPrimary),
                modifier = Modifier.weight(1f).height(48.dp),
              ) { Text("TYRES ₹3.2K", style = MaterialTheme.typography.labelSmall) }
            }
          }
        }
      }

      // Cabin Art & Decorations
      item {
        Surface(color = DashboardSlate, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("INDIAN TRUCK ART & CABIN CHARMS", style = MaterialTheme.typography.titleMedium, color = BrassGold)
            Text("Paint Theme", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              TruckArtTheme.entries.forEach { theme ->
                val active = career.decorations.artTheme == theme
                Surface(
                  onClick = { vm.setArtTheme(theme) },
                  color = if (active) SaffronPrimary.copy(alpha = 0.2f) else CockpitDark,
                  shape = RoundedCornerShape(10.dp),
                  border = androidx.compose.foundation.BorderStroke(1.dp, if (active) SaffronPrimary else Color.White.copy(alpha = 0.1f)),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(theme.label, color = if (active) SaffronPrimary else TextPrimary)
                    Text(if (active) "EQUIPPED" else if (theme.price == 0L) "FREE" else "₹${GameViewModel.formatInr(theme.price)}", color = BrassGold, style = MaterialTheme.typography.labelSmall)
                  }
                }
              }
            }
            Spacer(Modifier.height(4.dp))
            Text("Rear Slogan", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              BackSlogan.entries.forEach { slogan ->
                val active = career.decorations.slogan == slogan
                Surface(
                  onClick = { vm.setBackSlogan(slogan) },
                  color = if (active) HighwayGreen.copy(alpha = 0.22f) else CockpitDark,
                  shape = RoundedCornerShape(10.dp),
                  border = androidx.compose.foundation.BorderStroke(1.dp, if (active) HighwayGreen else Color.White.copy(alpha = 0.1f)),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(slogan.text, color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
                    Text(if (active) "ACTIVE" else if (slogan.price == 0L) "FREE" else "₹${GameViewModel.formatInr(slogan.price)}", color = BrassGold, style = MaterialTheme.typography.labelSmall)
                  }
                }
              }
            }
            DecorToggle("Marigold Garland (Windshield)", career.decorations.hasMarigoldGarland) { vm.toggleDecor("marigold") }
            DecorToggle("Nimbu-Mirchi Charm (Physics Sway)", career.decorations.hasLemonChilli) { vm.toggleDecor("nimbu") }
            DecorToggle("Brass Dashboard Idol", career.decorations.hasDashboardIdol) { vm.toggleDecor("idol") }
          }
        }
      }

      // Truck Showroom (Buy or Finance 20% EMI)
      item {
        Text("TRUCK SHOWROOM (ORIGINAL FICTIONAL BRANDS)", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
      }

      items(GameCatalog.trucks, key = { it.id }) { truck ->
        val owned = career.ownedTruckIds.contains(truck.id)
        val isActive = career.activeTruckId == truck.id
        val emiRemaining = career.fleetWear[truck.id]?.emiRemaining ?: 0L
        Surface(
          color = DashboardSlate,
          shape = RoundedCornerShape(16.dp),
          border = androidx.compose.foundation.BorderStroke(1.dp, if (isActive) SaffronPrimary else Color.White.copy(alpha = 0.1f)),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("${truck.brand} ${truck.name}", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
              Text("${truck.wheelers}W", style = MaterialTheme.typography.headlineMedium, color = BrassGold)
            }
            Text(truck.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            Text(
              "Payload ${truck.maxPayloadTons}t • ${truck.horsePower} HP • Tank ${truck.fuelTankLiters.toInt()}L • Toll ₹${truck.tollFee}",
              style = MaterialTheme.typography.labelSmall,
              color = TextMuted,
            )
            if (emiRemaining > 0L) {
              Text("EMI Pending: ₹${GameViewModel.formatInr(emiRemaining)}", style = MaterialTheme.typography.labelSmall, color = SaffronPrimary)
            }
            if (owned) {
              Button(
                onClick = { vm.selectTruck(truck.id) },
                enabled = !isActive,
                colors = ButtonDefaults.buttonColors(containerColor = if (isActive) HighwayGreen else SaffronPrimary, contentColor = AsphaltDeep),
                modifier = Modifier.fillMaxWidth().height(48.dp),
              ) { Text(if (isActive) "CURRENTLY ACTIVE" else "SELECT TRUCK", style = MaterialTheme.typography.labelLarge) }
            } else {
              val down = (truck.price * 0.20).toLong()
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                  onClick = { vm.buyTruck(truck, financeEmi = true) },
                  modifier = Modifier.weight(1f).height(48.dp),
                ) { Text("EMI ₹${GameViewModel.formatInr(down)} down", style = MaterialTheme.typography.labelSmall, color = BrassGold) }
                Button(
                  onClick = { vm.buyTruck(truck, financeEmi = false) },
                  colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary, contentColor = AsphaltDeep),
                  modifier = Modifier.weight(1f).height(48.dp),
                ) { Text("BUY ₹${GameViewModel.formatInr(truck.price)}", style = MaterialTheme.typography.labelSmall) }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DecorToggle(label: String, checked: Boolean, onToggle: () -> Unit) {
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
    Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
    Switch(checked = checked, onCheckedChange = { onToggle() })
  }
}
