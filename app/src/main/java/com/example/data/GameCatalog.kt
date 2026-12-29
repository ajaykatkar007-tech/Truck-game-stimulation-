package com.example.data

import com.example.model.CargoJob
import com.example.model.HiredDriverInfo
import com.example.model.HighwayLandmark
import com.example.model.LandmarkType
import com.example.model.TruckSpec

object GameCatalog {
  const val ROUTE_TOTAL_KM = 20f
  const val DIESEL_PRICE_PER_LITER = 96L

  // Trademark-safe original fictional Indian commercial trucks
  val trucks: List<TruckSpec> =
    listOf(
      TruckSpec(
        id = "bv_shakti_6w",
        name = "Shakti 1615",
        brand = "BharatVahan",
        wheelers = 6,
        maxPayloadTons = 9,
        horsePower = 180,
        fuelTankLiters = 260f,
        maxSpeedKmh = 92f,
        brakingPower = 0.90f,
        coolingEfficiency = 0.85f,
        price = 850_000L,
        tollFee = 185,
        description = "Reliable 6-wheeler highway staple built for FMCG and market produce runs.",
      ),
      TruckSpec(
        id = "dv_vikram_10w",
        name = "Vikram 2820",
        brand = "Deccan Motors",
        wheelers = 10,
        maxPayloadTons = 16,
        horsePower = 240,
        fuelTankLiters = 350f,
        maxSpeedKmh = 96f,
        brakingPower = 1.00f,
        coolingEfficiency = 0.95f,
        price = 1_850_000L,
        tollFee = 260,
        description = "Workhorse 10-wheeler favored on Maharashtra steel, cement, and tanker routes.",
      ),
      TruckSpec(
        id = "sy_yodha_10w",
        name = "Yodha Ghat Special",
        brand = "Sahyadri Heavy",
        wheelers = 10,
        maxPayloadTons = 18,
        horsePower = 275,
        fuelTankLiters = 380f,
        maxSpeedKmh = 98f,
        brakingPower = 1.18f,
        coolingEfficiency = 1.15f,
        price = 2_400_000L,
        tollFee = 260,
        description = "Tuned retarder brakes and heavy radiator for Khandala Ghat descents and summer heat.",
      ),
      TruckSpec(
        id = "kv_veer_12w",
        name = "Veer 3528",
        brand = "Kisan Torque",
        wheelers = 12,
        maxPayloadTons = 24,
        horsePower = 300,
        fuelTankLiters = 420f,
        maxSpeedKmh = 94f,
        brakingPower = 1.12f,
        coolingEfficiency = 1.08f,
        price = 2_800_000L,
        tollFee = 310,
        description = "Long-chassis 12-wheeler engineered for cotton bales, milk tankers, and long expressways.",
      ),
      TruckSpec(
        id = "vs_samrat_14w",
        name = "Samrat 4836 Trailer",
        brand = "Vajra Hauler",
        wheelers = 14,
        maxPayloadTons = 36,
        horsePower = 360,
        fuelTankLiters = 520f,
        maxSpeedKmh = 90f,
        brakingPower = 1.24f,
        coolingEfficiency = 1.18f,
        price = 4_200_000L,
        tollFee = 360,
        description = "Flagship 14-wheeler tractor-trailer for port containers, fuel tankers, and car carriers.",
      ),
    )

  // 20 km scaled vertical slice: Mumbai (Kalamboli) -> Pune (Wakad)
  val mumbaiPuneLandmarks: List<HighwayLandmark> =
    listOf(
      HighwayLandmark(0.0f, "Mumbai • Kalamboli", "मुंबई • कलंबोली", "मुंबई • कळंबोली", LandmarkType.START),
      HighwayLandmark(4.0f, "Panvel FASTag Toll", "पनवेल फास्टैग टोल", "पनवेल फास्टॅग टोल", LandmarkType.TOLL_FASTAG),
      HighwayLandmark(8.0f, "Khalapur Highway Dhaba", "खालापूर ढाबा", "खालापूर ढाबा", LandmarkType.DHABA),
      HighwayLandmark(11.2f, "Khandala Ghat & Tunnel", "खंडाळा घाट व सुरंग", "खंडाळा घाट व बोगदा", LandmarkType.GHAT_TUNNEL),
      HighwayLandmark(14.8f, "Lonavala Dhaba Stop", "लोणावळा ढाबा", "लोणावळा ढाबा", LandmarkType.DHABA),
      HighwayLandmark(16.3f, "RTO Weighbridge Check", "आरटीओ धर्मकांटा", "आरटीओ वजन काटा", LandmarkType.RTO_WEIGHBRIDGE),
      HighwayLandmark(18.2f, "Talegaon Exit", "तळेगाव निकास", "तळेगाव बाहेर", LandmarkType.EXIT),
      HighwayLandmark(20.0f, "Pune • Wakad Depot", "पुणे • वाकड डिपो", "पुणे • वाकड यार्ड", LandmarkType.DESTINATION),
    )

  // Strictly livestock-free Indian cargo catalog
  val cargoJobs: List<CargoJob> =
    listOf(
      CargoJob(
        id = "job_fmcg",
        title = "FMCG Retail Crates",
        category = "FMCG",
        origin = "Kalamboli Hub",
        destination = "Wakad Market Yard",
        distanceKm = ROUTE_TOTAL_KM,
        weightTons = 7.5f,
        fragilityPct = 25,
        deadlineSec = 175,
        payRupees = 24_500L,
        minWheelers = 6,
        hazardNote = "Keep speeds smooth over potholes",
      ),
      CargoJob(
        id = "job_mangoes",
        title = "Ratnagiri Alphonso Mangoes",
        category = "Produce",
        origin = "Navi Mumbai APMC",
        destination = "Pune Gultekdi",
        distanceKm = ROUTE_TOTAL_KM,
        weightTons = 6.2f,
        fragilityPct = 62,
        deadlineSec = 155,
        payRupees = 32_000L,
        minWheelers = 6,
        hazardNote = "Urgent perishable load • gentle braking",
      ),
      CargoJob(
        id = "job_cement",
        title = "OPC Grade-53 Cement Bags",
        category = "Construction",
        origin = "Panvel Plant",
        destination = "Pimpri Site 4",
        distanceKm = ROUTE_TOTAL_KM,
        weightTons = 8.8f,
        fragilityPct = 10,
        deadlineSec = 200,
        payRupees = 26_000L,
        minWheelers = 6,
        hazardNote = "Heavy climb • use low gear on Ghat",
      ),
      CargoJob(
        id = "job_milk",
        title = "Chilled Milk Tanker",
        category = "Tanker",
        origin = "Raigad Dairy",
        destination = "Pune Processing",
        distanceKm = ROUTE_TOTAL_KM,
        weightTons = 13.5f,
        fragilityPct = 40,
        deadlineSec = 165,
        payRupees = 42_000L,
        minWheelers = 10,
        hazardNote = "Liquid surge increases sway in turns",
      ),
      CargoJob(
        id = "job_steel",
        title = "TMT Structural Steel Coils",
        category = "Industrial",
        origin = "Taloja MIDC",
        destination = "Chakan Auto Park",
        distanceKm = ROUTE_TOTAL_KM,
        weightTons = 15.8f,
        fragilityPct = 15,
        deadlineSec = 210,
        payRupees = 49_500L,
        minWheelers = 10,
        hazardNote = "Severe brake fade risk downhill",
      ),
      CargoJob(
        id = "job_cotton",
        title = "Vidarbha Cotton Bales",
        category = "Agriculture",
        origin = "Bhiwandi Warehouse",
        destination = "Hadapsar Looms",
        distanceKm = ROUTE_TOTAL_KM,
        weightTons = 19.5f,
        fragilityPct = 30,
        deadlineSec = 195,
        payRupees = 61_000L,
        minWheelers = 12,
        hazardNote = "Wide high load • watch wind & ghats",
      ),
      CargoJob(
        id = "job_container",
        title = "JNPT 40ft Export Container",
        category = "Container",
        origin = "Nhava Sheva Port",
        destination = "Talegaon ICD",
        distanceKm = ROUTE_TOTAL_KM,
        weightTons = 28.0f,
        fragilityPct = 22,
        deadlineSec = 220,
        payRupees = 88_000L,
        minWheelers = 14,
        hazardNote = "Maximum weight • use Engine Brake!",
      ),
      CargoJob(
        id = "job_fuel",
        title = "Highway Diesel Tanker",
        category = "Hazmat Fuel",
        origin = "Chembur Terminal",
        destination = "Lonavala Depot",
        distanceKm = ROUTE_TOTAL_KM,
        weightTons = 26.5f,
        fragilityPct = 78,
        deadlineSec = 205,
        payRupees = 98_500L,
        minWheelers = 14,
        hazardNote = "Zero collision bonus +₹15,000",
      ),
      CargoJob(
        id = "job_cars",
        title = "Hatchback Car Carrier",
        category = "Automotive",
        origin = "Mumbai Dockyard",
        destination = "Hinjewadi Showroom",
        distanceKm = ROUTE_TOTAL_KM,
        weightTons = 22.0f,
        fragilityPct = 70,
        deadlineSec = 215,
        payRupees = 84_000L,
        minWheelers = 12,
        hazardNote = "High fragility • avoid rough shoulders",
      ),
    )

  val driversRoster: List<HiredDriverInfo> =
    listOf(
      HiredDriverInfo("drv_ramesh", "Ramesh Pawar", "Satara, MH", 82, 4_500L, 45_000L, false),
      HiredDriverInfo("drv_harpreet", "Harpreet Gill", "Ludhiana, PB", 90, 7_200L, 85_000L, false),
      HiredDriverInfo("drv_santosh", "Santosh Jadhav", "Kolhapur, MH", 78, 4_100L, 38_000L, false),
      HiredDriverInfo("drv_imran", "Imran Shaikh", "Nashik, MH", 86, 5_900L, 65_000L, false),
      HiredDriverInfo("drv_karthik", "Karthik Nair", "Hubballi, KA", 93, 9_000L, 120_000L, false),
    )

  val dhabaGreetings: List<String> =
    listOf(
      "\"Aao ustaad! Garam masala chai aur dal tadka ready hai!\"",
      "\"ये भाऊ! घाटातला थकवा घालवायला गरम चहा घ्या आणि चारपाईवर आराम करा.\"",
      "\"Brake thande kar lo bhau, Khandala Ghat aage tez hai!\"",
      "\"Summer heat is sharp today — top up water & coolant before Pune!\"",
    )

  fun findTruck(id: String): TruckSpec = trucks.firstOrNull { it.id == id } ?: trucks.first()
}
