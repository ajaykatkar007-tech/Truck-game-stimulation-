package com.example.game

import com.example.data.GameCatalog
import com.example.model.HighwayLandmark
import com.example.model.HudLanguage
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * Geometric & environmental profile for the 20 km Mumbai–Pune Expressway vertical slice.
 * Drives road curvature, Ghat elevation grade, potholes, tunnel zones, and GPS prompts.
 */
object RoadProfile {
  fun curveAt(km: Float): Float {
    return when {
      km < 3.5f -> 0.14f * sin(km * 0.9f)
      km in 3.5f..4.6f -> 0f // Straight approach into Panvel FASTag Toll Plaza
      km in 9.5f..14.3f -> {
        // Dramatic Khandala Ghat hairpin curves
        val local = km - 9.5f
        0.78f * sin(local * 1.65f) + 0.25f * sin(local * 3.1f)
      }
      km in 14.4f..15.2f -> 0f // Straight Lonavala Dhaba pull-off
      else -> 0.28f * sin(km * 0.65f)
    }
  }

  /**
   * +ve = uphill climb, -ve = downhill descent (percent grade).
   */
  fun gradePctAt(km: Float): Float {
    return when {
      km in 6.5f..10.2f -> 5.8f * sin(((km - 6.5f) / 3.7f) * PI.toFloat()).coerceAtLeast(0.8f)
      km in 10.6f..14.2f -> -6.8f * sin(((km - 10.6f) / 3.6f) * PI.toFloat()).coerceAtLeast(1.2f)
      km in 17.0f..19.2f -> -2.0f
      else -> 0.6f * sin(km * 0.7f)
    }
  }

  fun isTunnelAt(km: Float): Boolean = km in 10.85f..11.45f || km in 13.05f..13.45f

  fun roughnessAt(km: Float): Float {
    // Broken & potholed highway stretches near Panvel exit & Talegaon bazaar edge
    return when {
      km in 5.2f..6.4f -> 0.65f
      km in 12.1f..12.8f -> 0.55f // Monsoon-worn ghat asphalt
      km in 17.4f..18.6f -> 0.75f // City-edge roadwork
      else -> 0.08f
    }
  }

  fun nearestDhaba(km: Float): HighwayLandmark? {
    val dhabas = GameCatalog.mumbaiPuneLandmarks.filter { abs(it.km - km) <= 0.65f && it.type == com.example.model.LandmarkType.DHABA }
    return dhabas.minByOrNull { abs(it.km - km) }
  }

  fun localizedName(lm: HighwayLandmark, lang: HudLanguage): String =
    when (lang) {
      HudLanguage.EN -> lm.nameEn
      HudLanguage.HI -> lm.nameHi
      HudLanguage.MR -> lm.nameMr
    }

  fun gpsHint(km: Float, gradePct: Float, lang: HudLanguage): String {
    val isGhat = km in 9.5f..14.3f
    return when {
      km in 3.2f..4.3f ->
        when (lang) {
          HudLanguage.EN -> "Slow to 40 km/h • Panvel FASTag Toll ahead"
          HudLanguage.HI -> "गति 40 रखें • आगे पनवेल फास्टैग टोल है"
          HudLanguage.MR -> "वेग 40 ठेवा • पुढे पनवेल फास्टॅग टोल आहे"
        }
      km in 7.2f..8.4f ->
        when (lang) {
          HudLanguage.EN -> "Khalapur Dhaba on left • Rest & Chai available"
          HudLanguage.HI -> "बाएं खालापूर ढाबा है • चाय व आराम करें"
          HudLanguage.MR -> "डावीकडे खालापूर ढाबा • चहा आणि विश्रांती घ्या"
        }
      isGhat && gradePct < -2.0f ->
        when (lang) {
          HudLanguage.EN -> "Steep Ghat Descent • Use Engine Brake!"
          HudLanguage.HI -> "तीखी ढलान • इंजन ब्रेक चालू रखें!"
          HudLanguage.MR -> "तीव्र उतार • इंजिन ब्रेक वापरा!"
        }
      isGhat ->
        when (lang) {
          HudLanguage.EN -> "Khandala Ghat Hairpins • Honk at blind curves"
          HudLanguage.HI -> "खंडाळा घाट मोड़ • हॉर्न बजाएं"
          HudLanguage.MR -> "खंडाळा घाट वळणे • हॉर्न वाजवा"
        }
      km in 14.2f..15.2f ->
        when (lang) {
          HudLanguage.EN -> "Lonavala Dhaba ahead • Cool brakes & check tires"
          HudLanguage.HI -> "आगे लोणावळा ढाबा • ब्रेक ठंडे करें"
          HudLanguage.MR -> "पुढे लोणावळा ढाबा • ब्रेक थंड करा"
        }
      km in 15.6f..16.7f ->
        when (lang) {
          HudLanguage.EN -> "RTO Weighbridge ahead • Keep under 65 km/h"
          HudLanguage.HI -> "आगे आरटीओ चेकपोस्ट • गति 65 से कम रखें"
          HudLanguage.MR -> "पुढे आरटीओ तपासणी • वेग 65 च्या आत ठेवा"
        }
      km >= 18.8f ->
        when (lang) {
          HudLanguage.EN -> "Approaching Pune Wakad Delivery Yard"
          HudLanguage.HI -> "पुणे वाकड डिपो पहुँच रहे हैं"
          HudLanguage.MR -> "पुणे वाकड यार्ड जवळ आले आहे"
        }
      else ->
        when (lang) {
          HudLanguage.EN -> "Continue straight on NH-48 Expressway"
          HudLanguage.HI -> "एनएच-48 एक्सप्रेसवे पर सीधे चलें"
          HudLanguage.MR -> "एनएच-48 महामार्गावर सरळ जा"
        }
    }
  }
}
