package com.example.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorManager
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.util.DisplayMetrics
import android.view.WindowManager
import com.example.model.BatterySpecs
import com.example.model.CpuInfo
import com.example.model.DeviceIdentity
import com.example.model.DeviceSnapshot
import com.example.model.DisplaySpecs
import com.example.model.FeatureCategory
import com.example.model.MemorySpecs
import com.example.model.SensorItem
import com.example.model.StorageSpecs
import com.example.model.SystemFeatureItem
import java.util.Locale
import kotlin.math.hypot

class DeviceInspector(private val context: Context) {

  fun captureSnapshot(): DeviceSnapshot {
    val identity = readIdentity()
    val cpu = readCpuInfo()
    val memory = readMemorySpecs()
    val storage = readStorageSpecs()
    val display = readDisplaySpecs()
    val battery = readBatterySpecs()
    val (features, declaredCount) = readSystemFeatures()
    val sensors = readSensors()
    return DeviceSnapshot(
      identity = identity,
      cpu = cpu,
      memory = memory,
      storage = storage,
      display = display,
      battery = battery,
      features = features,
      declaredFeatureCount = declaredCount,
      sensors = sensors,
    )
  }

  private fun readIdentity(): DeviceIdentity {
    return DeviceIdentity(
      manufacturer = Build.MANUFACTURER.ifBlank { "Unknown" },
      brand = Build.BRAND.ifBlank { "Unknown" },
      model = Build.MODEL.ifBlank { "Android Device" },
      device = Build.DEVICE.ifBlank { "Unknown" },
      product = Build.PRODUCT.ifBlank { "Unknown" },
      androidVersion = Build.VERSION.RELEASE.ifBlank { "Unknown" },
      apiLevel = Build.VERSION.SDK_INT,
      buildId = Build.DISPLAY.ifBlank { Build.ID },
    )
  }

  private fun readCpuInfo(): CpuInfo {
    val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
    val abis =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
        Build.SUPPORTED_ABIS.joinToString(", ")
      } else {
        @Suppress("DEPRECATION")
        listOfNotNull(Build.CPU_ABI, Build.CPU_ABI2)
          .filter { it.isNotBlank() && it != "unknown" }
          .joinToString(", ")
      }
    val primaryAbi =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
        Build.SUPPORTED_ABIS.firstOrNull() ?: "Unknown"
      } else {
        @Suppress("DEPRECATION")
        Build.CPU_ABI ?: "Unknown"
      }

    return CpuInfo(
      coreCount = cores,
      primaryAbi = primaryAbi,
      supportedAbis = abis.ifBlank { primaryAbi },
      hardwareName = Build.HARDWARE.ifBlank { "Unknown" },
      board = Build.BOARD.ifBlank { "Unknown" },
    )
  }

  private fun readMemorySpecs(): MemorySpecs {
    val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
    val memInfo = ActivityManager.MemoryInfo()
    am?.getMemoryInfo(memInfo)

    // ActivityManager.MemoryInfo.totalMem is available since API 16 (Android 4.1)
    val totalMb = (memInfo.totalMem / (1024L * 1024L)).coerceAtLeast(1L)
    val availMb = (memInfo.availMem / (1024L * 1024L)).coerceAtLeast(0L)
    val usedMb = (totalMb - availMb).coerceAtLeast(0L)
    val memClass = am?.memoryClass ?: 64

    return MemorySpecs(
      totalRamMb = totalMb,
      availableRamMb = availMb,
      usedRamMb = usedMb,
      memoryClassMb = memClass,
      lowMemory = memInfo.lowMemory,
    )
  }

  private fun readStorageSpecs(): StorageSpecs {
    return try {
      val stat = StatFs(Environment.getDataDirectory().path)
      val blockSize: Long
      val totalBlocks: Long
      val availBlocks: Long
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
        blockSize = stat.blockSizeLong
        totalBlocks = stat.blockCountLong
        availBlocks = stat.availableBlocksLong
      } else {
        @Suppress("DEPRECATION")
        blockSize = stat.blockSize.toLong()
        @Suppress("DEPRECATION")
        totalBlocks = stat.blockCount.toLong()
        @Suppress("DEPRECATION")
        availBlocks = stat.availableBlocks.toLong()
      }
      val bytesPerGb = 1024.0 * 1024.0 * 1024.0
      val totalGb = (totalBlocks * blockSize) / bytesPerGb
      val freeGb = (availBlocks * blockSize) / bytesPerGb
      StorageSpecs(
        totalGb = totalGb,
        freeGb = freeGb,
        usedGb = (totalGb - freeGb).coerceAtLeast(0.0),
      )
    } catch (_: Exception) {
      StorageSpecs(0.0, 0.0, 0.0)
    }
  }

  @Suppress("DEPRECATION")
  private fun readDisplaySpecs(): DisplaySpecs {
    val wm = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
    val display = wm?.defaultDisplay
    val metrics = DisplayMetrics()
    if (display != null) {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
        display.getRealMetrics(metrics)
      } else {
        display.getMetrics(metrics)
      }
    } else {
      metrics.setTo(context.resources.displayMetrics)
    }

    val widthPx = metrics.widthPixels.coerceAtLeast(1)
    val heightPx = metrics.heightPixels.coerceAtLeast(1)
    val xdpi = if (metrics.xdpi > 0f) metrics.xdpi else 160f
    val ydpi = if (metrics.ydpi > 0f) metrics.ydpi else 160f
    val diag = hypot((widthPx / xdpi).toDouble(), (heightPx / ydpi).toDouble())
    val refresh = display?.refreshRate ?: 60f

    return DisplaySpecs(
      widthPx = widthPx,
      heightPx = heightPx,
      densityDpi = metrics.densityDpi,
      refreshRateHz = refresh,
      diagonalInches = diag,
    )
  }

  private fun readBatterySpecs(): BatterySpecs {
    val intent: Intent? =
      try {
        context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
      } catch (_: Exception) {
        null
      }
    val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
    val pct = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt() else 100
    val statusCode = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
    val statusLabel =
      when (statusCode) {
        BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
        BatteryManager.BATTERY_STATUS_FULL -> "Full"
        BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
        BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Not Charging"
        else -> "Unknown"
      }
    val healthCode = intent?.getIntExtra(BatteryManager.EXTRA_HEALTH, -1) ?: -1
    val healthLabel =
      when (healthCode) {
        BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
        BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
        BatteryManager.BATTERY_HEALTH_DEAD -> "Dead"
        BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
        else -> "Good"
      }
    val tempTenths = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 250) ?: 250
    val voltageMv = intent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 3800) ?: 3800
    val tech = intent?.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY)?.ifBlank { "Li-ion" } ?: "Li-ion"

    return BatterySpecs(
      levelPercent = pct.coerceIn(0, 100),
      statusLabel = statusLabel,
      healthLabel = healthLabel,
      temperatureC = tempTenths / 10f,
      voltageMv = voltageMv,
      technology = tech,
    )
  }

  private fun readSystemFeatures(): Pair<List<SystemFeatureItem>, Int> {
    val pm = context.packageManager
    val declared =
      try {
        pm.systemAvailableFeatures.mapNotNull { it.name }.toSet()
      } catch (_: Exception) {
        emptySet()
      }

    val curated =
      listOf(
        Triple("Rear / Primary Camera", PackageManager.FEATURE_CAMERA, FeatureCategory.HARDWARE),
        Triple("Front Camera", PackageManager.FEATURE_CAMERA_FRONT, FeatureCategory.HARDWARE),
        Triple("Camera Autofocus", PackageManager.FEATURE_CAMERA_AUTOFOCUS, FeatureCategory.HARDWARE),
        Triple("Camera Flash", PackageManager.FEATURE_CAMERA_FLASH, FeatureCategory.HARDWARE),
        Triple("Touchscreen", PackageManager.FEATURE_TOUCHSCREEN, FeatureCategory.HARDWARE),
        Triple("Multitouch", PackageManager.FEATURE_TOUCHSCREEN_MULTITOUCH, FeatureCategory.HARDWARE),
        Triple("Microphone", PackageManager.FEATURE_MICROPHONE, FeatureCategory.HARDWARE),
        Triple("USB Host", PackageManager.FEATURE_USB_HOST, FeatureCategory.HARDWARE),
        Triple("USB Accessory", PackageManager.FEATURE_USB_ACCESSORY, FeatureCategory.HARDWARE),
        Triple("Wi-Fi", PackageManager.FEATURE_WIFI, FeatureCategory.CONNECTIVITY),
        Triple("Wi-Fi Direct", PackageManager.FEATURE_WIFI_DIRECT, FeatureCategory.CONNECTIVITY),
        Triple("Bluetooth", PackageManager.FEATURE_BLUETOOTH, FeatureCategory.CONNECTIVITY),
        Triple("Cellular Telephony", PackageManager.FEATURE_TELEPHONY, FeatureCategory.CONNECTIVITY),
        Triple("GPS Location", PackageManager.FEATURE_LOCATION_GPS, FeatureCategory.CONNECTIVITY),
        Triple("Network Location", PackageManager.FEATURE_LOCATION_NETWORK, FeatureCategory.CONNECTIVITY),
        Triple("NFC", PackageManager.FEATURE_NFC, FeatureCategory.CONNECTIVITY),
        Triple("Accelerometer", PackageManager.FEATURE_SENSOR_ACCELEROMETER, FeatureCategory.SENSORS),
        Triple("Gyroscope", PackageManager.FEATURE_SENSOR_GYROSCOPE, FeatureCategory.SENSORS),
        Triple("Compass (Magnetometer)", PackageManager.FEATURE_SENSOR_COMPASS, FeatureCategory.SENSORS),
        Triple("Ambient Light Sensor", PackageManager.FEATURE_SENSOR_LIGHT, FeatureCategory.SENSORS),
        Triple("Proximity Sensor", PackageManager.FEATURE_SENSOR_PROXIMITY, FeatureCategory.SENSORS),
        Triple("Barometer", PackageManager.FEATURE_SENSOR_BAROMETER, FeatureCategory.SENSORS),
        Triple("Low Latency Audio", PackageManager.FEATURE_AUDIO_LOW_LATENCY, FeatureCategory.MEDIA),
        Triple("Live Wallpapers", PackageManager.FEATURE_LIVE_WALLPAPER, FeatureCategory.MEDIA),
      )

    val mapped =
      curated.map { (label, raw, cat) ->
        SystemFeatureItem(
          name = label,
          rawFeature = raw,
          category = cat,
          available =
            try {
              pm.hasSystemFeature(raw)
            } catch (_: Exception) {
              false
            },
        )
      }.toMutableList()

    val curatedRaw = curated.map { it.second }.toSet()
    declared
      .filter { it !in curatedRaw }
      .sorted()
      .forEach { extra ->
        val friendly =
          extra
            .removePrefix("android.hardware.")
            .removePrefix("android.software.")
            .replace('.', ' ')
            .replace('_', ' ')
            .replaceFirstChar { ch -> ch.titlecase(Locale.US) }
        val cat =
          when {
            extra.contains("sensor") -> FeatureCategory.SENSORS
            extra.contains("wifi") || extra.contains("bluetooth") || extra.contains("nfc") ||
              extra.contains("telephony") || extra.contains("location") -> FeatureCategory.CONNECTIVITY
            extra.contains("audio") || extra.contains("camera") || extra.contains("vulkan") ||
              extra.contains("opengles") -> FeatureCategory.MEDIA
            else -> FeatureCategory.HARDWARE
          }
        mapped.add(SystemFeatureItem(friendly, extra, cat, available = true))
      }

    return mapped to declared.size
  }

  private fun readSensors(): List<SensorItem> {
    val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager ?: return emptyList()
    return sm.getSensorList(Sensor.TYPE_ALL).map { s ->
      SensorItem(
        name = s.name.ifBlank { "Sensor #${s.type}" },
        vendor = s.vendor.ifBlank { "Generic" },
        typeName = sensorTypeLabel(s.type),
        powerMa = s.power,
      )
    }
  }

  private fun sensorTypeLabel(type: Int): String =
    when (type) {
      Sensor.TYPE_ACCELEROMETER -> "Accelerometer"
      Sensor.TYPE_MAGNETIC_FIELD -> "Magnetometer"
      Sensor.TYPE_GYROSCOPE -> "Gyroscope"
      Sensor.TYPE_LIGHT -> "Ambient Light"
      Sensor.TYPE_PRESSURE -> "Barometer"
      Sensor.TYPE_PROXIMITY -> "Proximity"
      Sensor.TYPE_GRAVITY -> "Gravity"
      Sensor.TYPE_LINEAR_ACCELERATION -> "Linear Accel"
      Sensor.TYPE_ROTATION_VECTOR -> "Rotation Vector"
      else -> "Type $type"
    }
}
