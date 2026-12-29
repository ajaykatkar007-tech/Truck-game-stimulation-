package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import com.example.data.GameCatalog
import com.example.data.GameDao
import com.example.data.HiredDriverEntity
import com.example.data.IndiaTruckDatabase
import com.example.data.OwnedTruckEntity
import com.example.data.PlayerProfileEntity
import com.example.data.TripRecordEntity
import com.example.game.RoadProfile
import com.example.model.ActiveAlert
import com.example.model.AppScreen
import com.example.model.BackSlogan
import com.example.model.CabinDecorations
import com.example.model.CargoJob
import com.example.model.ControlMode
import com.example.model.DeliverySummary
import com.example.model.DriveTelemetry
import com.example.model.DriverNeeds
import com.example.model.Festival
import com.example.model.GameSettings
import com.example.model.GraphicsPreset
import com.example.model.HiredDriverInfo
import com.example.model.HudLanguage
import com.example.model.RadioStation
import com.example.model.Season
import com.example.model.SeasonMode
import com.example.model.TimeMode
import com.example.model.TrafficEntity
import com.example.model.TrafficKind
import com.example.model.TruckArtTheme
import com.example.model.TruckSpec
import com.example.model.TruckWearState
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CareerUiState(
  val isLoaded: Boolean = false,
  val currentScreen: AppScreen = AppScreen.HOME,
  val cashRupees: Long = 145_000L,
  val fastagBalance: Long = 2_000L,
  val xp: Int = 0,
  val jobsCompleted: Int = 0,
  val totalKmDriven: Float = 0f,
  val totalFinesPaid: Long = 0L,
  val permitValidTrips: Int = 5,
  val activeTruckId: String = "bv_shakti_6w",
  val fleetWear: Map<String, TruckWearState> = emptyMap(),
  val ownedTruckIds: Set<String> = setOf("bv_shakti_6w"),
  val decorations: CabinDecorations = CabinDecorations(),
  val needs: DriverNeeds = DriverNeeds(),
  val settings: GameSettings = GameSettings(),
  val drivers: List<HiredDriverInfo> = GameCatalog.driversRoster,
  val recentTrips: List<TripRecordEntity> = emptyList(),
  val dhabaGreeting: String = GameCatalog.dhabaGreetings.first(),
  val toastMessage: String? = null,
) {
  val activeTruck: TruckSpec
    get() = GameCatalog.findTruck(activeTruckId)

  val activeWear: TruckWearState
    get() = fleetWear[activeTruckId] ?: TruckWearState(fuelLiters = activeTruck.fuelTankLiters * 0.85f)

  val level: Int
    get() = 1 + (xp / 350)
}

class GameViewModel(application: Application) : AndroidViewModel(application) {
  private val dao: GameDao = IndiaTruckDatabase.get(application).dao()
  private val sound = SoundEngine()

  private val _career = MutableStateFlow(CareerUiState())
  val career: StateFlow<CareerUiState> = _career.asStateFlow()

  private val _drive = MutableStateFlow(DriveTelemetry())
  val drive: StateFlow<DriveTelemetry> = _drive.asStateFlow()

  private var nextTrafficId = 1
  private var nextAlertId = 1L
  private var alertTimerSec = 0f
  private var passedToll = false
  private var passedRto = false
  private var blinkTimer = 0f
  private var seasonTimer = 0f
  private var lightningTimer = 7f
  private var spawnCooldown = 1.6f
  private var lastCollisionCooldown = 0f
  private var tiltSteerInput = 0f
  private var buttonSteerLeft = false
  private var buttonSteerRight = false
  private var wheelSteerInput = 0f
  private var gasHeld = false
  private var brakeHeld = false
  private var hornHeld = false
  private var simAccumTime = 0f

  private val gearRatios = floatArrayOf(0f, 3.8f, 2.5f, 1.85f, 1.42f, 1.12f, 0.90f)
  private val gearMaxKmh = floatArrayOf(0f, 20f, 34f, 49f, 65f, 80f, 102f)

  init {
    sound.start()
    loadFromDb()
  }

  private fun loadFromDb() {
    viewModelScope.launch {
      val profile = dao.getProfile() ?: PlayerProfileEntity().also { dao.saveProfile(it) }
      val savedTrucks = dao.getTrucks()
      val fleetWear = mutableMapOf<String, TruckWearState>()
      val ownedIds = mutableSetOf<String>()

      if (savedTrucks.isEmpty()) {
        val starter = GameCatalog.trucks.first()
        val entity = OwnedTruckEntity(starter.id, owned = true, fuelLiters = starter.fuelTankLiters * 0.85f)
        dao.saveTruck(entity)
        ownedIds.add(starter.id)
        fleetWear[starter.id] = TruckWearState(fuelLiters = entity.fuelLiters)
      } else {
        savedTrucks.forEach { t ->
          if (t.owned) ownedIds.add(t.truckId)
          fleetWear[t.truckId] =
            TruckWearState(
              fuelLiters = t.fuelLiters,
              engineHealth = t.engineHealth,
              tireHealth = t.tireHealth,
              brakeHealth = t.brakeHealth,
              bodyHealth = t.bodyHealth,
              flatTire = t.flatTire,
              emiRemaining = t.emiRemaining,
            )
        }
      }
      if (ownedIds.isEmpty()) ownedIds.add(GameCatalog.trucks.first().id)

      val savedDrivers = dao.getDrivers().associateBy { it.driverId }
      val driversList =
        GameCatalog.driversRoster.map { d ->
          d.copy(hired = savedDrivers[d.id]?.hired == true)
        }

      val recentTrips = dao.getRecentTrips()

      _career.value =
        CareerUiState(
          isLoaded = true,
          cashRupees = profile.cashRupees,
          fastagBalance = profile.fastagBalance,
          xp = profile.xp,
          jobsCompleted = profile.jobsCompleted,
          totalKmDriven = profile.totalKmDriven,
          totalFinesPaid = profile.totalFinesPaid,
          permitValidTrips = profile.permitValidTrips,
          activeTruckId = if (ownedIds.contains(profile.activeTruckId)) profile.activeTruckId else ownedIds.first(),
          fleetWear = fleetWear,
          ownedTruckIds = ownedIds,
          decorations =
            CabinDecorations(
              artTheme = runCatching { TruckArtTheme.valueOf(profile.artThemeName) }.getOrDefault(TruckArtTheme.MUMBAI_SAFFRON),
              slogan = runCatching { BackSlogan.valueOf(profile.sloganName) }.getOrDefault(BackSlogan.HORN_OK),
              hasMarigoldGarland = profile.hasMarigold,
              hasLemonChilli = profile.hasLemonChilli,
              hasDashboardIdol = profile.hasIdol,
            ),
          needs = DriverNeeds(profile.energy, profile.hunger, profile.hydration),
          settings =
            GameSettings(
              seasonMode = runCatching { SeasonMode.valueOf(profile.seasonMode) }.getOrDefault(SeasonMode.AUTO),
              festival = runCatching { Festival.valueOf(profile.festival) }.getOrDefault(Festival.NONE),
              timeMode = runCatching { TimeMode.valueOf(profile.timeMode) }.getOrDefault(TimeMode.AUTO),
              graphics = runCatching { GraphicsPreset.valueOf(profile.graphicsPreset) }.getOrDefault(GraphicsPreset.HIGH),
              controlMode = runCatching { ControlMode.valueOf(profile.controlMode) }.getOrDefault(ControlMode.BUTTONS),
              automaticGearbox = profile.automaticGearbox,
              language = runCatching { HudLanguage.valueOf(profile.language) }.getOrDefault(HudLanguage.EN),
              soundEnabled = profile.soundEnabled,
              radioStation = runCatching { RadioStation.valueOf(profile.radioStation) }.getOrDefault(RadioStation.BHAJAN),
            ),
          drivers = driversList,
          recentTrips = recentTrips,
        )
    }
  }

  private fun persistProfileAndActiveTruck() {
    val st = _career.value
    viewModelScope.launch {
      dao.saveProfile(
        PlayerProfileEntity(
          id = 1,
          cashRupees = st.cashRupees,
          fastagBalance = st.fastagBalance,
          xp = st.xp,
          jobsCompleted = st.jobsCompleted,
          totalKmDriven = st.totalKmDriven,
          totalFinesPaid = st.totalFinesPaid,
          permitValidTrips = st.permitValidTrips,
          activeTruckId = st.activeTruckId,
          artThemeName = st.decorations.artTheme.name,
          sloganName = st.decorations.slogan.name,
          hasMarigold = st.decorations.hasMarigoldGarland,
          hasLemonChilli = st.decorations.hasLemonChilli,
          hasIdol = st.decorations.hasDashboardIdol,
          energy = st.needs.energy,
          hunger = st.needs.hunger,
          hydration = st.needs.hydration,
          seasonMode = st.settings.seasonMode.name,
          festival = st.settings.festival.name,
          timeMode = st.settings.timeMode.name,
          graphicsPreset = st.settings.graphics.name,
          controlMode = st.settings.controlMode.name,
          automaticGearbox = st.settings.automaticGearbox,
          language = st.settings.language.name,
          soundEnabled = st.settings.soundEnabled,
          radioStation = st.settings.radioStation.name,
        ),
      )
      val activeWear = st.activeWear
      dao.saveTruck(
        OwnedTruckEntity(
          truckId = st.activeTruckId,
          owned = st.ownedTruckIds.contains(st.activeTruckId),
          fuelLiters = activeWear.fuelLiters,
          engineHealth = activeWear.engineHealth,
          tireHealth = activeWear.tireHealth,
          brakeHealth = activeWear.brakeHealth,
          bodyHealth = activeWear.bodyHealth,
          flatTire = activeWear.flatTire,
          emiRemaining = activeWear.emiRemaining,
        ),
      )
    }
  }

  fun navigate(screen: AppScreen) {
    _career.update { it.copy(currentScreen = screen, toastMessage = null) }
    if (screen != AppScreen.DRIVE) {
      sound.update(_career.value.settings.soundEnabled, false, 850f, false, 0)
    }
  }

  fun clearToast() {
    _career.update { it.copy(toastMessage = null) }
  }

  private fun showToast(msg: String) {
    _career.update { it.copy(toastMessage = msg) }
  }

  private fun pushAlert(text: String, warning: Boolean) {
    alertTimerSec = 3.2f
    _drive.update { it.copy(activeAlert = ActiveAlert(nextAlertId++, text, warning)) }
    if (warning) sound.playAlert()
  }

  // --- Start / Stop Driving ---
  fun startJobOrQuickDrive(job: CargoJob? = null) {
    val st = _career.value
    val activeTruck = st.activeTruck
    val chosenJob =
      job
        ?: GameCatalog.cargoJobs.firstOrNull { it.minWheelers <= activeTruck.wheelers }
        ?: GameCatalog.cargoJobs.first()

    if (chosenJob.minWheelers > activeTruck.wheelers) {
      showToast("Need at least a ${chosenJob.minWheelers}-wheeler truck in Garage for ${chosenJob.title}.")
      return
    }

    // Ensure truck starts with enough fuel to at least launch if player got stranded
    val wear = st.activeWear
    if (wear.fuelLiters < 10f) {
      val updated = wear.copy(fuelLiters = 45f)
      _career.update { it.copy(fleetWear = it.fleetWear + (activeTruck.id to updated)) }
      showToast("Emergency 45L reserve fuel added.")
    }

    val startSeason =
      when (st.settings.seasonMode) {
        SeasonMode.AUTO -> listOf(Season.SUMMER, Season.MONSOON, Season.WINTER)[(st.jobsCompleted) % 3]
        SeasonMode.SUMMER -> Season.SUMMER
        SeasonMode.MONSOON -> Season.MONSOON
        SeasonMode.WINTER -> Season.WINTER
      }
    val startHour = st.settings.timeMode.fixedHour ?: when (startSeason) {
      Season.SUMMER -> 10.5f
      Season.MONSOON -> 15.0f
      Season.WINTER -> 6.8f
    }

    passedToll = false
    passedRto = false
    spawnCooldown = 1.0f
    gasHeld = false
    brakeHeld = false
    hornHeld = false
    buttonSteerLeft = false
    buttonSteerRight = false
    wheelSteerInput = 0f

    val initialTraffic =
      listOf(
        TrafficEntity(nextTrafficId++, TrafficKind.MSRTC_BUS, 0.36f, -0.52f, 44f, 0.34f, 0xFFB91C1C),
        TrafficEntity(nextTrafficId++, TrafficKind.AUTO_RICKSHAW, 0.62f, 0.45f, 34f, 0.22f, 0xFF16A34A),
        TrafficEntity(nextTrafficId++, TrafficKind.CAR, 0.90f, 0.05f, 58f, 0.26f, 0xFFE2E8F0),
      )

    _drive.value =
      DriveTelemetry(
        isDriving = true,
        isPaused = false,
        distanceKm = 0f,
        totalDistanceKm = chosenJob.distanceKm,
        speedKmh = 0f,
        rpm = 850f,
        gear = 1,
        wipersOn = startSeason == Season.MONSOON,
        headlightsOn = startHour < 7.2f || startHour > 17.8f || startSeason != Season.SUMMER,
        timeOfDayHour = startHour,
        activeSeason = startSeason,
        activeFestival = st.settings.festival,
        wetness = if (startSeason == Season.MONSOON) 0.92f else 0f,
        fogDensity = if (startSeason == Season.WINTER) 0.72f else if (startSeason == Season.MONSOON) 0.32f else 0f,
        heatHaze = if (startSeason == Season.SUMMER) 0.85f else 0f,
        traffic = initialTraffic,
        currentJob = chosenJob,
        gpsVoiceHint = RoadProfile.gpsHint(0f, 0f, st.settings.language),
      )
    _career.update { it.copy(currentScreen = AppScreen.DRIVE) }
    pushAlert("Trip started: ${chosenJob.title} (${chosenJob.weightTons}t)", false)
  }

  fun togglePause() {
    _drive.update { it.copy(isPaused = !it.isPaused) }
  }

  fun exitDriveToHome() {
    gasHeld = false
    brakeHeld = false
    hornHeld = false
    persistProfileAndActiveTruck()
    _drive.update { it.copy(isDriving = false, isPaused = false, atDhabaName = null, deliverySummary = null) }
    navigate(AppScreen.HOME)
  }

  // --- Controls ---
  fun setGasHeld(held: Boolean) {
    gasHeld = held
  }

  fun setBrakeHeld(held: Boolean) {
    brakeHeld = held
  }

  fun setButtonSteer(left: Boolean, right: Boolean) {
    buttonSteerLeft = left
    buttonSteerRight = right
  }

  fun setWheelSteer(value: Float) {
    wheelSteerInput = value.coerceIn(-1f, 1f)
  }

  fun setTiltSteer(value: Float) {
    tiltSteerInput = value.coerceIn(-1f, 1f)
  }

  fun setHornHeld(held: Boolean) {
    hornHeld = held
    _drive.update { it.copy(hornActive = held) }
    if (held) scatterTrafficWithHorn()
  }

  fun toggleHandbrake() {
    sound.playGearClunk()
    _drive.update { it.copy(handbrakeOn = !it.handbrakeOn) }
  }

  fun toggleEngineBrake() {
    sound.playTick()
    _drive.update { it.copy(engineBrakeOn = !it.engineBrakeOn) }
  }

  fun toggleWipers() {
    sound.playTick()
    _drive.update { it.copy(wipersOn = !it.wipersOn) }
  }

  fun toggleHeadlights() {
    sound.playTick()
    _drive.update { it.copy(headlightsOn = !it.headlightsOn) }
  }

  fun toggleLeftIndicator() {
    sound.playTick()
    _drive.update { it.copy(leftIndicator = !it.leftIndicator, rightIndicator = false) }
  }

  fun toggleRightIndicator() {
    sound.playTick()
    _drive.update { it.copy(rightIndicator = !it.rightIndicator, leftIndicator = false) }
  }

  fun shiftGearUp() {
    sound.playGearClunk()
    _drive.update { it.copy(gear = (it.gear + 1).coerceAtMost(6)) }
  }

  fun shiftGearDown() {
    sound.playGearClunk()
    _drive.update { it.copy(gear = (it.gear - 1).coerceAtLeast(-1)) }
  }

  fun cycleRadio() {
    val all = RadioStation.entries
    val next = all[(_career.value.settings.radioStation.ordinal + 1) % all.size]
    _career.update { it.copy(settings = it.settings.copy(radioStation = next)) }
    pushAlert("Radio: ${next.title} (${next.vibe})", false)
    persistProfileAndActiveTruck()
  }

  fun toggleGearboxMode() {
    val next = !_career.value.settings.automaticGearbox
    _career.update { it.copy(settings = it.settings.copy(automaticGearbox = next)) }
    pushAlert(if (next) "Gearbox: Automatic" else "Gearbox: Manual (Use +/-)", false)
    persistProfileAndActiveTruck()
  }

  private fun scatterTrafficWithHorn() {
    val d = _drive.value
    val nextTraffic =
      d.traffic.map { entity ->
        if (entity.zKm in 0.05f..0.72f && !entity.reactedToHorn) {
          when (entity.kind) {
            TrafficKind.COW, TrafficKind.AUTO_RICKSHAW, TrafficKind.MOTORBIKE, TrafficKind.WRONG_SIDE_AUTO -> {
              val side = if (entity.laneOffset >= 0f) 0.88f else -0.88f
              entity.copy(laneOffset = side, reactedToHorn = true)
            }
            else -> entity
          }
        } else {
          entity
        }
      }
    _drive.update { it.copy(traffic = nextTraffic) }
  }

  // --- Dhaba Stop ---
  fun enterNearbyDhaba() {
    val name = _drive.value.nearbyDhabaName ?: return
    _career.update { it.copy(dhabaGreeting = GameCatalog.dhabaGreetings.random()) }
    gasHeld = false
    brakeHeld = false
    _drive.update { it.copy(atDhabaName = name, speedKmh = 0f, isPaused = true) }
  }

  fun leaveDhaba() {
    _drive.update { it.copy(atDhabaName = null, isPaused = false, engineTempC = it.engineTempC.coerceAtMost(88f), brakeHeatPct = 10f) }
    persistProfileAndActiveTruck()
  }

  fun buyDhabaService(serviceId: String) {
    val st = _career.value
    val truck = st.activeTruck
    val wear = st.activeWear
    when (serviceId) {
      "chai" -> {
        if (st.cashRupees < 25L) return showToast("Not enough cash for chai.")
        _career.update {
          it.copy(
            cashRupees = it.cashRupees - 25L,
            needs = it.needs.copy(energy = (it.needs.energy + 22f).coerceAtMost(100f), hydration = (it.needs.hydration + 16f).coerceAtMost(100f)),
            toastMessage = "Cutting Masala Chai served! Energy +22%",
          )
        }
      }
      "meal" -> {
        if (st.cashRupees < 180L) return showToast("Not enough cash for Dal Tadka thali.")
        _career.update {
          it.copy(
            cashRupees = it.cashRupees - 180L,
            needs = it.needs.copy(hunger = 100f, hydration = (it.needs.hydration + 28f).coerceAtMost(100f), energy = (it.needs.energy + 18f).coerceAtMost(100f)),
            toastMessage = "Dal Tadka & Tandoori Roti enjoyed!",
          )
        }
      }
      "rest" -> {
        if (st.cashRupees < 120L) return showToast("Not enough cash for charpai rest.")
        _career.update {
          it.copy(
            cashRupees = it.cashRupees - 120L,
            needs = DriverNeeds(100f, it.needs.hunger.coerceAtLeast(60f), it.needs.hydration.coerceAtLeast(65f)),
            toastMessage = "Charpai power nap complete! Alertness 100%.",
          )
        }
        _drive.update { it.copy(microsleepIntensity = 0f, brakeHeatPct = 5f, engineTempC = 80f) }
      }
      "coolant" -> {
        if (st.cashRupees < 90L) return showToast("Not enough cash for coolant.")
        _career.update {
          it.copy(
            cashRupees = it.cashRupees - 90L,
            needs = it.needs.copy(hydration = 100f),
            toastMessage = "Radiator coolant & water topped up!",
          )
        }
        _drive.update { it.copy(engineTempC = 76f, isOverheated = false) }
      }
      "fuel" -> {
        val needed = (truck.fuelTankLiters - wear.fuelLiters).coerceAtLeast(0f)
        val fill = minOf(needed, 80f)
        val cost = (fill * GameCatalog.DIESEL_PRICE_PER_LITER).toLong()
        if (fill < 1f) return showToast("Diesel tank is already full!")
        if (st.cashRupees < cost) return showToast("Need ₹$cost to fill ${fill.toInt()}L diesel.")
        _career.update {
          it.copy(
            cashRupees = it.cashRupees - cost,
            fleetWear = it.fleetWear + (truck.id to wear.copy(fuelLiters = wear.fuelLiters + fill)),
            toastMessage = "Added ${fill.toInt()}L diesel (₹$cost).",
          )
        }
        _drive.update { it.copy(isOutOfFuel = false) }
      }
      "puncture" -> {
        if (st.cashRupees < 350L) return showToast("Need ₹350 for tyre puncture shop.")
        _career.update {
          it.copy(
            cashRupees = it.cashRupees - 350L,
            fleetWear = it.fleetWear + (truck.id to wear.copy(flatTire = false, tireHealth = (wear.tireHealth + 45f).coerceAtMost(100f))),
            toastMessage = "Tyre patched & balanced at roadside shop!",
          )
        }
      }
    }
    sound.playCash()
    persistProfileAndActiveTruck()
  }

  // --- Main Fixed-Timestep Simulation Loop (called from Compose withFrameNanos) ---
  fun stepSimulation(rawDt: Float) {
    val d = _drive.value
    if (!d.isDriving || d.isPaused || d.deliverySummary != null) {
      sound.update(_career.value.settings.soundEnabled, false, 850f, false, 0)
      return
    }

    val dt = rawDt.coerceIn(0.001f, 0.05f)
    simAccumTime += dt
    val st = _career.value
    val truck = st.activeTruck
    val wear = st.activeWear
    val job = d.currentJob ?: return
    val settings = st.settings

    // Indicator blinker
    blinkTimer += dt
    val indicatorBlink = if (d.leftIndicator || d.rightIndicator) (blinkTimer % 0.7f) < 0.35f else false

    // Alert auto-dismiss
    var activeAlert = d.activeAlert
    if (alertTimerSec > 0f) {
      alertTimerSec -= dt
      if (alertTimerSec <= 0f) activeAlert = null
    }

    // Smooth Season & Weather Transitions
    val targetSeason =
      when (settings.seasonMode) {
        SeasonMode.AUTO -> {
          seasonTimer += dt
          when (((seasonTimer / 55f).toInt() + st.jobsCompleted) % 3) {
            0 -> Season.SUMMER
            1 -> Season.MONSOON
            else -> Season.WINTER
          }
        }
        SeasonMode.SUMMER -> Season.SUMMER
        SeasonMode.MONSOON -> Season.MONSOON
        SeasonMode.WINTER -> Season.WINTER
      }

    val targetWetness = if (targetSeason == Season.MONSOON) 1f else 0f
    val targetFog = if (targetSeason == Season.WINTER) 0.78f else if (targetSeason == Season.MONSOON) 0.34f else 0.04f
    val targetHeat = if (targetSeason == Season.SUMMER) 0.92f else 0f

    val wetness = lerp(d.wetness, targetWetness, dt * 0.35f)
    val fogDensity = lerp(d.fogDensity, targetFog, dt * 0.30f)
    val heatHaze = lerp(d.heatHaze, targetHeat, dt * 0.35f)

    // Monsoon Lightning
    var lightning = (d.lightningFlash - dt * 2.8f).coerceAtLeast(0f)
    if (targetSeason == Season.MONSOON) {
      lightningTimer -= dt
      if (lightningTimer <= 0f) {
        lightning = 0.85f
        lightningTimer = Random.nextFloat() * 10f + 5f
      }
    }

    // Day/Night clock (24h smoothly advances during auto mode)
    val hour =
      settings.timeMode.fixedHour ?: ((d.timeOfDayHour + dt * 0.08f) % 24f)

    // Steering source
    val steerTarget =
      when (settings.controlMode) {
        ControlMode.BUTTONS -> (if (buttonSteerRight) 1f else 0f) - (if (buttonSteerLeft) 1f else 0f)
        ControlMode.WHEEL -> wheelSteerInput
        ControlMode.TILT -> tiltSteerInput
      }
    val steerSmooth = lerp(d.steerInput, steerTarget, dt * 9.5f)

    val gradePct = RoadProfile.gradePctAt(d.distanceKm)
    val curve = RoadProfile.curveAt(d.distanceKm)
    val roughness = RoadProfile.roughnessAt(d.distanceKm)

    // Load mass penalty (tons)
    val massFactor = 1f + (job.weightTons / truck.maxPayloadTons.toFloat()) * 0.85f
    val grip = (1f - wetness * 0.36f - (if (targetSeason == Season.WINTER) 0.16f else 0f) - (if (wear.flatTire) 0.25f else 0f)).coerceAtLeast(0.42f)

    // Transmission & RPM
    var gear = d.gear
    val isOutOfFuel = wear.fuelLiters <= 0.1f
    val isOverheated = d.engineTempC >= 116f

    val throttle = if (gasHeld && !d.handbrakeOn && !isOutOfFuel && !isOverheated) 1f else 0f
    val brakeInput = if (brakeHeld) 1f else 0f

    if (settings.automaticGearbox && gear >= 1) {
      val maxForGear = gearMaxKmh[gear]
      val downshiftThreshold = if (gear > 1) gearMaxKmh[gear - 1] - 11f else 0f
      if (d.speedKmh > maxForGear - 3f && gear < 6) {
        gear++
      } else if (gear > 1 && d.speedKmh < downshiftThreshold) {
        gear--
      }
    } else if (settings.automaticGearbox && gear == 0 && throttle > 0f) {
      gear = 1
    }

    // Acceleration / Gravity / Braking physics
    val gearTorque = if (gear in 1..6) gearRatios[gear] * 4.4f else if (gear == -1) -6.5f else 0f
    val engineAccel = throttle * (gearTorque * (truck.horsePower / 210f)) / massFactor
    val gravityAccel = -gradePct * 1.45f * massFactor * 0.65f // downhill speeds up, uphill slows down
    val airDrag = d.speedKmh * 0.048f

    // Brake Fade physics on Ghats
    var brakeHeat = d.brakeHeatPct
    if (brakeInput > 0.2f && d.speedKmh > 18f) {
      val hillMul = if (gradePct < -2f) 2.2f else 0.9f
      brakeHeat = (brakeHeat + dt * 11.5f * hillMul * massFactor / truck.brakingPower).coerceIn(0f, 100f)
    } else {
      val coolRate = 4.6f + (if (targetSeason == Season.MONSOON) 2.8f else 0f)
      brakeHeat = (brakeHeat - dt * coolRate).coerceIn(8f, 100f)
    }
    val brakeFadeMul = if (brakeHeat > 60f) 1f - ((brakeHeat - 60f) / 40f) * 0.62f else 1f
    val serviceBrakeDecel = brakeInput * 36f * truck.brakingPower * brakeFadeMul * grip
    val engineBrakeDecel = if (d.engineBrakeOn && d.speedKmh > 12f) 10.5f * truck.brakingPower else 0f
    val handbrakeDecel = if (d.handbrakeOn) 44f else 0f
    val roughDrag = roughness * d.speedKmh * 0.08f

    var speed = d.speedKmh
    val netAccel =
      engineAccel + gravityAccel - airDrag - roughDrag -
        (if (speed > 0f) serviceBrakeDecel + engineBrakeDecel + handbrakeDecel else 0f)

    speed =
      if (gear == -1) {
        (speed + engineAccel * dt + (if (brakeInput > 0f) 20f * dt else 0f)).coerceIn(-18f, 0f)
      } else {
        (speed + netAccel * dt).coerceIn(0f, truck.maxSpeedKmh)
      }

    // RPM curve
    val gearCap = if (gear in 1..6) gearMaxKmh[gear] else 20f
    val targetRpm =
      if (gear == 0) 800f + throttle * 1100f
      else 780f + (abs(speed) / gearCap).coerceIn(0f, 1.15f) * 1850f
    val rpm = lerp(d.rpm, targetRpm, dt * 6f)

    // Engine Temperature (Summer & heavy uphill risk)
    val heatRise =
      (if (throttle > 0f && rpm > 1900f) 2.8f else 0f) +
        (if (gradePct > 3f) gradePct * 0.55f else 0f) +
        (if (targetSeason == Season.SUMMER) 1.6f else -0.4f) +
        (if (targetSeason == Season.MONSOON) -1.2f else 0f)
    val cooling = (2.1f + speed * 0.025f) * truck.coolingEfficiency
    val engineTemp = (d.engineTempC + (heatRise - cooling) * dt).coerceIn(72f, 120f)
    if (engineTemp >= 112f && d.engineTempC < 112f) {
      pushAlert("ENGINE OVERHEATING! Ease throttle or cool at Dhaba!", true)
    }

    // Advance highway position (scaled so 20 km completes in a fun ~2.5-3.5 min vertical slice run)
    val kmPerSec = (abs(speed) / 3600f) * 6.8f
    val nextDist = (d.distanceKm + if (speed >= 0f) kmPerSec * dt else -kmPerSec * dt * 0.5f).coerceIn(0f, job.distanceKm)
    val roadScroll = d.roadScroll + speed * dt * 0.085f

    // Lateral steering + curve centrifugal drift + flat-tire pull
    val curvePush = -curve * (speed / 75f) * 0.48f
    val flatPull = if (wear.flatTire) 0.20f * sin(simAccumTime * 5f) + 0.14f else 0f
    var lat = d.lateralOffset + (steerSmooth * 1.48f * (0.45f + (abs(speed) / 90f) * 0.7f) + curvePush + flatPull) * dt
    lat = lat.coerceIn(-1.12f, 1.12f)

    // Wear & Needs drain
    val fuelBurn = (0.04f + throttle * 0.24f * massFactor + (if (gear in 1..2) 0.07f else 0f)) * dt
    val newFuel = (wear.fuelLiters - fuelBurn).coerceAtLeast(0f)
    val tireWearRate = (0.022f + roughness * 0.09f + (if (targetSeason == Season.SUMMER) 0.025f else 0f)) * (abs(speed) / 80f) * dt
    val newTire = (wear.tireHealth - tireWearRate).coerceAtLeast(5f)
    var flatTire = wear.flatTire
    if (!flatTire && newTire < 28f && roughness > 0.4f && Random.nextFloat() < dt * 0.25f) {
      flatTire = true
      pushAlert("FLAT TYRE! Visit a Dhaba puncture shop soon!", true)
    }

    val newEngineHp = (wear.engineHealth - (if (engineTemp > 106f) 0.45f else 0.015f) * dt).coerceAtLeast(15f)
    val newBrakeHp = (wear.brakeHealth - (if (brakeHeat > 72f) 0.4f else 0.01f) * dt).coerceAtLeast(20f)
    val newEnergy = (st.needs.energy - (0.09f + (if (hour > 21f || hour < 5f) 0.08f else 0f)) * dt).coerceAtLeast(4f)
    val newHunger = (st.needs.hunger - 0.06f * dt).coerceAtLeast(5f)
    val newHydration = (st.needs.hydration - (if (targetSeason == Season.SUMMER) 0.14f else 0.05f) * dt).coerceAtLeast(5f)

    // Microsleep drooping eyelid effect when drowsy
    val microsleep =
      if (newEnergy < 26f) {
        val severity = (26f - newEnergy) / 26f
        ((sin(simAccumTime * 1.4f) * 0.5f + 0.5f) * severity).coerceIn(0f, 0.88f)
      } else {
        0f
      }

    // Wiper animation
    val wiperAngle = if (d.wipersOn) sin(simAccumTime * 5.2f) else lerp(d.wiperAngle, -0.9f, dt * 4f)

    // Charming swinging lemon-chilli & marigold physics
    val potholeShake = if (abs(speed) > 12f) roughness * (sin(simAccumTime * 27f) * 0.5f + sin(simAccumTime * 13f) * 0.5f) + (if (flatTire) sin(simAccumTime * 22f) * 0.5f else 0f) else 0f
    val charmSwing = lerp(d.charmSwingAngle, -steerSmooth * 0.65f - curve * 0.3f + potholeShake * 0.2f, dt * 7.5f)

    // FASTag Toll Plaza (KM 4.0)
    var tollsPaid = d.tollsPaidThisTrip
    var fines = d.finesThisTrip
    var gateProgress = d.fastagGateProgress
    var cash = st.cashRupees
    var fastag = st.fastagBalance

    if (nextDist in 3.65f..4.25f) {
      gateProgress = lerp(gateProgress, 1f, dt * 4f)
    } else {
      gateProgress = lerp(gateProgress, 0f, dt * 2.5f)
    }

    if (!passedToll && nextDist >= 4.0f) {
      passedToll = true
      val toll = truck.tollFee.toLong()
      if (fastag >= toll) {
        fastag -= toll
        tollsPaid += toll
        sound.playTollBeep()
        pushAlert("FASTag Scanned: ₹$toll deducted • Safe journey!", false)
      } else {
        val cashPenalty = toll * 2
        cash = (cash - cashPenalty).coerceAtLeast(0L)
        tollsPaid += cashPenalty
        sound.playAlert()
        pushAlert("FASTag Low! Cash lane double toll: ₹$cashPenalty", true)
      }
    }

    // RTO Weighbridge Checkpoint (KM 16.3)
    if (!passedRto && nextDist >= 16.3f) {
      passedRto = true
      if (speed > 66f) {
        fines += 1_000L
        pushAlert("RTO Speed Camera! e-Challan ₹1,000 (>65 km/h)", true)
      } else if (st.permitValidTrips <= 0) {
        fines += 1_500L
        pushAlert("Permit Expired! RTO Fine ₹1,500 (Renew in HQ)", true)
      } else {
        sound.playTollBeep()
        pushAlert("RTO Weighbridge Clear • Documents verified!", false)
      }
    }

    // Spawn & Update Indian Traffic AI
    spawnCooldown -= dt
    val maxTrafficCount = when (settings.graphics) {
      GraphicsPreset.LOW -> 4
      GraphicsPreset.MEDIUM -> 6
      GraphicsPreset.HIGH -> 8
    }
    val updatedTraffic = mutableListOf<TrafficEntity>()
    var cargoDamage = d.cargoDamagePct
    var bodyHp = wear.bodyHealth
    lastCollisionCooldown = (lastCollisionCooldown - dt).coerceAtLeast(0f)

    // Off-road shoulder rough damage
    if (abs(lat) > 0.94f && abs(speed) > 25f) {
      cargoDamage = (cargoDamage + dt * 2.2f * (job.fragilityPct / 50f)).coerceAtMost(100f)
    }

    for (entity in d.traffic) {
      val relSpeedKmh = if (entity.kind == TrafficKind.WRONG_SIDE_AUTO) speed + entity.speedKmh else speed - entity.speedKmh
      val relKm = (relSpeedKmh / 3600f) * 6.8f * dt
      entity.zKm -= relKm
      entity.weavePhase += dt

      // Authentic lane AI quirks
      when (entity.kind) {
        TrafficKind.AUTO_RICKSHAW, TrafficKind.MOTORBIKE -> {
          if (!entity.reactedToHorn) {
            entity.laneOffset = (entity.laneOffset + sin(entity.weavePhase * 1.4f) * 0.08f * dt).coerceIn(-0.85f, 0.85f)
          }
        }
        TrafficKind.COW -> {
          if (!entity.reactedToHorn && entity.zKm in 0.1f..0.7f) {
            entity.laneOffset = (entity.laneOffset + 0.06f * dt).coerceIn(-0.75f, 0.75f)
          }
        }
        else -> {}
      }

      // Collision detection
      if (entity.zKm in -0.025f..0.045f && abs(entity.laneOffset - lat) < (entity.width + 0.19f) && lastCollisionCooldown <= 0f) {
        if (entity.kind == TrafficKind.POLICE_CHECK) {
          if (speed > 62f) {
            fines += 750L
            pushAlert("Police Check! Overspeeding challan ₹750", true)
          }
        } else {
          val dmgHit = if (entity.kind == TrafficKind.COW) 16f else 11f
          cargoDamage = (cargoDamage + dmgHit * (0.6f + job.fragilityPct / 100f)).coerceAtMost(100f)
          bodyHp = (bodyHp - 6f).coerceAtLeast(15f)
          speed *= 0.55f
          if (entity.kind == TrafficKind.COW) {
            fines += 1_200L
            pushAlert("Cow collision! Honk earlier to clear lane (-₹1,200)", true)
          } else {
            fines += 500L
            pushAlert("Traffic scrape! Cargo damaged +${dmgHit.toInt()}%", true)
          }
        }
        lastCollisionCooldown = 1.6f
      }

      if (entity.zKm > -0.06f && entity.zKm < 1.25f) {
        updatedTraffic.add(entity)
      }
    }

    if (spawnCooldown <= 0f && updatedTraffic.size < maxTrafficCount) {
      spawnCooldown = Random.nextFloat() * 1.9f + 1.1f
      updatedTraffic.add(spawnTrafficEntity(nextDist, settings.festival))
    }

    // Nearby Dhaba detection
    val dhaba = RoadProfile.nearestDhaba(nextDist)
    val nextLm = GameCatalog.mumbaiPuneLandmarks.firstOrNull { it.km > nextDist } ?: GameCatalog.mumbaiPuneLandmarks.last()

    // Hazard banners
    val hazardBanner =
      when {
        targetSeason == Season.MONSOON && nextDist in 10.5f..14.0f -> "LANDSLIDE & SLIPPERY GHAT CAUTION"
        targetSeason == Season.WINTER && fogDensity > 0.55f -> "DENSE FOG • HEADLIGHTS & LOW SPEED"
        isOverheated -> "COOLANT BOILING • STOP AT DHABA"
        brakeHeat > 72f -> "BRAKE FADE DANGER! USE ENGINE BRAKE"
        newEnergy < 22f -> "MICROSLEEP WARNING! REST AT DHABA"
        newFuel < 22f -> "LOW DIESEL! REFUEL AT DHABA"
        nextDist in 3.3f..4.2f -> "FASTAG TOLL PLAZA AHEAD"
        nextDist in 15.8f..16.6f -> "RTO WEIGHBRIDGE CHECKPOINT"
        else -> null
      }

    // Update career live resources
    _career.update {
      it.copy(
        cashRupees = cash,
        fastagBalance = fastag,
        needs = DriverNeeds(newEnergy, newHunger, newHydration),
        fleetWear =
          it.fleetWear +
            (truck.id to
              wear.copy(
                fuelLiters = newFuel,
                tireHealth = newTire,
                engineHealth = newEngineHp,
                brakeHealth = newBrakeHp,
                bodyHealth = bodyHp,
                flatTire = flatTire,
              )),
      )
    }

    // Check Route Completion (Pune Wakad Depot!)
    val elapsed = d.elapsedSec + dt
    if (nextDist >= job.distanceKm) {
      completeDelivery(job, cargoDamage, elapsed, tollsPaid, fines, targetSeason)
      return
    }

    // Sound Engine feedback
    sound.update(
      enabled = settings.soundEnabled,
      driving = true,
      rpm = rpm,
      hornActive = hornHeld,
      radioIndex = settings.radioStation.ordinal,
    )

    _drive.update {
      it.copy(
        distanceKm = nextDist,
        speedKmh = speed,
        rpm = rpm,
        gear = gear,
        lateralOffset = lat,
        steerInput = steerSmooth,
        throttleInput = throttle,
        brakeInput = brakeInput,
        wiperAngle = wiperAngle,
        indicatorBlinkOn = indicatorBlink,
        engineTempC = engineTemp,
        brakeHeatPct = brakeHeat,
        roadGradePct = gradePct,
        roadCurve = curve,
        roadScroll = roadScroll,
        surfaceRoughness = roughness,
        wetness = wetness,
        fogDensity = fogDensity,
        heatHaze = heatHaze,
        lightningFlash = lightning,
        potholeShake = potholeShake,
        charmSwingAngle = charmSwing,
        microsleepIntensity = microsleep,
        timeOfDayHour = hour,
        activeSeason = targetSeason,
        activeFestival = settings.festival,
        cargoDamagePct = cargoDamage,
        elapsedSec = elapsed,
        tollsPaidThisTrip = tollsPaid,
        finesThisTrip = fines,
        fastagGateProgress = gateProgress,
        traffic = updatedTraffic,
        nearbyDhabaName = dhaba?.let { lm -> RoadProfile.localizedName(lm, settings.language) },
        nextLandmarkLabel = RoadProfile.localizedName(nextLm, settings.language),
        nextLandmarkDistKm = (nextLm.km - nextDist).coerceAtLeast(0f),
        gpsVoiceHint = RoadProfile.gpsHint(nextDist, gradePct, settings.language),
        hazardBanner = hazardBanner,
        isOverheated = isOverheated,
        isOutOfFuel = isOutOfFuel,
        activeAlert = activeAlert,
      )
    }
  }

  private fun spawnTrafficEntity(km: Float, festival: Festival): TrafficEntity {
    val roll = Random.nextFloat()
    val lane = listOf(-0.62f, 0.0f, 0.58f).random()
    return when {
      roll < 0.22f -> TrafficEntity(nextTrafficId++, TrafficKind.AUTO_RICKSHAW, 1.15f, lane, 33f, 0.22f, 0xFF16A34A)
      roll < 0.36f -> TrafficEntity(nextTrafficId++, TrafficKind.MSRTC_BUS, 1.18f, -0.58f, 44f, 0.34f, 0xFFDC2626)
      roll < 0.52f -> TrafficEntity(nextTrafficId++, TrafficKind.MOTORBIKE, 1.12f, lane, 48f, 0.14f, 0xFF3B82F6)
      roll < 0.65f -> TrafficEntity(nextTrafficId++, TrafficKind.TRACTOR, 1.16f, 0.64f, 22f, 0.28f, 0xFFEAB308)
      roll < 0.78f -> TrafficEntity(nextTrafficId++, TrafficKind.CAR, 1.16f, lane, 58f, 0.25f, 0xFFCBD5E1)
      roll < 0.87f -> TrafficEntity(nextTrafficId++, TrafficKind.COW, 1.12f, if (Random.nextBoolean()) 0.35f else -0.3f, 2f, 0.24f, 0xFFF5F0E6)
      roll < 0.93f -> TrafficEntity(nextTrafficId++, TrafficKind.WRONG_SIDE_AUTO, 1.18f, 0.68f, 28f, 0.22f, 0xFF0EA5E9)
      festival != Festival.NONE && roll < 0.97f -> TrafficEntity(nextTrafficId++, TrafficKind.BARAAT, 1.18f, -0.15f, 10f, 0.42f, 0xFFEC4899)
      else -> TrafficEntity(nextTrafficId++, TrafficKind.POLICE_CHECK, 1.16f, -0.78f, 0f, 0.25f, 0xFF1E3A8A)
    }
  }

  private fun completeDelivery(
    job: CargoJob,
    cargoDamagePct: Float,
    elapsedSec: Float,
    tollsPaid: Long,
    fines: Long,
    season: Season,
  ) {
    sound.playCash()
    val st = _career.value
    val wear = st.activeWear
    val integrity = (100f - cargoDamagePct).toInt().coerceIn(0, 100)
    val onTimeBonus = if (elapsedSec <= job.deadlineSec) 4_500L else 0L
    val damagePenalty = (job.payRupees * (cargoDamagePct / 100f) * 0.55f).toLong()
    val emiDeducted = if (wear.emiRemaining > 0L) minOf(wear.emiRemaining, 6_500L) else 0L
    val fleetIncome = st.drivers.filter { it.hired }.sumOf { it.tripIncome }
    val net = (job.payRupees + onTimeBonus + fleetIncome - damagePenalty - fines - emiDeducted).coerceAtLeast(1_500L)
    val xpEarned = 90 + (integrity / 2) + (if (onTimeBonus > 0L) 35 else 0)

    val summary =
      DeliverySummary(
        jobTitle = job.title,
        basePay = job.payRupees,
        onTimeBonus = onTimeBonus,
        damagePenalty = damagePenalty,
        tollsPaid = tollsPaid,
        finesIncurred = fines,
        emiDeducted = emiDeducted,
        fleetPassiveIncome = fleetIncome,
        netEarned = net,
        xpEarned = xpEarned,
        cargoIntegrityPct = integrity,
        timeTakenSec = elapsedSec.toInt(),
        season = season,
      )

    val record =
      TripRecordEntity(
        jobTitle = job.title,
        weightTons = job.weightTons,
        netEarned = net,
        fines = fines,
        cargoIntegrityPct = integrity,
        season = season.labelEn,
        timestampMs = System.currentTimeMillis(),
      )

    _career.update {
      it.copy(
        cashRupees = it.cashRupees + net,
        xp = it.xp + xpEarned,
        jobsCompleted = it.jobsCompleted + 1,
        totalKmDriven = it.totalKmDriven + job.distanceKm,
        totalFinesPaid = it.totalFinesPaid + fines,
        permitValidTrips = (it.permitValidTrips - 1).coerceAtLeast(0),
        fleetWear = it.fleetWear + (it.activeTruckId to wear.copy(emiRemaining = (wear.emiRemaining - emiDeducted).coerceAtLeast(0L))),
        recentTrips = listOf(record) + it.recentTrips.take(19),
      )
    }

    _drive.update { it.copy(speedKmh = 0f, isDriving = false, deliverySummary = summary) }
    viewModelScope.launch { dao.insertTrip(record) }
    persistProfileAndActiveTruck()
  }

  // --- Garage & Fleet Actions ---
  fun selectTruck(truckId: String) {
    if (!_career.value.ownedTruckIds.contains(truckId)) return
    _career.update { it.copy(activeTruckId = truckId, toastMessage = "Selected ${GameCatalog.findTruck(truckId).name}") }
    persistProfileAndActiveTruck()
  }

  fun buyTruck(truck: TruckSpec, financeEmi: Boolean) {
    val st = _career.value
    if (st.ownedTruckIds.contains(truck.id)) return
    val downPayment = if (financeEmi) (truck.price * 0.20).toLong() else truck.price
    val remainingEmi = if (financeEmi) truck.price - downPayment else 0L
    if (st.cashRupees < downPayment) {
      showToast("Need ₹${formatInr(downPayment)} ${if (financeEmi) "down payment" else "cash"} to buy ${truck.name}.")
      return
    }
    val newWear = TruckWearState(fuelLiters = truck.fuelTankLiters, emiRemaining = remainingEmi)
    _career.update {
      it.copy(
        cashRupees = it.cashRupees - downPayment,
        ownedTruckIds = it.ownedTruckIds + truck.id,
        activeTruckId = truck.id,
        fleetWear = it.fleetWear + (truck.id to newWear),
        toastMessage = "${truck.brand} ${truck.name} added to your fleet!",
      )
    }
    sound.playCash()
    viewModelScope.launch {
      dao.saveTruck(OwnedTruckEntity(truck.id, owned = true, fuelLiters = truck.fuelTankLiters, emiRemaining = remainingEmi))
    }
    persistProfileAndActiveTruck()
  }

  fun repairActiveTruck(kind: String) {
    val st = _career.value
    val truck = st.activeTruck
    val wear = st.activeWear
    when (kind) {
      "fuel" -> {
        val fill = (truck.fuelTankLiters - wear.fuelLiters).coerceAtLeast(0f)
        val cost = (fill * GameCatalog.DIESEL_PRICE_PER_LITER).toLong()
        if (fill < 1f) return showToast("Tank already full!")
        if (st.cashRupees < cost) return showToast("Need ₹${formatInr(cost)} for full tank.")
        _career.update {
          it.copy(cashRupees = it.cashRupees - cost, fleetWear = it.fleetWear + (truck.id to wear.copy(fuelLiters = truck.fuelTankLiters)), toastMessage = "Diesel tank filled!")
        }
      }
      "service" -> {
        val cost = 2_400L
        if (st.cashRupees < cost) return showToast("Need ₹2,400 for engine service.")
        _career.update {
          it.copy(cashRupees = it.cashRupees - cost, fleetWear = it.fleetWear + (truck.id to wear.copy(engineHealth = 100f, brakeHealth = 100f, bodyHealth = 100f)), toastMessage = "Full engine & brake overhaul complete!")
        }
      }
      "tires" -> {
        val cost = 3_200L
        if (st.cashRupees < cost) return showToast("Need ₹3,200 for new tyres.")
        _career.update {
          it.copy(cashRupees = it.cashRupees - cost, fleetWear = it.fleetWear + (truck.id to wear.copy(tireHealth = 100f, flatTire = false)), toastMessage = "Fresh highway radial tyres fitted!")
        }
      }
    }
    sound.playCash()
    persistProfileAndActiveTruck()
  }

  fun setArtTheme(theme: TruckArtTheme) {
    val st = _career.value
    if (st.cashRupees < theme.price && st.decorations.artTheme != theme) {
      return showToast("Need ₹${formatInr(theme.price)} for ${theme.label}.")
    }
    val cost = if (st.decorations.artTheme == theme) 0L else theme.price
    _career.update {
      it.copy(cashRupees = it.cashRupees - cost, decorations = it.decorations.copy(artTheme = theme), toastMessage = "Cabin theme set: ${theme.label}")
    }
    persistProfileAndActiveTruck()
  }

  fun setBackSlogan(slogan: BackSlogan) {
    val st = _career.value
    val cost = if (st.decorations.slogan == slogan) 0L else slogan.price
    if (st.cashRupees < cost) return showToast("Need ₹${formatInr(cost)} for slogan paint.")
    _career.update {
      it.copy(cashRupees = it.cashRupees - cost, decorations = it.decorations.copy(slogan = slogan), toastMessage = "Painted: ${slogan.text}")
    }
    persistProfileAndActiveTruck()
  }

  fun toggleDecor(which: String) {
    _career.update {
      val d = it.decorations
      val next =
        when (which) {
          "marigold" -> d.copy(hasMarigoldGarland = !d.hasMarigoldGarland)
          "nimbu" -> d.copy(hasLemonChilli = !d.hasLemonChilli)
          else -> d.copy(hasDashboardIdol = !d.hasDashboardIdol)
        }
      it.copy(decorations = next)
    }
    persistProfileAndActiveTruck()
  }

  // --- Company HQ Actions ---
  fun hireDriver(driverId: String) {
    val st = _career.value
    val target = st.drivers.firstOrNull { it.id == driverId } ?: return
    if (target.hired) return
    if (st.cashRupees < target.hireCost) return showToast("Need ₹${formatInr(target.hireCost)} to hire ${target.name}.")
    _career.update {
      it.copy(
        cashRupees = it.cashRupees - target.hireCost,
        drivers = it.drivers.map { d -> if (d.id == driverId) d.copy(hired = true) else d },
        toastMessage = "${target.name} joined your transport company!",
      )
    }
    sound.playCash()
    viewModelScope.launch { dao.saveDriver(HiredDriverEntity(driverId, true)) }
    persistProfileAndActiveTruck()
  }

  fun topUpFastag(amount: Long = 1_000L) {
    val st = _career.value
    if (st.cashRupees < amount) return showToast("Not enough cash to recharge FASTag.")
    _career.update {
      it.copy(cashRupees = it.cashRupees - amount, fastagBalance = it.fastagBalance + amount, toastMessage = "FASTag recharged +₹${formatInr(amount)}!")
    }
    sound.playTollBeep()
    persistProfileAndActiveTruck()
  }

  fun renewPermits() {
    val cost = 2_500L
    val st = _career.value
    if (st.cashRupees < cost) return showToast("Need ₹2,500 to renew National & MH RTO permits.")
    _career.update {
      it.copy(cashRupees = it.cashRupees - cost, permitValidTrips = it.permitValidTrips + 8, toastMessage = "Permits renewed for 8 trips!")
    }
    sound.playCash()
    persistProfileAndActiveTruck()
  }

  // --- Settings Actions ---
  fun updateSettings(transform: (GameSettings) -> GameSettings) {
    _career.update { it.copy(settings = transform(it.settings)) }
    persistProfileAndActiveTruck()
  }

  override fun onCleared() {
    super.onCleared()
    sound.release()
  }

  private fun lerp(a: Float, b: Float, t: Float): Float = a + (b - a) * t.coerceIn(0f, 1f)

  companion object {
    fun formatInr(amount: Long): String {
      val s = abs(amount).toString()
      val formatted =
        if (s.length <= 3) s
        else {
          val last3 = s.takeLast(3)
          val rest = s.dropLast(3).reversed().chunked(2).joinToString(",").reversed()
          "$rest,$last3"
        }
      return if (amount < 0) "-$formatted" else formatted
    }
  }
}
