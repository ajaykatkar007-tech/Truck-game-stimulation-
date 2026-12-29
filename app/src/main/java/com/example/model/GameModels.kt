package com.example.model

enum class AppScreen {
  HOME,
  DRIVE,
  JOBS,
  GARAGE,
  COMPANY,
  SETTINGS,
  BLUEPRINT,
}

enum class Season(val labelEn: String, val labelHi: String, val labelMr: String) {
  SUMMER("Summer", "गर्मी", "उन्हाळा"),
  MONSOON("Monsoon", "मानसून", "पावसाळा"),
  WINTER("Winter", "सर्दी", "हिवाळा"),
}

enum class SeasonMode(val label: String) {
  AUTO("Auto Cycle"),
  SUMMER("Summer"),
  MONSOON("Monsoon"),
  WINTER("Winter"),
}

enum class Festival(val label: String) {
  NONE("Regular Day"),
  DIWALI("Diwali"),
  HOLI("Holi"),
  GANPATI("Ganpati"),
}

enum class GraphicsPreset(val label: String, val detailScale: Float, val maxParticles: Int) {
  LOW("Low", 0.5f, 36),
  MEDIUM("Medium", 0.8f, 75),
  HIGH("High", 1.0f, 130),
}

enum class ControlMode(val label: String) {
  BUTTONS("Touch Arrows"),
  WHEEL("Touch Wheel"),
  TILT("Tilt Steer"),
}

enum class TimeMode(val label: String, val fixedHour: Float?) {
  AUTO("Auto Day/Night", null),
  SUNRISE("Sunrise 06:30", 6.5f),
  NOON("Noon 12:30", 12.5f),
  SUNSET("Sunset 18:15", 18.25f),
  NIGHT("Night 22:00", 22.0f),
}

enum class HudLanguage(val label: String) {
  EN("English"),
  HI("हिंदी"),
  MR("मराठी"),
}

enum class RadioStation(val title: String, val vibe: String) {
  OFF("Radio Off", "Silence"),
  BHAJAN("Highway Bhajan", "Devotional Morning"),
  BOLLY_RETRO("Mumbai Retro", "90s Tape Hits"),
  FOLK("Pune Folk Dhol", "Lavani & Rhythms"),
}

enum class TruckArtTheme(val label: String, val price: Long) {
  MUMBAI_SAFFRON("Mumbai Saffron", 0L),
  RAJASTHANI_ROYAL("Rajasthani Royal", 45000L),
  SAHYADRI_GREEN("Sahyadri Emerald", 35000L),
  NIGHT_CHROME("Highway Chrome", 65000L),
}

enum class BackSlogan(val text: String, val price: Long) {
  HORN_OK("HORN OK PLEASE", 0L),
  BURI_NAZAR("बुरी नज़र वाले तेरा मुँह काला", 5000L),
  MERA_BHARAT("MERA BHARAT MAHAN", 8000L),
  SAFE_DRIVE("KEEP DISTANCE • SAVE FUEL", 4000L),
}

data class TruckSpec(
  val id: String,
  val name: String,
  val brand: String,
  val wheelers: Int,
  val maxPayloadTons: Int,
  val horsePower: Int,
  val fuelTankLiters: Float,
  val maxSpeedKmh: Float,
  val brakingPower: Float,
  val coolingEfficiency: Float,
  val price: Long,
  val tollFee: Int,
  val description: String,
)

data class CargoJob(
  val id: String,
  val title: String,
  val category: String,
  val origin: String,
  val destination: String,
  val distanceKm: Float,
  val weightTons: Float,
  val fragilityPct: Int,
  val deadlineSec: Int,
  val payRupees: Long,
  val minWheelers: Int,
  val hazardNote: String,
)

data class HighwayLandmark(
  val km: Float,
  val nameEn: String,
  val nameHi: String,
  val nameMr: String,
  val type: LandmarkType,
)

enum class LandmarkType {
  START,
  TOLL_FASTAG,
  DHABA,
  GHAT_TUNNEL,
  RTO_WEIGHBRIDGE,
  EXIT,
  DESTINATION,
}

enum class TrafficKind {
  AUTO_RICKSHAW,
  MSRTC_BUS,
  MOTORBIKE,
  TRACTOR,
  CAR,
  COW,
  POLICE_CHECK,
  BARAAT,
  WRONG_SIDE_AUTO,
}

data class TrafficEntity(
  val id: Int,
  val kind: TrafficKind,
  var zKm: Float,
  var laneOffset: Float, // -1.0 left .. 1.0 right
  var speedKmh: Float,
  val width: Float,
  val colorHex: Long,
  var reactedToHorn: Boolean = false,
  var passedByPlayer: Boolean = false,
  var weavePhase: Float = 0f,
)

data class TruckWearState(
  val fuelLiters: Float = 220f,
  val engineHealth: Float = 100f,
  val tireHealth: Float = 100f,
  val brakeHealth: Float = 100f,
  val bodyHealth: Float = 100f,
  val flatTire: Boolean = false,
  val emiRemaining: Long = 0L,
)

data class CabinDecorations(
  val artTheme: TruckArtTheme = TruckArtTheme.MUMBAI_SAFFRON,
  val slogan: BackSlogan = BackSlogan.HORN_OK,
  val hasMarigoldGarland: Boolean = true,
  val hasLemonChilli: Boolean = true,
  val hasDashboardIdol: Boolean = true,
)

data class DriverNeeds(
  val energy: Float = 92f, // 0..100
  val hunger: Float = 86f, // 0..100
  val hydration: Float = 90f, // 0..100
)

data class GameSettings(
  val seasonMode: SeasonMode = SeasonMode.AUTO,
  val festival: Festival = Festival.NONE,
  val timeMode: TimeMode = TimeMode.AUTO,
  val graphics: GraphicsPreset = GraphicsPreset.HIGH,
  val controlMode: ControlMode = ControlMode.BUTTONS,
  val automaticGearbox: Boolean = true,
  val language: HudLanguage = HudLanguage.EN,
  val soundEnabled: Boolean = true,
  val radioStation: RadioStation = RadioStation.BHAJAN,
)

data class DeliverySummary(
  val jobTitle: String,
  val basePay: Long,
  val onTimeBonus: Long,
  val damagePenalty: Long,
  val tollsPaid: Long,
  val finesIncurred: Long,
  val emiDeducted: Long,
  val fleetPassiveIncome: Long,
  val netEarned: Long,
  val xpEarned: Int,
  val cargoIntegrityPct: Int,
  val timeTakenSec: Int,
  val season: Season,
)

data class HiredDriverInfo(
  val id: String,
  val name: String,
  val region: String,
  val skillPct: Int,
  val tripIncome: Long,
  val hireCost: Long,
  val hired: Boolean,
)

data class DhabaServiceResult(
  val message: String,
  val success: Boolean,
)

data class ActiveAlert(
  val id: Long,
  val text: String,
  val isWarning: Boolean,
)

data class DriveTelemetry(
  val isDriving: Boolean = false,
  val isPaused: Boolean = false,
  val atDhabaName: String? = null,
  val nearbyDhabaName: String? = null,
  val distanceKm: Float = 0f,
  val totalDistanceKm: Float = 20f,
  val speedKmh: Float = 0f,
  val rpm: Float = 850f,
  val gear: Int = 1, // -1 R, 0 N, 1..6
  val lateralOffset: Float = 0.0f, // -1.1 .. 1.1
  val steerInput: Float = 0f,
  val throttleInput: Float = 0f,
  val brakeInput: Float = 0f,
  val handbrakeOn: Boolean = false,
  val engineBrakeOn: Boolean = false,
  val wipersOn: Boolean = false,
  val wiperAngle: Float = 0f,
  val headlightsOn: Boolean = true,
  val leftIndicator: Boolean = false,
  val rightIndicator: Boolean = false,
  val indicatorBlinkOn: Boolean = false,
  val hornActive: Boolean = false,
  val engineTempC: Float = 84f,
  val brakeHeatPct: Float = 10f,
  val roadGradePct: Float = 0f, // + uphill, - downhill
  val roadCurve: Float = 0f, // -1 left .. +1 right
  val roadScroll: Float = 0f,
  val surfaceRoughness: Float = 0f,
  val wetness: Float = 0f, // 0..1 smooth transition
  val fogDensity: Float = 0f, // 0..1 smooth transition
  val heatHaze: Float = 0f, // 0..1 smooth transition
  val lightningFlash: Float = 0f,
  val potholeShake: Float = 0f,
  val charmSwingAngle: Float = 0f,
  val microsleepIntensity: Float = 0f, // 0..1 eyelid droop
  val timeOfDayHour: Float = 7.2f,
  val activeSeason: Season = Season.SUMMER,
  val activeFestival: Festival = Festival.NONE,
  val cargoDamagePct: Float = 0f,
  val elapsedSec: Float = 0f,
  val tollsPaidThisTrip: Long = 0L,
  val finesThisTrip: Long = 0L,
  val fastagGateProgress: Float = 0f, // 0 closed .. 1 open
  val traffic: List<TrafficEntity> = emptyList(),
  val nextLandmarkLabel: String = "Panvel FASTag Plaza",
  val nextLandmarkDistKm: Float = 4.0f,
  val gpsVoiceHint: String = "Straight on NH-48 Expressway",
  val hazardBanner: String? = null,
  val deliverySummary: DeliverySummary? = null,
  val isOverheated: Boolean = false,
  val isOutOfFuel: Boolean = false,
  val activeAlert: ActiveAlert? = null,
  val tripEndedMessage: String? = null,
  val currentJob: CargoJob? = null,
)
