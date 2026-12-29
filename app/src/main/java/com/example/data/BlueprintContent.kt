package com.example.data

data class BlueprintSection(
  val id: String,
  val tabLabel: String,
  val title: String,
  val subtitle: String,
  val blocks: List<BlueprintBlock>,
)

data class BlueprintBlock(
  val heading: String,
  val body: String,
  val isCode: Boolean = false,
)

object BlueprintContent {
  val sections: List<BlueprintSection> =
    listOf(
      BlueprintSection(
        id = "gdd",
        tabLabel = "1. GDD",
        title = "Game Design Document",
        subtitle = "India Truck Simulator • Pillars, Loops & INR Economy",
        blocks =
          listOf(
            BlueprintBlock(
              "Core Pillars",
              "1) Authentic Indian Highway Soul (saffron truck art, dhabas, Nimbu-Mirchi, FASTag, dual air horns).\n" +
                "2) Tactile Heavy-Vehicle Realism (load mass, ghat brake fade, overheating, tire wear, microsleep).\n" +
                "3) Dynamic Monsoon-to-Summer India (weather visibly alters grip, visibility, cooling & road hazards).\n" +
                "4) Accessible Mastery (casual auto + touch/tilt on Android, manual splitter + wheel on PC).",
            ),
            BlueprintBlock(
              "Core Gameplay Loop",
              "Select Cargo Job -> Inspect Truck & Permit -> Navigate NH-48 Traffic & Toll Plaza -> Manage Fatigue/Heat at Dhabas -> Conquer Khandala Ghat with Engine Brake -> Deliver Cargo for INR Payout -> Repair, Upgrade Cab Art, Finance Bigger Wheelers & Hire AI Drivers.",
            ),
            BlueprintBlock(
              "Economy Balance (INR)",
              "• Starter Driver-for-Hire payouts: ₹18,000–₹32,000 per 20 km scaled leg (adjusted by fragility & deadline).\n" +
                "• Operating costs: Diesel ₹96/L, FASTag ₹185–₹360/axle class, Dhaba chai/rest ₹25–₹180, Tire patch ₹350, RTO e-Challan ₹500–₹2,000.\n" +
                "• Fleet Tiers: 6W ₹8.5L -> 10W ₹18.5L -> Ghat Spec ₹24L -> 12W ₹28L -> 14W Trailer ₹42L (20% down EMI option).\n" +
                "• AI Drivers yield ₹4,100–₹9,000 passive margin per completed player haul. Zero pay-to-win; cosmetic DLC only.",
            ),
          ),
      ),
      BlueprintSection(
        id = "arch",
        tabLabel = "2. Arch",
        title = "UE5 Technical Architecture",
        subtitle = "Modular C++ / Blueprint Layout & Android Scalability",
        blocks =
          listOf(
            BlueprintBlock(
              "Engine & Rendering Stack",
              "• PC Primary: Unreal Engine 5.4+ (Nanite static meshes, Lumen GI, Chaos Vehicles, PCG Framework, Niagara VFX, World Partition, Volumetric Clouds).\n" +
                "• Android Secondary: Forward Shading / Vulkan Mobile deferred-lite, baked/HLOD lighting, cascade shadows, instanced foliage, Low/Med/High scalability profiles.",
            ),
            BlueprintBlock(
              "Project Folder Structure",
              "Source/IndiaTruckSim/\n" +
                "  ├── Core/         (GameInstance, SaveGameSubsystem, Settings)\n" +
                "  ├── Vehicles/     (ChaosTruckPawn, CabinArtComponent, BrakeHeat)\n" +
                "  ├── Environment/  (WeatherManager, DayNightCycle, SeasonMPC)\n" +
                "  ├── TrafficAI/    (TrafficSpawner, CowHazard, AutoRickshawAI)\n" +
                "  ├── Economy/      (JobBoardSubsystem, FleetManager, FASTagGate)\n" +
                "  └── UI/           (CommonUI HUD, GPSVoice, LocalizedSignage)\n" +
                "Content/IndiaTruckSim/{Maps/MH, Vehicles, Audio, Megascans, PCG}",
              isCode = true,
            ),
          ),
      ),
      BlueprintSection(
        id = "roadmap",
        tabLabel = "3. Roadmap",
        title = "12-Month Roadmap & INR Budget",
        subtitle = "Team of 12 (Lead Eng, 2 Gameplay C++, Tech Artist, 3 Env/Prop, Vehicle Artist, Audio, UI, QA, Producer)",
        blocks =
          listOf(
            BlueprintBlock(
              "Phase Timeline",
              "• Months 1–2 (Pre-Production): GDD lock, Chaos truck feel prototype, PCG road spline tests, asset bible.\n" +
                "• Months 3–5 (Vertical Slice): 20 km Mumbai–Pune route, 1 truck, 1 cargo, Summer/Monsoon/Winter transitions, 2 dhabas, traffic AI v1.\n" +
                "• Months 6–8 (Alpha): Full Maharashtra pack (Nashik, Kolhapur, Nagpur), 5 truck classes, career/EMI, RTO & FASTag.\n" +
                "• Months 9–10 (Beta): Android Low/Med/High tuning, Hindi/Marathi/English VO, steering wheel SDKs, convoy netcode (2–8p).\n" +
                "• Months 11–12 (Polish & Launch): Optimization to 60fps@1080p, store certification, DLC cosmetics & Steam/Play release.",
            ),
            BlueprintBlock(
              "Estimated Budget (INR)",
              "• Core Engineering & Art Salaries (12 months): ₹2.80 Cr\n" +
                "• Photogrammetry Scans, Audio/VO & Music Licensing: ₹0.45 Cr\n" +
                "• Hardware, Dev Kits, QA Lab & Cloud CI: ₹0.30 Cr\n" +
                "• Marketing, Trailers & Playtest Events: ₹0.50 Cr\n" +
                "• Contingency (12%): ₹0.49 Cr\n" +
                "TOTAL ESTIMATED BUDGET: ~₹4.54 Crore (~$540K USD)",
            ),
          ),
      ),
      BlueprintSection(
        id = "slice",
        tabLabel = "4. Slice",
        title = "20 km Vertical Slice Spec",
        subtitle = "Mumbai (Kalamboli) -> Pune (Wakad) • Playable right in this app!",
        blocks =
          listOf(
            BlueprintBlock(
              "Route Milestones",
              "• KM 0.0: Kalamboli Freight Hub (Launch bay & signage)\n" +
                "• KM 4.0: Panvel FASTag Toll Plaza (Automated boom gate + fee)\n" +
                "• KM 8.0: Khalapur Highway Dhaba (Chai, Dal Tadka, charpai rest)\n" +
                "• KM 11.2: Khandala Ghat & Tunnel (Hairpin curves, steep grade, brake fade & landslide warning)\n" +
                "• KM 14.8: Lonavala Dhaba Stop (Coolant top-up & puncture fix)\n" +
                "• KM 16.3: RTO Weighbridge Check (Permit & speeding e-challan)\n" +
                "• KM 20.0: Pune Wakad Depot (Delivery scoring & payouts)",
            ),
          ),
      ),
      BlueprintSection(
        id = "code",
        tabLabel = "5. C++ Code",
        title = "UE5 C++ & Blueprint Starter Code",
        subtitle = "Production-oriented stubs for Vehicle, Weather, Traffic, Jobs & Save",
        blocks =
          listOf(
            BlueprintBlock(
              "Chaos Truck Controller & Brake Fade",
              "void AIndiaTruckPawn::Tick(float DeltaTime) {\n" +
                "  Super::Tick(DeltaTime);\n" +
                "  const float GradeRad = GetSlopeRadians();\n" +
                "  const float MassKg = BaseMassKg + CargoWeightTons * 1000.f;\n" +
                "  const bool bBraking = BrakeInput > 0.1f && GetForwardSpeed() > 5.f;\n" +
                "  if (bBraking && GradeRad < -0.04f) {\n" +
                "    BrakeHeat = FMath::Clamp(BrakeHeat + DeltaTime * 14.f, 0.f, 100.f);\n" +
                "  } else {\n" +
                "    BrakeHeat = FMath::Clamp(BrakeHeat - DeltaTime * 6.f, 0.f, 100.f);\n" +
                "  }\n" +
                "  const float FadeMul = FMath::GetMappedRangeValueClamped(\n" +
                "      FVector2D(60.f, 100.f), FVector2D(1.f, 0.35f), BrakeHeat);\n" +
                "  VehicleMovement->SetBrakeInput(BrakeInput * FadeMul);\n" +
                "  VehicleMovement->SetMass(MassKg);\n" +
                "}",
              isCode = true,
            ),
            BlueprintBlock(
              "Dynamic Weather Manager (MPC + Niagara)",
              "void AWeatherManager::UpdateSeasonBlend(float DeltaTime) {\n" +
                "  CurrentWetness = FMath::FInterpTo(CurrentWetness, TargetWetness, DeltaTime, 0.25f);\n" +
                "  CurrentFog = FMath::FInterpTo(CurrentFog, TargetFog, DeltaTime, 0.18f);\n" +
                "  if (SeasonMPC) {\n" +
                "    UKismetMaterialLibrary::SetScalarParameterValue(\n" +
                "        this, SeasonMPC, TEXT(\"RoadWetness\"), CurrentWetness);\n" +
                "    UKismetMaterialLibrary::SetScalarParameterValue(\n" +
                "        this, SeasonMPC, TEXT(\"HeatHaze\"), TargetHeatHaze);\n" +
                "  }\n" +
                "  SunLight->SetActorRotation(FRotator(TimeOfDayHour * 15.f - 90.f, -35.f, 0.f));\n" +
                "}",
              isCode = true,
            ),
            BlueprintBlock(
              "Traffic AI Horn Reaction & Save System",
              "UCLASS()\n" +
                "class UIndiaTruckSaveGame : public USaveGame {\n" +
                "  GENERATED_BODY()\n" +
                "public:\n" +
                "  UPROPERTY() int64 CashINR = 125000;\n" +
                "  UPROPERTY() FString ActiveTruckId = TEXT(\"bv_shakti_6w\");\n" +
                "  UPROPERTY() float OdometerKm = 0.f;\n" +
                "  UPROPERTY() TArray<FString> OwnedTrucks;\n" +
                "};\n" +
                "// OnHornPressed(): SphereOverlap(1800.f) -> Cow/Auto AI shifts to shoulder.",
              isCode = true,
            ),
          ),
      ),
      BlueprintSection(
        id = "assets",
        tabLabel = "6. Assets",
        title = "Asset Pipeline & Sources",
        subtitle = "3D Models, Materials, Audio & Foliage Sourcing",
        blocks =
          listOf(
            BlueprintBlock(
              "3D Models & Megascans",
              "• Terrain / Rocks / Wet Asphalt: Quixel Megascans (Fab) blended with custom laterite mud & pothole decals.\n" +
                "• Indian Vehicles (Custom Blender/Substance): 5 fictional trucks, MSRTC-inspired bus, auto-rickshaw, tractor, bullock cart.\n" +
                "• Roadside Kit (Custom + Fab): Charpais, brass tea stall, toll boom gantry, KM stones, Hindi/Marathi sign templates.\n" +
                "• Foliage (SpeedTree / Custom): Neem, Banyan, Mango, Coconut palms, sugarcane clusters.",
            ),
            BlueprintBlock(
              "Audio & Localization",
              "• Diesel turbo recordings (idle, load climb, retarder exhaust, air brake hiss).\n" +
                "• Dual-tone musical air horns & Indian street ambience beds (monsoon tin-roof rain, dhaba clatter, distant temple bells).\n" +
                "• Original commissioned Bollywood-retro & folk instrumentals to stay 100% copyright clean.",
            ),
          ),
      ),
      BlueprintSection(
        id = "opt",
        tabLabel = "7. Perf",
        title = "PC & Android Optimization",
        subtitle = "60 FPS @ 1080p Mid-Range PC • Scalable Mobile Presets",
        blocks =
          listOf(
            BlueprintBlock(
              "PC Targets",
              "• Nanite for rocky ghat cliffs & modular buildings; HLODs for distant Sahyadri valleys.\n" +
                "• Hardware Lumen optional (Software Lumen default + TSR upscaling); cap dynamic headlights to 6 nearest traffic pawns.",
            ),
            BlueprintBlock(
              "Android Presets",
              "• LOW: 30/45 FPS, 70% render scale, baked lighting, simplified rain streaks, 36 pooled particles.\n" +
                "• MEDIUM: 60 FPS target, 85% scale, dynamic wet sheen tint, 75 particles, medium traffic density.\n" +
                "• HIGH: 60 FPS flagship, 100% scale, full reflections, fog banks, festival lanterns, 130 particles.",
            ),
          ),
      ),
      BlueprintSection(
        id = "legal",
        tabLabel = "8. Legal",
        title = "IP, Licensing & Launch Readiness",
        subtitle = "Trademark Safety, Music Rights & Fair Monetization",
        blocks =
          listOf(
            BlueprintBlock(
              "Trademark & Branding Hygiene",
              "• Zero real OEM badges: fictional brands only (BharatVahan, Deccan Motors, Sahyadri Heavy, Kisan Torque, Vajra Hauler).\n" +
                "• Stylized regional transport liveries without copying copyrighted corporate logos or commercial film songs.\n" +
                "• Original dhaba/highway signage with culturally respectful depictions of festivals and roadside shrines.",
            ),
            BlueprintBlock(
              "Fair Monetization",
              "• Premium base game + optional cosmetic DLC (Rajasthani/Punjab/South India truck art packs, cabin idols, horn packs).\n" +
                "• Zero pay-to-win fuel timers or forced ads. Strictly complies with Google Play & Steam guidelines.",
            ),
          ),
      ),
    )
}
