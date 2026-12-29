package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.BlueprintContent
import com.example.model.ControlMode
import com.example.model.Festival
import com.example.model.GraphicsPreset
import com.example.model.HudLanguage
import com.example.model.RadioStation
import com.example.model.SeasonMode
import com.example.model.TimeMode
import com.example.ui.theme.AsphaltDeep
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CockpitDark
import com.example.ui.theme.DashboardSlate
import com.example.ui.theme.HighwayGreen
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.CareerUiState
import com.example.viewmodel.GameViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
  career: CareerUiState,
  vm: GameViewModel,
  onBack: () -> Unit,
) {
  BackHandler { onBack() }
  val s = career.settings

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(AsphaltDeep)
      .windowInsetsPadding(WindowInsets.statusBars)
      .windowInsetsPadding(WindowInsets.navigationBars),
  ) {
    ScreenHeader("SETTINGS & SCALABILITY", "Weather, Graphics Presets, Controls & Language", onBack)

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        SettingCard("SEASON & WEATHER SYSTEM") {
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SeasonMode.entries.forEach { m ->
              OptionChip(m.label, s.seasonMode == m) { vm.updateSettings { it.copy(seasonMode = m) } }
            }
          }
        }
      }
      item {
        SettingCard("SEASONAL FESTIVAL EVENT") {
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Festival.entries.forEach { f ->
              OptionChip(f.label, s.festival == f) { vm.updateSettings { it.copy(festival = f) } }
            }
          }
        }
      }
      item {
        SettingCard("TIME OF DAY") {
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TimeMode.entries.forEach { t ->
              OptionChip(t.label, s.timeMode == t) { vm.updateSettings { it.copy(timeMode = t) } }
            }
          }
        }
      }
      item {
        SettingCard("ANDROID GRAPHICS PRESET") {
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GraphicsPreset.entries.forEach { g ->
              OptionChip("${g.label} (${g.maxParticles} ptx)", s.graphics == g) { vm.updateSettings { it.copy(graphics = g) } }
            }
          }
        }
      }
      item {
        SettingCard("STEERING CONTROLS") {
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ControlMode.entries.forEach { c ->
              OptionChip(c.label, s.controlMode == c) { vm.updateSettings { it.copy(controlMode = c) } }
            }
          }
        }
      }
      item {
        SettingCard("GPS & SIGNAGE LANGUAGE") {
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HudLanguage.entries.forEach { l ->
              OptionChip(l.label, s.language == l) { vm.updateSettings { it.copy(language = l) } }
            }
          }
        }
      }
      item {
        SettingCard("AUDIO & RADIO") {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Engine, Dual Air Horn & FX", color = TextPrimary)
            Switch(checked = s.soundEnabled, onCheckedChange = { on -> vm.updateSettings { it.copy(soundEnabled = on) } })
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Automatic Gearbox", color = TextPrimary)
            Switch(checked = s.automaticGearbox, onCheckedChange = { on -> vm.updateSettings { it.copy(automaticGearbox = on) } })
          }
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RadioStation.entries.forEach { r ->
              OptionChip(r.title, s.radioStation == r) { vm.updateSettings { it.copy(radioStation = r) } }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun SettingCard(title: String, content: @Composable () -> Unit) {
  Surface(color = DashboardSlate, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(title, style = MaterialTheme.typography.titleMedium, color = BrassGold)
      content()
    }
  }
}

@Composable
private fun OptionChip(label: String, selected: Boolean, onClick: () -> Unit) {
  FilterChip(
    selected = selected,
    onClick = onClick,
    label = { Text(label) },
    colors = FilterChipDefaults.filterChipColors(
      selectedContainerColor = SaffronPrimary,
      selectedLabelColor = AsphaltDeep,
      containerColor = CockpitDark,
      labelColor = TextSecondary,
    ),
  )
}

@Composable
fun BlueprintScreen(onBack: () -> Unit) {
  BackHandler { onBack() }
  var selectedIdx by remember { mutableIntStateOf(0) }
  val section = BlueprintContent.sections[selectedIdx]

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(AsphaltDeep)
      .windowInsetsPadding(WindowInsets.statusBars)
      .windowInsetsPadding(WindowInsets.navigationBars),
  ) {
    ScreenHeader("UE5 PRODUCTION BLUEPRINT", "8-Part Technical & Design Specification", onBack)

    // Scrollable 8-tab strip
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .padding(horizontal = 12.dp, vertical = 8.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      BlueprintContent.sections.forEachIndexed { idx, sec ->
        OptionChip(sec.tabLabel, selectedIdx == idx) { selectedIdx = idx }
      }
    }

    LazyColumn(
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Surface(color = DashboardSlate, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(16.dp)) {
            Text(section.title, style = MaterialTheme.typography.headlineMedium, color = BrassGold)
            Text(section.subtitle, style = MaterialTheme.typography.bodyMedium, color = HighwayGreen)
          }
        }
      }
      items(section.blocks) { block ->
        Surface(color = if (block.isCode) Color(0xFF0A0D12) else CockpitDark, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(block.heading, style = MaterialTheme.typography.titleMedium, color = SaffronPrimary)
            Text(
              block.body,
              style = if (block.isCode) MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily) else MaterialTheme.typography.bodyLarge,
              color = if (block.isCode) Color(0xFFA5F3FC) else TextPrimary,
            )
          }
        }
      }
    }
  }
}
