package com.example.ui.drive

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import com.example.game.RoadProfile
import com.example.model.CabinDecorations
import com.example.model.DriveTelemetry
import com.example.model.Festival
import com.example.model.GraphicsPreset
import com.example.model.Season
import com.example.model.TrafficEntity
import com.example.model.TrafficKind
import com.example.model.TruckArtTheme
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HighwayCanvas(
  drive: DriveTelemetry,
  decor: CabinDecorations,
  graphics: GraphicsPreset,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier.fillMaxSize()) {
    val w = size.width
    val h = size.height
    val shakeY = drive.potholeShake * h * 0.008f
    val horizonY = (h * (0.43f - drive.roadGradePct * 0.008f) + shakeY).coerceIn(h * 0.31f, h * 0.56f)

    // 1. Sky Gradient (Day/Night + Weather)
    val skyTop = computeSkyTop(drive.timeOfDayHour, drive.wetness, drive.fogDensity)
    val skyBottom = computeSkyBottom(drive.timeOfDayHour, drive.wetness, drive.fogDensity, drive.activeSeason)
    drawRect(
      brush = Brush.verticalGradient(listOf(skyTop, skyBottom), startY = 0f, endY = horizonY + h * 0.06f),
      size = Size(w, horizonY + h * 0.08f),
    )

    // Lightning flash in Monsoon
    if (drive.lightningFlash > 0.02f) {
      drawRect(Color.White.copy(alpha = drive.lightningFlash * 0.38f), size = Size(w, horizonY))
    }

    // 2. Stars / Sun / Moon
    val isNight = drive.timeOfDayHour < 5.8f || drive.timeOfDayHour > 19.3f
    if (isNight && drive.wetness < 0.7f) {
      drawStars(w, horizonY, drive.roadScroll, graphics.maxParticles)
    } else if (drive.wetness < 0.75f && drive.fogDensity < 0.75f) {
      drawSunOrMoon(w, horizonY, drive.timeOfDayHour, drive.activeSeason, drive.heatHaze)
    }

    // 3. Soft Volumetric-style Clouds
    drawClouds(w, horizonY, drive.roadScroll, drive.wetness, isNight)

    // 4. Diwali Sky Lanterns / Fireworks
    if (drive.activeFestival == Festival.DIWALI) {
      drawDiwaliAtmosphere(w, horizonY, drive.elapsedSec)
    }

    // 5. Layered Sahyadri / Western Ghats Mountains
    drawSahyadriHills(w, horizonY, drive.roadCurve, drive.activeSeason, isNight, drive.fogDensity)

    // 6. Terrain ground flanking road
    val terrainNear =
      when (drive.activeSeason) {
        Season.SUMMER -> Color(0xFF7B6339)
        Season.MONSOON -> Color(0xFF1F4E2D)
        Season.WINTER -> Color(0xFF425440)
      }
    val terrainFar = lerp(terrainNear, skyBottom, 0.45f)
    val groundTop = if (isNight) lerp(terrainFar, Color(0xFF0A0F14), 0.72f) else terrainFar
    val groundBot = if (isNight) lerp(terrainNear, Color(0xFF0B1016), 0.75f) else terrainNear
    drawRect(
      brush = Brush.verticalGradient(listOf(groundTop, groundBot), startY = horizonY, endY = h),
      topLeft = Offset(0f, horizonY),
      size = Size(w, h - horizonY),
    )

    // 7. Perspective Curved Road Strips
    val strips = if (graphics == GraphicsPreset.LOW) 24 else if (graphics == GraphicsPreset.MEDIUM) 34 else 42
    val roadBottomHalfW = w * 0.62f
    val roadTopHalfW = w * 0.048f
    val centerOffsetX = -drive.lateralOffset * w * 0.34f
    val scrollPhase = drive.roadScroll
    val isWet = drive.wetness > 0.25f

    for (i in 0 until strips) {
      val t0 = i.toFloat() / strips
      val t1 = (i + 1).toFloat() / strips
      val p0 = t0 * t0 // Perspective foreshortening
      val p1 = t1 * t1

      val y0 = horizonY + (h - horizonY) * p0
      val y1 = horizonY + (h - horizonY) * p1

      val curve0 = drive.roadCurve * (1f - p0) * (1f - p0) * w * 0.36f
      val curve1 = drive.roadCurve * (1f - p1) * (1f - p1) * w * 0.36f

      val cx0 = w * 0.5f + centerOffsetX * p0 + curve0
      val cx1 = w * 0.5f + centerOffsetX * p1 + curve1

      val hw0 = roadTopHalfW + (roadBottomHalfW - roadTopHalfW) * p0
      val hw1 = roadTopHalfW + (roadBottomHalfW - roadTopHalfW) * p1

      val stripeBand = (((1f - t0) * 9f + scrollPhase * 1.4f).toInt() and 1) == 0

      // Shoulder gravel
      val shoulderColor = if (stripeBand) Color(0xFF47423B) else Color(0xFF3A352F)
      drawQuad(
        Offset(cx0 - hw0 * 1.18f, y0),
        Offset(cx0 + hw0 * 1.18f, y0),
        Offset(cx1 + hw1 * 1.18f, y1),
        Offset(cx1 - hw1 * 1.18f, y1),
        if (isNight) lerp(shoulderColor, Color.Black, 0.58f) else shoulderColor,
      )

      // Asphalt surface (glossy slate tint when wet)
      val baseAsphalt = if (stripeBand) Color(0xFF2B313B) else Color(0xFF232831)
      val wetTint = if (isWet) lerp(baseAsphalt, skyBottom, drive.wetness * 0.22f) else baseAsphalt
      val roadColor = if (isNight) lerp(wetTint, Color(0xFF0E1218), 0.50f) else wetTint
      drawQuad(
        Offset(cx0 - hw0, y0),
        Offset(cx0 + hw0, y0),
        Offset(cx1 + hw1, y1),
        Offset(cx1 - hw1, y1),
        roadColor,
      )

      // Wet puddles sheen on High/Med
      if (isWet && graphics != GraphicsPreset.LOW && (i % 5 == 0)) {
        val puddleAlpha = drive.wetness * 0.28f * (0.3f + p1 * 0.7f)
        drawRect(
          color = skyBottom.copy(alpha = puddleAlpha),
          topLeft = Offset(cx1 - hw1 * 0.55f, y0),
          size = Size(hw1 * 0.42f, (y1 - y0).coerceAtLeast(2f)),
        )
      }

      // Edge white-saffron rumble barrier lines
      val edgeColor = if (stripeBand) Color(0xFFE9E2D2) else Color(0xFFD97706)
      val edgeW0 = (hw0 * 0.032f).coerceAtLeast(1.5f)
      val edgeW1 = (hw1 * 0.032f).coerceAtLeast(2f)
      drawQuad(Offset(cx0 - hw0, y0), Offset(cx0 - hw0 + edgeW0, y0), Offset(cx1 - hw1 + edgeW1, y1), Offset(cx1 - hw1, y1), edgeColor)
      drawQuad(Offset(cx0 + hw0 - edgeW0, y0), Offset(cx0 + hw0, y0), Offset(cx1 + hw1, y1), Offset(cx1 + hw1 - edgeW1, y1), edgeColor)

      // Two inner dashed lane lines (3-lane expressway)
      if (stripeBand) {
        for (lane in listOf(-0.33f, 0.33f)) {
          val lx0 = cx0 + hw0 * lane
          val lx1 = cx1 + hw1 * lane
          val lw0 = (hw0 * 0.018f).coerceAtLeast(1f)
          val lw1 = (hw1 * 0.018f).coerceAtLeast(1.5f)
          drawQuad(
            Offset(lx0 - lw0, y0),
            Offset(lx0 + lw0, y0),
            Offset(lx1 + lw1, y1),
            Offset(lx1 - lw1, y1),
            Color.White.copy(alpha = 0.78f),
          )
        }
      }

      // Pothole patches on rough highway stretches
      if (drive.surfaceRoughness > 0.4f && (i % 7 == 2) && t0 > 0.25f) {
        drawOval(
          color = Color(0xFF111419).copy(alpha = 0.65f),
          topLeft = Offset(cx1 + (if ((i and 1) == 0) -0.35f else 0.28f) * hw1, y0),
          size = Size(hw1 * 0.26f, (y1 - y0).coerceAtLeast(3f) * 0.9f),
        )
      }
    }

    // 8. Roadside Trees (Neem / Banyan / Coconut / Sugarcane) + KM stones
    drawRoadsideScenery(w, h, horizonY, centerOffsetX, drive.roadCurve, drive.roadScroll, drive.activeSeason, drive.activeFestival, isNight, graphics)

    // 9. Overhead Green Highway Gantry & Panvel FASTag Toll Plaza
    if (drive.distanceKm in 3.2f..4.2f) {
      drawFastagTollPlaza(w, h, horizonY, centerOffsetX, drive.distanceKm, drive.fastagGateProgress)
    } else if (drive.nextLandmarkDistKm in 0.05f..0.75f) {
      drawOverheadSignGantry(w, h, horizonY, centerOffsetX, drive.nextLandmarkDistKm)
    }

    // 10. Indian Traffic AI (sorted far -> near)
    val sortedTraffic = drive.traffic.sortedByDescending { it.zKm }
    for (entity in sortedTraffic) {
      drawTrafficEntity(w, h, horizonY, centerOffsetX, drive.roadCurve, entity, isNight)
    }

    // 11. Khandala Ghat Tunnel Arch Overlay
    if (RoadProfile.isTunnelAt(drive.distanceKm)) {
      drawTunnelInterior(w, h, horizonY, drive.roadScroll)
    }

    // 12. Dual Warm Headlight Cones (Night / Fog / Tunnel)
    if (drive.headlightsOn && (isNight || drive.fogDensity > 0.4f || RoadProfile.isTunnelAt(drive.distanceKm))) {
      val coneAlpha = if (isNight) 0.24f else 0.12f
      val leftCone = Path().apply {
        moveTo(w * 0.18f, h)
        lineTo(w * 0.42f, horizonY + h * 0.05f)
        lineTo(w * 0.48f, horizonY + h * 0.05f)
        lineTo(w * 0.36f, h)
        close()
      }
      val rightCone = Path().apply {
        moveTo(w * 0.64f, h)
        lineTo(w * 0.52f, horizonY + h * 0.05f)
        lineTo(w * 0.58f, horizonY + h * 0.05f)
        lineTo(w * 0.82f, h)
        close()
      }
      val coneBrush = Brush.verticalGradient(listOf(Color.Transparent, Color(0xFFFFE59D).copy(alpha = coneAlpha)), startY = horizonY, endY = h)
      drawPath(leftCone, coneBrush)
      drawPath(rightCone, coneBrush)
    }

    // 13. Weather Particles (Summer Dust / Monsoon Rain / Holi Colors)
    if (drive.heatHaze > 0.2f) {
      drawSummerHeatHaze(w, horizonY, drive.heatHaze, drive.elapsedSec)
    }
    if (drive.wetness > 0.2f) {
      drawMonsoonRain(w, h, drive.wetness, drive.elapsedSec, graphics.maxParticles)
    }
    if (drive.activeFestival == Festival.HOLI) {
      drawHoliColorBursts(w, h, drive.elapsedSec)
    }

    // 14. Fog / Mist Layer (Winter + Monsoon)
    if (drive.fogDensity > 0.08f) {
      drawRect(
        brush = Brush.verticalGradient(
          listOf(
            Color(0xFFD8E2EA).copy(alpha = drive.fogDensity * 0.45f),
            Color(0xFFBAC9D4).copy(alpha = drive.fogDensity * 0.26f),
            Color.Transparent,
          ),
          startY = 0f,
          endY = h * 0.82f,
        ),
        size = Size(w, h * 0.82f),
      )
    }

    // Winter Frost corners
    if (drive.activeSeason == Season.WINTER && drive.fogDensity > 0.35f) {
      drawCircle(Color(0xFFE0F2FE).copy(alpha = 0.22f), radius = w * 0.22f, center = Offset(0f, 0f))
      drawCircle(Color(0xFFE0F2FE).copy(alpha = 0.22f), radius = w * 0.22f, center = Offset(w, 0f))
    }

    // 15. Animated Twin Windshield Wipers
    drawWipers(w, h, drive.wiperAngle)

    // 16. Indian Truck Cabin Interior Frame, Marigold Garland, Nimbu-Mirchi & Brass Idol
    drawCabinFrameAndArt(w, h, decor, drive.charmSwingAngle, drive.hornActive)

    // 17. Microsleep drooping eyelid effect when driver is fatigued
    if (drive.microsleepIntensity > 0.05f) {
      val lidH = h * 0.46f * drive.microsleepIntensity
      drawRect(
        brush = Brush.verticalGradient(listOf(Color.Black, Color.Black.copy(alpha = 0.85f), Color.Transparent), 0f, lidH * 1.15f),
        size = Size(w, lidH * 1.15f),
      )
      drawRect(
        brush = Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f), Color.Black), h - lidH * 1.15f, h),
        topLeft = Offset(0f, h - lidH * 1.15f),
        size = Size(w, lidH * 1.15f),
      )
    }
  }
}

private fun computeSkyTop(hour: Float, wetness: Float, fog: Float): Color {
  val base =
    when {
      hour < 5.5f || hour > 20.0f -> Color(0xFF0A1026)
      hour < 7.5f -> lerp(Color(0xFF1F2B57), Color(0xFF2B6CB0), (hour - 5.5f) / 2f)
      hour < 16.5f -> Color(0xFF1D62A8)
      hour < 19.2f -> lerp(Color(0xFF2D4C8A), Color(0xFF2B1B42), (hour - 16.5f) / 2.7f)
      else -> Color(0xFF151933)
    }
  val storm = lerp(base, Color(0xFF2A3644), wetness * 0.7f)
  return lerp(storm, Color(0xFF7B8E9B), fog * 0.42f)
}

private fun computeSkyBottom(hour: Float, wetness: Float, fog: Float, season: Season): Color {
  val base =
    when {
      hour < 5.5f || hour > 20.0f -> Color(0xFF1C2440)
      hour < 7.5f -> Color(0xFFF6A55D)
      hour < 16.5f -> if (season == Season.SUMMER) Color(0xFFFDE6B8) else Color(0xFFCDE1F2)
      hour < 19.5f -> Color(0xFFF07B3F)
      else -> Color(0xFF282046)
    }
  val storm = lerp(base, Color(0xFF5D6E7D), wetness * 0.72f)
  return lerp(storm, Color(0xFFC4D1DA), fog * 0.50f)
}

private fun DrawScope.drawStars(w: Float, horizonY: Float, scroll: Float, count: Int) {
  val stars = (count / 3).coerceIn(12, 36)
  for (i in 0 until stars) {
    val sx = ((i * 97f + scroll * 2f) % w)
    val sy = ((i * 43f) % (horizonY * 0.85f))
    val r = if (i % 4 == 0) 2.2f else 1.2f
    drawCircle(Color.White.copy(alpha = 0.7f), radius = r, center = Offset(sx, sy))
  }
}

private fun DrawScope.drawSunOrMoon(w: Float, horizonY: Float, hour: Float, season: Season, heatHaze: Float) {
  val sunProgress = ((hour - 6f) / 13f).coerceIn(0f, 1f)
  val cx = w * (0.18f + sunProgress * 0.64f)
  val cy = horizonY - sin(sunProgress * PI.toFloat()) * horizonY * 0.68f - 10f
  val coreColor = if (season == Season.SUMMER) Color(0xFFFFF4C2) else Color(0xFFFFE5A3)
  val glowColor = if (season == Season.SUMMER) Color(0xFFFF9F1C) else Color(0xFFFBBF24)
  drawCircle(glowColor.copy(alpha = 0.24f + heatHaze * 0.14f), radius = 62f, center = Offset(cx, cy))
  drawCircle(coreColor, radius = 22f, center = Offset(cx, cy))
}

private fun DrawScope.drawClouds(w: Float, horizonY: Float, scroll: Float, wetness: Float, isNight: Boolean) {
  val cloudColor =
    when {
      isNight -> Color(0xFF1F2A3E).copy(alpha = 0.55f)
      wetness > 0.4f -> Color(0xFF3E4C5C).copy(alpha = 0.75f)
      else -> Color.White.copy(alpha = 0.42f)
    }
  for (i in 0..4) {
    val x = ((i * (w * 0.28f) - scroll * 3.5f) % (w + 180f) + (w + 180f)) % (w + 180f) - 90f
    val y = horizonY * (0.24f + (i % 3) * 0.17f)
    drawOval(cloudColor, topLeft = Offset(x, y), size = Size(120f + (i % 2) * 55f, 28f))
    drawOval(cloudColor, topLeft = Offset(x + 26f, y - 14f), size = Size(72f, 26f))
  }
}

private fun DrawScope.drawDiwaliAtmosphere(w: Float, horizonY: Float, timeSec: Float) {
  for (i in 0..6) {
    val lx = ((i * 79f + sin(timeSec + i) * 14f) % w)
    val ly = horizonY - ((timeSec * 14f + i * 28f) % (horizonY * 0.85f))
    drawCircle(Color(0xFFFFB703).copy(alpha = 0.35f), radius = 10f, center = Offset(lx, ly))
    drawCircle(Color(0xFFFFF3B0), radius = 4f, center = Offset(lx, ly))
  }
  val burst = ((timeSec * 0.65f) % 1f)
  val bx = w * (0.25f + (sin(timeSec * 0.3f) * 0.25f + 0.25f))
  val by = horizonY * 0.32f
  for (a in 0..9) {
    val ang = a * (2 * PI.toFloat() / 10f)
    val r = burst * 48f
    drawCircle(
      color = if (a % 2 == 0) Color(0xFFFF9F1C).copy(alpha = 1f - burst) else Color(0xFFF43F5E).copy(alpha = 1f - burst),
      radius = 3.5f,
      center = Offset(bx + cos(ang) * r, by + sin(ang) * r),
    )
  }
}

private fun DrawScope.drawSahyadriHills(
  w: Float,
  horizonY: Float,
  curve: Float,
  season: Season,
  isNight: Boolean,
  fog: Float,
) {
  val farColor =
    when (season) {
      Season.SUMMER -> Color(0xFF9C7850)
      Season.MONSOON -> Color(0xFF285943)
      Season.WINTER -> Color(0xFF4A6373)
    }
  val nearColor =
    when (season) {
      Season.SUMMER -> Color(0xFF6B5334)
      Season.MONSOON -> Color(0xFF1B4530)
      Season.WINTER -> Color(0xFF334952)
    }
  val c1 = lerp(if (isNight) lerp(farColor, Color(0xFF0E1624), 0.72f) else farColor, Color(0xFFB5C6D1), fog * 0.45f)
  val c2 = lerp(if (isNight) lerp(nearColor, Color(0xFF0A121C), 0.72f) else nearColor, Color(0xFF9FB2BF), fog * 0.30f)

  val shift = -curve * w * 0.14f
  val pFar = Path().apply {
    moveTo(-40f, horizonY)
    lineTo(w * 0.12f + shift, horizonY - 56f)
    lineTo(w * 0.28f + shift, horizonY - 34f)
    lineTo(w * 0.48f + shift, horizonY - 82f)
    lineTo(w * 0.68f + shift, horizonY - 40f)
    lineTo(w * 0.85f + shift, horizonY - 72f)
    lineTo(w + 40f, horizonY - 22f)
    lineTo(w + 40f, horizonY)
    close()
  }
  drawPath(pFar, c1)

  val pNear = Path().apply {
    moveTo(-40f, horizonY + 2f)
    lineTo(w * 0.18f + shift * 1.3f, horizonY - 38f)
    lineTo(w * 0.38f + shift * 1.3f, horizonY - 12f)
    lineTo(w * 0.60f + shift * 1.3f, horizonY - 44f)
    lineTo(w * 0.82f + shift * 1.3f, horizonY - 18f)
    lineTo(w + 40f, horizonY - 32f)
    lineTo(w + 40f, horizonY + 2f)
    close()
  }
  drawPath(pNear, c2)
}

private fun DrawScope.drawRoadsideScenery(
  w: Float,
  h: Float,
  horizonY: Float,
  centerOffsetX: Float,
  curve: Float,
  scroll: Float,
  season: Season,
  festival: Festival,
  isNight: Boolean,
  graphics: GraphicsPreset,
) {
  val treeCount = if (graphics == GraphicsPreset.LOW) 6 else 10
  val foliageBase =
    when (season) {
      Season.SUMMER -> Color(0xFF5D6B2A)
      Season.MONSOON -> Color(0xFF15803D)
      Season.WINTER -> Color(0xFF2F5E41)
    }
  val foliageColor = if (isNight) lerp(foliageBase, Color(0xFF0A1410), 0.72f) else foliageBase
  val roadTopHalfW = w * 0.048f
  val roadBottomHalfW = w * 0.62f

  for (i in 0 until treeCount) {
    val t = ((i.toFloat() / treeCount) + (scroll * 0.22f) % 1f) % 1f
    val p = t * t
    val y = horizonY + (h - horizonY) * p
    val cx = w * 0.5f + centerOffsetX * p + curve * (1f - p) * (1f - p) * w * 0.36f
    val hw = roadTopHalfW + (roadBottomHalfW - roadTopHalfW) * p
    val scale = (0.16f + p * 0.95f)

    for (side in listOf(-1f, 1f)) {
      val tx = cx + side * hw * (1.26f + (i % 2) * 0.14f)
      val trunkH = 38f * scale
      val trunkW = 8f * scale
      // Trunk
      drawRect(Color(0xFF4B3621), Offset(tx - trunkW / 2f, y - trunkH), Size(trunkW, trunkH))
      // Crown (mix neem/banyan round + palm silhouette)
      if (i % 3 == 0) {
        for (a in listOf(-0.6f, 0f, 0.6f)) {
          drawOval(
            foliageColor,
            topLeft = Offset(tx + a * 20f * scale - 18f * scale, y - trunkH - 18f * scale),
            size = Size(36f * scale, 18f * scale),
          )
        }
      } else {
        drawCircle(foliageColor, radius = 26f * scale, center = Offset(tx, y - trunkH - 12f * scale))
        if (festival == Festival.GANPATI && i % 2 == 0) {
          drawCircle(Color(0xFFFF9F1C), radius = 4f * scale, center = Offset(tx - 8f * scale, y - trunkH))
          drawCircle(Color(0xFFFDE047), radius = 4f * scale, center = Offset(tx + 8f * scale, y - trunkH))
        }
      }
      // Highway white-yellow KM stone every few steps
      if (side == -1f && i % 3 == 1) {
        val sx = cx - hw * 1.15f
        drawRect(Color(0xFFE9E6DC), Offset(sx - 6f * scale, y - 14f * scale), Size(12f * scale, 14f * scale))
        drawRect(Color(0xFFF59E0B), Offset(sx - 6f * scale, y - 18f * scale), Size(12f * scale, 5f * scale))
      }
    }
  }
}

private fun DrawScope.drawFastagTollPlaza(
  w: Float,
  h: Float,
  horizonY: Float,
  centerOffsetX: Float,
  km: Float,
  gateProgress: Float,
) {
  val z = ((4.12f - km) / 0.92f).coerceIn(0.08f, 1f)
  val p = (1f - z) * (1f - z)
  val y = horizonY + (h - horizonY) * p * 0.85f
  val scale = 0.25f + p * 0.95f
  val cx = w * 0.5f + centerOffsetX * p * 0.85f
  val canopyW = w * 0.72f * scale
  val pillarH = 140f * scale

  // Steel pillars
  drawRect(Color(0xFF475569), Offset(cx - canopyW * 0.48f, y - pillarH), Size(14f * scale, pillarH))
  drawRect(Color(0xFF475569), Offset(cx + canopyW * 0.48f - 14f * scale, y - pillarH), Size(14f * scale, pillarH))
  // Canopy roof
  drawRoundRect(
    Color(0xFF0E7490),
    topLeft = Offset(cx - canopyW * 0.52f, y - pillarH - 22f * scale),
    size = Size(canopyW * 1.04f, 34f * scale),
    cornerRadius = CornerRadius(6f * scale, 6f * scale),
  )
  // Saffron FASTag stripe
  drawRect(Color(0xFFFF9F1C), Offset(cx - canopyW * 0.46f, y - pillarH - 12f * scale), Size(canopyW * 0.92f, 8f * scale))
  // Animated boom barrier lifting
  rotate(degrees = -gateProgress * 76f, pivot = Offset(cx - canopyW * 0.30f, y - 34f * scale)) {
    drawRect(Color(0xFFEF4444), Offset(cx - canopyW * 0.30f, y - 36f * scale), Size(canopyW * 0.58f, 6f * scale))
  }
}

private fun DrawScope.drawOverheadSignGantry(w: Float, h: Float, horizonY: Float, centerOffsetX: Float, distKm: Float) {
  val z = (distKm / 0.75f).coerceIn(0.08f, 1f)
  val p = (1f - z) * (1f - z)
  val y = horizonY + (h - horizonY) * p * 0.80f
  val scale = 0.22f + p * 0.80f
  val cx = w * 0.5f + centerOffsetX * p * 0.8f
  val span = w * 0.62f * scale
  val hPillar = 120f * scale

  drawRect(Color(0xFF64748B), Offset(cx - span / 2f, y - hPillar), Size(8f * scale, hPillar))
  drawRect(Color(0xFF64748B), Offset(cx + span / 2f - 8f * scale, y - hPillar), Size(8f * scale, hPillar))
  // Classic Indian NH Green Signboard
  drawRect(Color(0xFF0E8A55), Offset(cx - span * 0.44f, y - hPillar - 18f * scale), Size(span * 0.88f, 34f * scale))
  drawRect(Color.White, Offset(cx - span * 0.42f, y - hPillar - 15f * scale), Size(span * 0.84f, 28f * scale), style = Stroke(width = 2f * scale))
}

private fun DrawScope.drawTrafficEntity(
  w: Float,
  h: Float,
  horizonY: Float,
  centerOffsetX: Float,
  curve: Float,
  e: TrafficEntity,
  isNight: Boolean,
) {
  val z = e.zKm.coerceIn(0.04f, 1.2f)
  val p = (1f - (z / 1.2f)).coerceIn(0f, 1f)
  val pf = p * p
  val y = horizonY + (h - horizonY) * pf
  val hw = (w * 0.048f) + (w * 0.62f - w * 0.048f) * pf
  val cx = w * 0.5f + centerOffsetX * pf + curve * (1f - pf) * (1f - pf) * w * 0.36f + e.laneOffset * hw
  val scale = (0.14f + pf * 1.15f)
  val vw = 68f * scale * (e.width / 0.25f)
  val vh = when (e.kind) {
    TrafficKind.MSRTC_BUS -> 74f * scale
    TrafficKind.MOTORBIKE -> 42f * scale
    TrafficKind.COW -> 32f * scale
    TrafficKind.AUTO_RICKSHAW, TrafficKind.WRONG_SIDE_AUTO -> 46f * scale
    TrafficKind.TRACTOR -> 52f * scale
    TrafficKind.BARAAT -> 60f * scale
    else -> 40f * scale
  }

  // Contact shadow
  drawOval(Color.Black.copy(alpha = 0.42f), Offset(cx - vw * 0.55f, y - 6f * scale), Size(vw * 1.1f, 12f * scale))

  val bodyColor = Color(e.colorHex)
  when (e.kind) {
    TrafficKind.MSRTC_BUS -> {
      // Classic Red & Cream Lal Pari Bus
      drawRoundRect(Color(0xFFF3EFE6), Offset(cx - vw / 2f, y - vh), Size(vw, vh * 0.92f), CornerRadius(6f * scale, 6f * scale))
      drawRect(bodyColor, Offset(cx - vw / 2f, y - vh * 0.56f), Size(vw, vh * 0.46f))
      drawRect(Color(0xFF1E293B), Offset(cx - vw * 0.42f, y - vh * 0.88f), Size(vw * 0.84f, vh * 0.25f))
      drawCircle(Color(0xFFEF4444), radius = 4.5f * scale, center = Offset(cx - vw * 0.36f, y - vh * 0.22f))
      drawCircle(Color(0xFFEF4444), radius = 4.5f * scale, center = Offset(cx + vw * 0.36f, y - vh * 0.22f))
    }
    TrafficKind.AUTO_RICKSHAW, TrafficKind.WRONG_SIDE_AUTO -> {
      // Iconic Yellow-Green Indian Auto
      drawRoundRect(Color(0xFFFACC15), Offset(cx - vw / 2f, y - vh * 0.95f), Size(vw, vh * 0.42f), CornerRadius(10f * scale, 10f * scale))
      drawRect(bodyColor, Offset(cx - vw / 2f, y - vh * 0.58f), Size(vw, vh * 0.46f))
      drawRect(Color(0xFF1E293B), Offset(cx - vw * 0.36f, y - vh * 0.84f), Size(vw * 0.72f, vh * 0.22f))
      if (e.kind == TrafficKind.WRONG_SIDE_AUTO) {
        drawCircle(Color(0xFFFFF7B2), radius = 6f * scale, center = Offset(cx, y - vh * 0.34f))
      }
    }
    TrafficKind.COW -> {
      // Iconic roadside cow crossing
      drawRoundRect(Color(0xFFF5F0E6), Offset(cx - vw * 0.46f, y - vh * 0.82f), Size(vw * 0.92f, vh * 0.52f), CornerRadius(10f * scale, 10f * scale))
      drawRect(Color(0xFF6B5A45), Offset(cx - vw * 0.38f, y - vh * 0.34f), Size(5f * scale, vh * 0.32f))
      drawRect(Color(0xFF6B5A45), Offset(cx + vw * 0.28f, y - vh * 0.34f), Size(5f * scale, vh * 0.32f))
      drawCircle(Color(0xFFE7DDD0), radius = 9f * scale, center = Offset(cx + vw * 0.40f, y - vh * 0.72f))
    }
    TrafficKind.POLICE_CHECK -> {
      drawRoundRect(Color(0xFF1E3A8A), Offset(cx - vw / 2f, y - vh * 0.75f), Size(vw, vh * 0.65f), CornerRadius(6f * scale, 6f * scale))
      val flashRed = ((e.weavePhase * 6f).toInt() and 1) == 0
      drawCircle(if (flashRed) Color(0xFFEF4444) else Color(0xFF3B82F6), radius = 7f * scale, center = Offset(cx - 8f * scale, y - vh * 0.84f))
      drawCircle(if (flashRed) Color(0xFF3B82F6) else Color(0xFFEF4444), radius = 7f * scale, center = Offset(cx + 8f * scale, y - vh * 0.84f))
    }
    TrafficKind.BARAAT -> {
      // Colorful wedding procession cluster
      for (dx in listOf(-0.35f, 0f, 0.35f)) {
        drawCircle(if (dx == 0f) Color(0xFFFACC15) else Color(0xFFEC4899), radius = 12f * scale, center = Offset(cx + dx * vw, y - vh * 0.62f))
        drawRect(Color(0xFFF97316), Offset(cx + dx * vw - 6f * scale, y - vh * 0.48f), Size(12f * scale, vh * 0.42f))
      }
    }
    else -> {
      // Car / Tractor / Bike
      drawRoundRect(bodyColor, Offset(cx - vw / 2f, y - vh * 0.85f), Size(vw, vh * 0.72f), CornerRadius(6f * scale, 6f * scale))
      drawRect(Color(0xFF1E293B), Offset(cx - vw * 0.36f, y - vh * 0.76f), Size(vw * 0.72f, vh * 0.28f))
      if (isNight || e.kind == TrafficKind.CAR) {
        drawCircle(Color(0xFFEF4444), radius = 3.8f * scale, center = Offset(cx - vw * 0.32f, y - vh * 0.25f))
        drawCircle(Color(0xFFEF4444), radius = 3.8f * scale, center = Offset(cx + vw * 0.32f, y - vh * 0.25f))
      }
    }
  }
}

private fun DrawScope.drawTunnelInterior(w: Float, h: Float, horizonY: Float, scroll: Float) {
  val arch = Path().apply {
    moveTo(0f, 0f)
    lineTo(w, 0f)
    lineTo(w, horizonY + h * 0.08f)
    lineTo(w * 0.86f, horizonY + h * 0.08f)
    cubicTo(w * 0.82f, h * 0.16f, w * 0.18f, h * 0.16f, w * 0.14f, horizonY + h * 0.08f)
    lineTo(0f, horizonY + h * 0.08f)
    close()
  }
  drawPath(arch, Color(0xFF13151A).copy(alpha = 0.88f))
  // Warm sodium ceiling strip lights
  val lightY = h * 0.18f + ((scroll * 14f) % 24f)
  drawCircle(Color(0xFFFFB703).copy(alpha = 0.8f), radius = 6f, center = Offset(w * 0.5f, lightY))
}

private fun DrawScope.drawSummerHeatHaze(w: Float, horizonY: Float, intensity: Float, timeSec: Float) {
  for (i in 0..3) {
    val y = horizonY + i * 7f
    val shift = sin(timeSec * 5f + i) * 14f
    drawLine(
      color = Color(0xFFFFF3C4).copy(alpha = 0.16f * intensity),
      start = Offset(w * 0.12f + shift, y),
      end = Offset(w * 0.88f + shift, y),
      strokeWidth = 3f,
    )
  }
}

private fun DrawScope.drawMonsoonRain(w: Float, h: Float, wetness: Float, timeSec: Float, maxParticles: Int) {
  val drops = (maxParticles * wetness).toInt().coerceIn(0, 120)
  for (i in 0 until drops) {
    val x = ((i * 53f + timeSec * 120f) % (w + 80f)) - 40f
    val y = ((i * 91f + timeSec * 780f) % h)
    drawLine(
      color = Color(0xFFCCE6FF).copy(alpha = 0.36f * wetness),
      start = Offset(x, y),
      end = Offset(x - 10f, y + 26f),
      strokeWidth = 1.6f,
    )
  }
}

private fun DrawScope.drawHoliColorBursts(w: Float, h: Float, timeSec: Float) {
  val palette = listOf(Color(0xFFEC4899), Color(0xFFFACC15), Color(0xFF22C55E), Color(0xFF38BDF8))
  for (i in 0..7) {
    val x = (w * 0.08f) + ((i * 61f + sin(timeSec + i) * 20f) % (w * 0.84f))
    val y = h * (0.35f + (i % 3) * 0.14f)
    drawCircle(palette[i % palette.size].copy(alpha = 0.13f), radius = 26f, center = Offset(x, y))
  }
}

private fun DrawScope.drawWipers(w: Float, h: Float, angleNorm: Float) {
  val deg = angleNorm * 58f
  for (pivotX in listOf(w * 0.28f, w * 0.72f)) {
    rotate(degrees = deg, pivot = Offset(pivotX, h * 0.96f)) {
      drawLine(
        color = Color(0xFF0E1117),
        start = Offset(pivotX, h * 0.96f),
        end = Offset(pivotX, h * 0.56f),
        strokeWidth = 5f,
        cap = StrokeCap.Round,
      )
    }
  }
}

private fun DrawScope.drawCabinFrameAndArt(
  w: Float,
  h: Float,
  decor: CabinDecorations,
  swingAngle: Float,
  hornActive: Boolean,
) {
  val themeColor =
    when (decor.artTheme) {
      TruckArtTheme.MUMBAI_SAFFRON -> Color(0xFFD97706)
      TruckArtTheme.RAJASTHANI_ROYAL -> Color(0xFFBE185D)
      TruckArtTheme.SAHYADRI_GREEN -> Color(0xFF0E8A55)
      TruckArtTheme.NIGHT_CHROME -> Color(0xFF334155)
    }

  // Windshield A-pillars
  drawRect(Color(0xFF0F131A), Offset(0f, 0f), Size(w * 0.045f, h))
  drawRect(Color(0xFF0F131A), Offset(w * 0.955f, 0f), Size(w * 0.045f, h))
  // Painted roof visor strip
  drawRect(themeColor, Offset(0f, 0f), Size(w, h * 0.055f))
  drawLine(Color(0xFFF4C95D), Offset(0f, h * 0.055f), Offset(w, h * 0.055f), strokeWidth = 3f)

  // Marigold garland scalloped along top windshield
  if (decor.hasMarigoldGarland) {
    val count = 16
    for (i in 0..count) {
      val t = i.toFloat() / count
      val x = w * 0.06f + t * w * 0.88f
      val dip = sin((t * 3f % 1f) * PI.toFloat()) * 14f
      val swayX = sin(swingAngle * 2f) * 6f
      drawCircle(
        color = if (i % 2 == 0) Color(0xFFFF9F1C) else Color(0xFFFACC15),
        radius = 8.5f,
        center = Offset(x + swayX, h * 0.062f + dip),
      )
    }
  }

  // Hanging Nimbu-Mirchi (lemon-chilli) charm pendulum!
  if (decor.hasLemonChilli) {
    val pivot = Offset(w * 0.5f, h * 0.05f)
    rotate(degrees = swingAngle * 38f, pivot = pivot) {
      drawLine(Color(0xFFCBD5E1), pivot, Offset(pivot.x, pivot.y + 42f), strokeWidth = 2f)
      // Yellow lemon
      drawCircle(Color(0xFFFDE047), radius = 9f, center = Offset(pivot.x, pivot.y + 42f))
      // Green chillies
      for (dy in listOf(56f, 68f)) {
        drawOval(Color(0xFF22C55E), Offset(pivot.x - 4f, pivot.y + dy), Size(8f, 12f))
      }
      // Small black charcoal bead
      drawCircle(Color(0xFF1E293B), radius = 4f, center = Offset(pivot.x, pivot.y + 84f))
    }
  }

  // Horn soundwave ring feedback
  if (hornActive) {
    drawArc(
      color = Color(0xFFFFBF69).copy(alpha = 0.65f),
      startAngle = 205f,
      sweepAngle = 130f,
      useCenter = false,
      topLeft = Offset(w * 0.30f, h * 0.62f),
      size = Size(w * 0.40f, h * 0.25f),
      style = Stroke(width = 5f),
    )
  }

  // Truck hood top lip & brass dashboard idol silhouette
  drawRoundRect(
    themeColor.copy(alpha = 0.92f),
    topLeft = Offset(w * 0.04f, h * 0.91f),
    size = Size(w * 0.92f, h * 0.14f),
    cornerRadius = CornerRadius(24f, 24f),
  )
  drawRect(Color(0xFF12161F), Offset(0f, h * 0.94f), Size(w, h * 0.08f))

  if (decor.hasDashboardIdol) {
    val ix = w * 0.5f
    val iy = h * 0.935f
    drawCircle(Color(0xFFF4C95D).copy(alpha = 0.25f), radius = 22f, center = Offset(ix, iy - 8f))
    drawCircle(Color(0xFFF4C95D), radius = 9f, center = Offset(ix, iy - 12f))
    drawOval(Color(0xFFD97706), Offset(ix - 13f, iy - 4f), Size(26f, 14f))
  }
}

private fun DrawScope.drawQuad(p1: Offset, p2: Offset, p3: Offset, p4: Offset, color: Color) {
  val path = Path().apply {
    moveTo(p1.x, p1.y)
    lineTo(p2.x, p2.y)
    lineTo(p3.x, p3.y)
    lineTo(p4.x, p4.y)
    close()
  }
  drawPath(path, color)
}
