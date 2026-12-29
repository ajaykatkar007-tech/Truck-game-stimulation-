package com.example.ui.drive

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.ControlMode
import com.example.model.DeliverySummary
import com.example.model.DriveTelemetry
import com.example.model.Festival
import com.example.model.Season
import com.example.model.SeasonMode
import com.example.ui.theme.AsphaltDeep
import com.example.ui.theme.BrassGold
import com.example.ui.theme.CockpitDark
import com.example.ui.theme.DashboardSlate
import com.example.ui.theme.HighwayGreen
import com.example.ui.theme.MonsoonCyan
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VermilionAccent
import com.example.viewmodel.CareerUiState
import com.example.viewmodel.GameViewModel
import kotlin.math.atan2
import kotlin.math.roundToInt

@Composable
fun DriveScreen(
  career: CareerUiState,
  drive: DriveTelemetry,
  vm: GameViewModel,
) {
  BackHandler {
    if (drive.atDhabaName != null) {
      vm.leaveDhaba()
    } else if (drive.deliverySummary != null) {
      vm.exitDriveToHome()
    } else {
      vm.togglePause()
    }
  }

  // Real-time 60 FPS simulation loop
  LaunchedEffect(drive.isDriving, drive.isPaused, drive.deliverySummary) {
    if (!drive.isDriving || drive.isPaused || drive.deliverySummary != null) return@LaunchedEffect
    var lastNanos = 0L
    while (true) {
      withFrameNanos { now ->
        if (lastNanos != 0L) {
          val dt = (now - lastNanos) / 1_000_000_000f
          vm.stepSimulation(dt)
        }
        lastNanos = now
      }
    }
  }

  // Optional Device Tilt steering (DisplayManager rotation aware, zero dangerous permissions!)
  val context = LocalContext.current
  DisposableEffect(career.settings.controlMode) {
    if (career.settings.controlMode != ControlMode.TILT) {
      return@DisposableEffect onDispose {}
    }
    val sensorMgr = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    val displayMgr = context.getSystemService(DisplayManager::class.java)
    val accel = sensorMgr.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    val listener =
      object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
          val rot = displayMgr?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
          val raw =
            when (rot) {
              Surface.ROTATION_90 -> event.values[1]
              Surface.ROTATION_270 -> -event.values[1]
              Surface.ROTATION_180 -> event.values[0]
              else -> -event.values[0]
            }
          vm.setTiltSteer((raw / 4.2f).coerceIn(-1f, 1f))
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
      }
    if (accel != null) {
      sensorMgr.registerListener(listener, accel, SensorManager.SENSOR_DELAY_GAME)
    }
    onDispose {
      sensorMgr.unregisterListener(listener)
      vm.setTiltSteer(0f)
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(AsphaltDeep),
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      // Upper Viewport: Highway + Windshield Cabin
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .weight(0.56f),
      ) {
        HighwayCanvas(
          drive = drive,
          decor = career.decorations,
          graphics = career.settings.graphics,
          modifier = Modifier.fillMaxSize(),
        )

        // Minimal Top HUD bar inside safe status bar area
        TopRouteHud(
          drive = drive,
          career = career,
          onPause = { vm.togglePause() },
          modifier = Modifier
            .align(Alignment.TopCenter)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        )

        // Hazard banner / Alert pill
        Column(
          modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = 14.dp, start = 12.dp, end = 12.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          drive.hazardBanner?.let { banner ->
            Surface(
              color = VermilionAccent.copy(alpha = 0.90f),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.padding(bottom = 6.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              ) {
                Icon(Icons.Default.Warning, contentDescription = "Hazard", tint = Color.White, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(6.dp))
                Text(banner, style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.Bold)
              }
            }
          }

          drive.activeAlert?.let { alert ->
            Surface(
              color = if (alert.isWarning) Color(0xFF7C2D12).copy(alpha = 0.92f) else CockpitDark.copy(alpha = 0.88f),
              shape = RoundedCornerShape(10.dp),
              border = androidx.compose.foundation.BorderStroke(1.dp, if (alert.isWarning) SaffronPrimary else HighwayGreen),
              modifier = Modifier.padding(bottom = 6.dp),
            ) {
              Text(
                alert.text,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
              )
            }
          }

          if (drive.nearbyDhabaName != null && drive.atDhabaName == null) {
            Button(
              onClick = { vm.enterNearbyDhaba() },
              colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary, contentColor = AsphaltDeep),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.testTag("stop_dhaba_button"),
            ) {
              Icon(Icons.Default.LocalCafe, contentDescription = "Dhaba Stop", modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("STOP AT ${drive.nearbyDhabaName.uppercase()}", style = MaterialTheme.typography.labelLarge)
            }
          }
        }
      }

      // Lower Cockpit: Dashboard Gauges + Tactile Controls Deck
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .weight(0.44f)
          .background(Brush.verticalGradient(listOf(CockpitDark, AsphaltDeep)))
          .windowInsetsPadding(WindowInsets.navigationBars)
          .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        DashboardCluster(drive = drive, career = career, vm = vm)
        ControlsDeck(drive = drive, career = career, vm = vm)
      }
    }

    // Dhaba Rest Stop Overlay
    if (drive.atDhabaName != null) {
      DhabaOverlay(
        dhabaName = drive.atDhabaName,
        greeting = career.dhabaGreeting,
        career = career,
        onService = { vm.buyDhabaService(it) },
        onLeave = { vm.leaveDhaba() },
      )
    }

    // Pause Overlay
    if (drive.isPaused && drive.atDhabaName == null && drive.deliverySummary == null) {
      PauseOverlay(
        career = career,
        drive = drive,
        vm = vm,
      )
    }

    // Delivery Completed Summary Overlay
    drive.deliverySummary?.let { summary ->
      DeliverySummaryOverlay(
        summary = summary,
        onDone = { vm.exitDriveToHome() },
        onNextJob = {
          vm.exitDriveToHome()
          vm.navigate(com.example.model.AppScreen.JOBS)
        },
      )
    }
  }
}

@Composable
private fun TopRouteHud(
  drive: DriveTelemetry,
  career: CareerUiState,
  onPause: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = AsphaltDeep.copy(alpha = 0.78f),
    shape = RoundedCornerShape(14.dp),
    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
    modifier = modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "${drive.activeSeason.labelEn.uppercase()} • ${formatClock(drive.timeOfDayHour)}",
            style = MaterialTheme.typography.labelSmall,
            color = when (drive.activeSeason) {
              Season.SUMMER -> SaffronPrimary
              Season.MONSOON -> MonsoonCyan
              Season.WINTER -> Color(0xFFE0F2FE)
            },
          )
          Text(
            text = "${"%.1f".format(drive.distanceKm)} / ${drive.totalDistanceKm.toInt()} KM",
            style = MaterialTheme.typography.labelMedium,
            color = TextPrimary,
          )
          Text(
            text = "₹${GameViewModel.formatInr(career.cashRupees)}",
            style = MaterialTheme.typography.labelSmall,
            color = BrassGold,
          )
        }
        Spacer(Modifier.height(3.dp))
        LinearProgressIndicator(
          progress = { (drive.distanceKm / drive.totalDistanceKm).coerceIn(0f, 1f) },
          color = SaffronPrimary,
          trackColor = DashboardSlate,
          modifier = Modifier
            .fillMaxWidth()
            .height(5.dp)
            .clip(RoundedCornerShape(3.dp)),
        )
        Spacer(Modifier.height(3.dp))
        Text(
          text = "GPS: ${drive.gpsVoiceHint}",
          style = MaterialTheme.typography.labelSmall,
          color = TextSecondary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      IconButton(
        onClick = onPause,
        modifier = Modifier.testTag("pause_button"),
      ) {
        Icon(Icons.Default.Pause, contentDescription = "Pause", tint = TextPrimary)
      }
    }
  }
}

@Composable
private fun DashboardCluster(
  drive: DriveTelemetry,
  career: CareerUiState,
  vm: GameViewModel,
) {
  val wear = career.activeWear
  Surface(
    color = DashboardSlate,
    shape = RoundedCornerShape(14.dp),
    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // Speedometer
        Row(verticalAlignment = Alignment.Bottom) {
          Text(
            text = "${drive.speedKmh.roundToInt()}",
            style = MaterialTheme.typography.displayMedium,
            color = if (drive.speedKmh > 66f) VermilionAccent else TextPrimary,
          )
          Spacer(Modifier.width(4.dp))
          Text(
            "KM/H",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            modifier = Modifier.padding(bottom = 6.dp),
          )
        }

        // Gear badge
        Surface(
          color = if (drive.engineBrakeOn) VermilionAccent else AsphaltDeep,
          shape = RoundedCornerShape(8.dp),
          border = androidx.compose.foundation.BorderStroke(1.dp, BrassGold.copy(alpha = 0.5f)),
        ) {
          Text(
            text = when (drive.gear) {
              -1 -> "R"
              0 -> "N"
              else -> "G${drive.gear}"
            },
            style = MaterialTheme.typography.headlineMedium,
            color = BrassGold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
          )
        }

        // Compact Telemetry Metrics
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          MiniGauge("TEMP", "${drive.engineTempC.roundToInt()}°C", drive.engineTempC > 105f)
          MiniGauge("BRAKE", "${drive.brakeHeatPct.roundToInt()}%", drive.brakeHeatPct > 68f)
          MiniGauge("FUEL", "${wear.fuelLiters.roundToInt()}L", wear.fuelLiters < 28f)
          MiniGauge("ENERGY", "${career.needs.energy.roundToInt()}%", career.needs.energy < 28f)
        }
      }

      Spacer(Modifier.height(6.dp))

      // Secondary Utility Row (Indicators, Wipers, Lights, Engine Brake, Radio, Grade)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "GRADE ${if (drive.roadGradePct >= 0) "+" else ""}${"%.1f".format(drive.roadGradePct)}% • DMG ${drive.cargoDamagePct.roundToInt()}%",
          style = MaterialTheme.typography.labelSmall,
          color = if (wear.flatTire) VermilionAccent else TextSecondary,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
          DashChip("WIPER", drive.wipersOn, Modifier.testTag("wiper_toggle")) { vm.toggleWipers() }
          DashChip("LIGHT", drive.headlightsOn, Modifier.testTag("light_toggle")) { vm.toggleHeadlights() }
          DashChip("ENG-BRK", drive.engineBrakeOn, Modifier.testTag("retarder_toggle")) { vm.toggleEngineBrake() }
          DashChip(career.settings.radioStation.name.take(5), career.settings.radioStation.ordinal > 0, Modifier.testTag("radio_toggle")) { vm.cycleRadio() }
        }
      }
    }
  }
}

@Composable
private fun MiniGauge(label: String, value: String, alert: Boolean) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    Text(value, style = MaterialTheme.typography.labelMedium, color = if (alert) VermilionAccent else TextPrimary, fontWeight = FontWeight.Bold)
  }
}

@Composable
private fun DashChip(
  label: String,
  active: Boolean,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  Surface(
    onClick = onClick,
    color = if (active) SaffronPrimary.copy(alpha = 0.22f) else AsphaltDeep,
    shape = RoundedCornerShape(8.dp),
    border = androidx.compose.foundation.BorderStroke(1.dp, if (active) SaffronPrimary else Color.White.copy(alpha = 0.14f)),
    modifier = modifier,
  ) {
    Text(
      label,
      style = MaterialTheme.typography.labelSmall,
      color = if (active) SaffronPrimary else TextSecondary,
      modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp),
    )
  }
}

@Composable
private fun ControlsDeck(
  drive: DriveTelemetry,
  career: CareerUiState,
  vm: GameViewModel,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(top = 6.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    // LEFT: Steering (Touch Buttons, Drag Wheel, or Tilt hint)
    when (career.settings.controlMode) {
      ControlMode.BUTTONS -> {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
          HoldButton(
            label = "LEFT",
            icon = { Icon(Icons.Default.ArrowBack, contentDescription = "Steer Left", tint = TextPrimary) },
            activeColor = SaffronPrimary,
            modifier = Modifier
              .size(64.dp)
              .testTag("steer_left_button"),
            onHeldChange = { held -> vm.setButtonSteer(left = held, right = false) },
          )
          HoldButton(
            label = "RIGHT",
            icon = { Icon(Icons.Default.ArrowForward, contentDescription = "Steer Right", tint = TextPrimary) },
            activeColor = SaffronPrimary,
            modifier = Modifier
              .size(64.dp)
              .testTag("steer_right_button"),
            onHeldChange = { held -> vm.setButtonSteer(left = false, right = held) },
          )
        }
      }
      ControlMode.WHEEL -> {
        InteractiveSteeringWheel(
          steerNormalized = drive.steerInput,
          onSteerChange = { vm.setWheelSteer(it) },
        )
      }
      ControlMode.TILT -> {
        Surface(
          color = DashboardSlate,
          shape = RoundedCornerShape(14.dp),
          border = androidx.compose.foundation.BorderStroke(1.dp, BrassGold.copy(alpha = 0.4f)),
          modifier = Modifier.size(width = 132.dp, height = 64.dp),
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text("TILT STEER", style = MaterialTheme.typography.labelLarge, color = BrassGold)
            Text("${(drive.steerInput * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
          }
        }
      }
    }

    // CENTER: Horn + Handbrake + Optional Manual Gears
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        HoldButton(
          label = "HORN",
          icon = { Icon(Icons.Default.Campaign, contentDescription = "Air Horn", tint = AsphaltDeep, modifier = Modifier.size(20.dp)) },
          activeColor = BrassGold,
          defaultBg = BrassGold,
          textColor = AsphaltDeep,
          modifier = Modifier
            .size(width = 64.dp, height = 52.dp)
            .testTag("horn_button"),
          onHeldChange = { vm.setHornHeld(it) },
        )
        Surface(
          onClick = { vm.toggleHandbrake() },
          color = if (drive.handbrakeOn) VermilionAccent else DashboardSlate,
          shape = RoundedCornerShape(12.dp),
          border = androidx.compose.foundation.BorderStroke(1.dp, if (drive.handbrakeOn) Color.White else Color.White.copy(alpha = 0.16f)),
          modifier = Modifier
            .size(width = 54.dp, height = 52.dp)
            .testTag("handbrake_button"),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text("P", style = MaterialTheme.typography.headlineMedium, color = Color.White)
          }
        }
      }
      if (!career.settings.automaticGearbox) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          OutlinedButton(
            onClick = { vm.shiftGearDown() },
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
            modifier = Modifier.height(48.dp),
          ) { Text("G−", color = TextPrimary) }
          OutlinedButton(
            onClick = { vm.shiftGearUp() },
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
            modifier = Modifier.height(48.dp),
          ) { Text("G+", color = SaffronPrimary) }
        }
      } else {
        Text(
          "IND ${if (drive.leftIndicator) "◀" else ""} ${if (drive.rightIndicator) "▶" else ""}".trim(),
          style = MaterialTheme.typography.labelSmall,
          color = TextMuted,
        )
      }
    }

    // RIGHT: Brake & Accelerator Pedals
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
      HoldButton(
        label = "BRAKE",
        icon = null,
        activeColor = VermilionAccent,
        defaultBg = Color(0xFF4A1D24),
        modifier = Modifier
          .size(width = 62.dp, height = 74.dp)
          .testTag("brake_pedal"),
        onHeldChange = { vm.setBrakeHeld(it) },
      )
      HoldButton(
        label = "GAS",
        icon = null,
        activeColor = HighwayGreen,
        defaultBg = Color(0xFF0E4930),
        modifier = Modifier
          .size(width = 66.dp, height = 88.dp)
          .testTag("gas_pedal"),
        onHeldChange = { vm.setGasHeld(it) },
      )
    }
  }
}

@Composable
private fun HoldButton(
  label: String,
  icon: (@Composable () -> Unit)?,
  activeColor: Color,
  defaultBg: Color = DashboardSlate,
  textColor: Color = TextPrimary,
  modifier: Modifier = Modifier,
  onHeldChange: (Boolean) -> Unit,
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(14.dp))
      .background(defaultBg)
      .border(1.5.dp, activeColor.copy(alpha = 0.72f), RoundedCornerShape(14.dp))
      .pointerInput(Unit) {
        detectTapGestures(
          onPress = {
            onHeldChange(true)
            try {
              awaitRelease()
            } finally {
              onHeldChange(false)
            }
          },
        )
      },
    contentAlignment = Alignment.Center,
  ) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
      icon?.invoke()
      Text(label, style = MaterialTheme.typography.labelLarge, color = textColor, fontSize = 16.sp)
    }
  }
}

@Composable
private fun InteractiveSteeringWheel(
  steerNormalized: Float,
  onSteerChange: (Float) -> Unit,
) {
  var wheelAngle by remember { mutableFloatStateOf(0f) }
  Box(
    modifier = Modifier
      .size(106.dp)
      .pointerInput(Unit) {
        detectDragGestures(
          onDragEnd = {
            wheelAngle = 0f
            onSteerChange(0f)
          },
          onDragCancel = {
            wheelAngle = 0f
            onSteerChange(0f)
          },
        ) { change, _ ->
          val cx = size.width / 2f
          val cy = size.height / 2f
          val ang = Math.toDegrees(atan2((change.position.y - cy).toDouble(), (change.position.x - cx).toDouble())).toFloat()
          val mapped = ((ang + 90f) / 70f).coerceIn(-1f, 1f)
          wheelAngle = mapped * 75f
          onSteerChange(mapped)
        }
      },
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      rotate(degrees = wheelAngle.takeIf { it != 0f } ?: steerNormalized * 65f) {
        drawCircle(Color(0xFF1F2937), radius = size.minDimension * 0.44f, style = Stroke(width = 16f))
        drawCircle(BrassGold, radius = size.minDimension * 0.14f)
        drawLine(Color(0xFF334155), Offset(size.width * 0.15f, size.height * 0.5f), Offset(size.width * 0.85f, size.height * 0.5f), strokeWidth = 10f)
        drawLine(Color(0xFF334155), Offset(size.width * 0.5f, size.height * 0.5f), Offset(size.width * 0.5f, size.height * 0.88f), strokeWidth = 10f)
        drawCircle(SaffronPrimary, radius = 6f, center = Offset(size.width * 0.5f, size.height * 0.08f))
      }
    }
  }
}

@Composable
private fun DhabaOverlay(
  dhabaName: String,
  greeting: String,
  career: CareerUiState,
  onService: (String) -> Unit,
  onLeave: () -> Unit,
) {
  val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_dhaba_stop) else null
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(AsphaltDeep.copy(alpha = 0.88f))
      .windowInsetsPadding(WindowInsets.statusBars)
      .windowInsetsPadding(WindowInsets.navigationBars)
      .padding(16.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      color = CockpitDark,
      shape = RoundedCornerShape(20.dp),
      border = androidx.compose.foundation.BorderStroke(1.dp, SaffronPrimary.copy(alpha = 0.5f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
        Box(modifier = Modifier.fillMaxWidth().height(155.dp)) {
          AsyncImage(
            model = R.drawable.img_dhaba_stop,
            contentDescription = "Roadside Indian Highway Dhaba",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(Brush.verticalGradient(listOf(Color.Transparent, CockpitDark))),
          )
          Column(
            modifier = Modifier
              .align(Alignment.BottomStart)
              .padding(14.dp),
          ) {
            Text(dhabaName.uppercase(), style = MaterialTheme.typography.headlineMedium, color = BrassGold)
            Text(greeting, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
          }
        }

        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("CASH: ₹${GameViewModel.formatInr(career.cashRupees)}", style = MaterialTheme.typography.labelMedium, color = BrassGold)
            Text("ENERGY ${career.needs.energy.roundToInt()}% • HUNGER ${career.needs.hunger.roundToInt()}%", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
          }

          career.toastMessage?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium, color = HighwayGreen)
          }

          DhabaOptionRow("Cutting Masala Chai", "Energy +22%, Hydration +16%", "₹25") { onService("chai") }
          DhabaOptionRow("Dal Tadka & Tandoori Roti", "Hunger 100%, Energy +18%", "₹180") { onService("meal") }
          DhabaOptionRow("Charpai Power Nap", "Energy 100%, Cools brakes & clears microsleep", "₹120") { onService("rest") }
          DhabaOptionRow("Radiator Coolant & Water", "Cools engine temp & hydration 100%", "₹90") { onService("coolant") }
          DhabaOptionRow("Diesel Refill (+up to 80L)", "₹96 per liter • highway pump", "PUMP") { onService("fuel") }
          DhabaOptionRow("Tyre Puncture Shop", "Patches flat tyre & restores +45% tread", "₹350") { onService("puncture") }

          Spacer(Modifier.height(4.dp))
          Button(
            onClick = onLeave,
            colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary, contentColor = AsphaltDeep),
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("leave_dhaba_button"),
          ) {
            Text("BACK TO HIGHWAY", style = MaterialTheme.typography.labelLarge)
          }
        }
      }
    }
  }
}

@Composable
private fun DhabaOptionRow(title: String, desc: String, price: String, onClick: () -> Unit) {
  Surface(
    onClick = onClick,
    color = DashboardSlate,
    shape = RoundedCornerShape(12.dp),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        Text(desc, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
      }
      Text(price, style = MaterialTheme.typography.labelLarge, color = SaffronPrimary)
    }
  }
}

@Composable
private fun PauseOverlay(
  career: CareerUiState,
  drive: DriveTelemetry,
  vm: GameViewModel,
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.Black.copy(alpha = 0.72f))
      .padding(24.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      color = CockpitDark,
      shape = RoundedCornerShape(20.dp),
      border = androidx.compose.foundation.BorderStroke(1.dp, BrassGold.copy(alpha = 0.45f)),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text("TRIP PAUSED", style = MaterialTheme.typography.displayMedium, color = BrassGold)
        Text(
          "${drive.currentJob?.title ?: "Free Haul"} • ${"%.1f".format(drive.distanceKm)} / ${drive.totalDistanceKm.toInt()} km",
          style = MaterialTheme.typography.bodyLarge,
          color = TextSecondary,
        )

        // Quick Season Switcher right inside Pause Menu!
        Text("WEATHER / SEASON", style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          SeasonMode.entries.forEach { mode ->
            DashChip(mode.label.take(6), career.settings.seasonMode == mode) {
              vm.updateSettings { it.copy(seasonMode = mode) }
            }
          }
        }
        Text("FESTIVAL", style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Festival.entries.forEach { fest ->
            DashChip(fest.label.take(7), career.settings.festival == fest) {
              vm.updateSettings { it.copy(festival = fest) }
            }
          }
        }

        Button(
          onClick = { vm.togglePause() },
          colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary, contentColor = AsphaltDeep),
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("resume_button"),
        ) {
          Icon(Icons.Default.PlayArrow, contentDescription = "Resume")
          Spacer(Modifier.width(6.dp))
          Text("RESUME DRIVE", style = MaterialTheme.typography.labelLarge)
        }
        OutlinedButton(
          onClick = { vm.toggleGearboxMode() },
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        ) {
          Text(
            "GEARBOX: ${if (career.settings.automaticGearbox) "AUTOMATIC" else "MANUAL"}",
            color = TextPrimary,
          )
        }
        OutlinedButton(
          onClick = { vm.exitDriveToHome() },
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("exit_drive_button"),
        ) {
          Text("EXIT TO HQ", color = VermilionAccent)
        }
      }
    }
  }
}

@Composable
private fun DeliverySummaryOverlay(
  summary: DeliverySummary,
  onDone: () -> Unit,
  onNextJob: () -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color.Black.copy(alpha = 0.80f))
      .padding(20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      color = CockpitDark,
      shape = RoundedCornerShape(22.dp),
      border = androidx.compose.foundation.BorderStroke(1.5.dp, HighwayGreen),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Text("DELIVERY COMPLETE!", style = MaterialTheme.typography.displayMedium, color = HighwayGreen)
        Text("Pune Wakad Depot • ${summary.jobTitle}", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
        Text("Integrity ${summary.cargoIntegrityPct}% • Time ${summary.timeTakenSec}s • ${summary.season.labelEn}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Spacer(Modifier.height(4.dp))
        ReceiptLine("Cargo Base Pay", "+₹${GameViewModel.formatInr(summary.basePay)}", TextPrimary)
        if (summary.onTimeBonus > 0L) ReceiptLine("On-Time Bonus", "+₹${GameViewModel.formatInr(summary.onTimeBonus)}", HighwayGreen)
        if (summary.fleetPassiveIncome > 0L) ReceiptLine("Hired Drivers Fleet", "+₹${GameViewModel.formatInr(summary.fleetPassiveIncome)}", BrassGold)
        if (summary.damagePenalty > 0L) ReceiptLine("Damage Deduction", "-₹${GameViewModel.formatInr(summary.damagePenalty)}", VermilionAccent)
        if (summary.finesIncurred > 0L) ReceiptLine("RTO / Traffic Fines", "-₹${GameViewModel.formatInr(summary.finesIncurred)}", VermilionAccent)
        if (summary.emiDeducted > 0L) ReceiptLine("Truck EMI Installment", "-₹${GameViewModel.formatInr(summary.emiDeducted)}", SaffronPrimary)
        Spacer(Modifier.height(4.dp))
        Surface(color = DashboardSlate, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text("NET CREDITED (+${summary.xpEarned} XP)", style = MaterialTheme.typography.titleMedium, color = BrassGold)
            Text("₹${GameViewModel.formatInr(summary.netEarned)}", style = MaterialTheme.typography.headlineMedium, color = HighwayGreen)
          }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedButton(onClick = onDone, modifier = Modifier.weight(1f).height(48.dp)) {
            Text("HOME HQ", color = TextPrimary)
          }
          Button(
            onClick = onNextJob,
            colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary, contentColor = AsphaltDeep),
            modifier = Modifier.weight(1f).height(48.dp),
          ) {
            Text("NEXT JOB", style = MaterialTheme.typography.labelLarge)
          }
        }
      }
    }
  }
}

@Composable
private fun ReceiptLine(label: String, value: String, color: Color) {
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
    Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
    Text(value, style = MaterialTheme.typography.labelMedium, color = color, fontWeight = FontWeight.Bold)
  }
}

private fun formatClock(hour: Float): String {
  val h = hour.toInt() % 24
  val m = ((hour - hour.toInt()) * 60f).toInt().coerceIn(0, 59)
  return "%02d:%02d".format(h, m)
}
