package com.example.model

import java.util.Locale

enum class AppLanguage(
  val code: String,
  val badge: String,
  val displayName: String,
) {
  EN("en", "EN", "English"),
  TR("tr", "TR", "Türkçe"),
  ES("es", "ES", "Español"),
  DE("de", "DE", "Deutsch"),
  FR("fr", "FR", "Français"),
  IT("it", "IT", "Italiano"),
  PT("pt", "PT", "Português"),
  RU("ru", "RU", "Русский"),
  AR("ar", "AR", "العربية"),
  HI("hi", "HI", "हिन्दी"),
  JA("ja", "JA", "日本語"),
  KO("ko", "KO", "한국어"),
  ZH("zh", "ZH", "中文"),
  ID("id", "ID", "Bahasa Indonesia"),
  ;

  fun toLocale(): Locale = Locale(code)

  companion object {
    fun fromCode(code: String?): AppLanguage =
      values().firstOrNull { it.code.equals(code, ignoreCase = true) } ?: EN
  }
}

enum class FeatureCategory(val labelEn: String, val labelTr: String) {
  ALL("All", "Tümü"),
  HARDWARE("Hardware", "Donanım"),
  SENSORS("Sensors", "Sensörler"),
  CONNECTIVITY("Connectivity", "Bağlantı"),
  MEDIA("Media & Graphics", "Medya ve Grafik"),
}

data class CpuInfo(
  val coreCount: Int,
  val primaryAbi: String,
  val supportedAbis: String,
  val hardwareName: String,
  val board: String,
)

data class MemorySpecs(
  val totalRamMb: Long,
  val availableRamMb: Long,
  val usedRamMb: Long,
  val memoryClassMb: Int,
  val lowMemory: Boolean,
)

data class StorageSpecs(
  val totalGb: Double,
  val freeGb: Double,
  val usedGb: Double,
)

data class DisplaySpecs(
  val widthPx: Int,
  val heightPx: Int,
  val densityDpi: Int,
  val refreshRateHz: Float,
  val diagonalInches: Double,
)

data class BatterySpecs(
  val levelPercent: Int,
  val statusLabel: String,
  val healthLabel: String,
  val temperatureC: Float,
  val voltageMv: Int,
  val technology: String,
)

data class DeviceIdentity(
  val manufacturer: String,
  val brand: String,
  val model: String,
  val device: String,
  val product: String,
  val androidVersion: String,
  val apiLevel: Int,
  val buildId: String,
)

data class SystemFeatureItem(
  val name: String,
  val rawFeature: String,
  val category: FeatureCategory,
  val available: Boolean,
)

data class SensorItem(
  val name: String,
  val vendor: String,
  val typeName: String,
  val powerMa: Float,
)

data class DeviceSnapshot(
  val identity: DeviceIdentity,
  val cpu: CpuInfo,
  val memory: MemorySpecs,
  val storage: StorageSpecs,
  val display: DisplaySpecs,
  val battery: BatterySpecs,
  val features: List<SystemFeatureItem>,
  val declaredFeatureCount: Int,
  val sensors: List<SensorItem>,
)

data class CpuBenchmarkResult(
  val primesVerified: Int,
  val singleCoreMs: Long,
  val multiCoreMs: Long,
  val multiCoreMops: Double,
)

data class MemoryBenchmarkResult(
  val bufferMb: Int,
  val writeBandwidthMbps: Double,
  val copyBandwidthMbps: Double,
)

data class StorageBenchmarkResult(
  val fileMb: Int,
  val writeMbps: Double,
  val readMbps: Double,
)

data class BenchmarkSuiteResult(
  val cpu: CpuBenchmarkResult? = null,
  val memory: MemoryBenchmarkResult? = null,
  val storage: StorageBenchmarkResult? = null,
  val isRunning: Boolean = false,
  val activeStepLabel: String = "",
  val completedAtMs: Long = 0L,
)

enum class MarketBrand {
  ALL,
  SAMSUNG,
  APPLE,
  XIAOMI,
  GOOGLE,
  ONEPLUS_OPPO_VIVO,
  HONOR_HUAWEI,
  OTHER_BRANDS,
  ANDROID_4_1,
}

data class PhoneMarketEntry(
  val id: String,
  val brand: MarketBrand,
  val brandDisplay: String,
  val modelName: String,
  val matchTokens: List<String>,
  val releaseYear: Int,
  val releaseMonthEn: String,
  val releaseMonthTr: String,
  val currentLowUsd: Double,
  val currentHighUsd: Double,
  val launchUsd: Double,
  val currentPriceUsd: String,
  val currentPriceTry: String,
  val launchPriceUsd: String,
  val launchPriceTry: String,
  val salesAndAvailabilityEn: String,
  val salesAndAvailabilityTr: String,
  val osSummaryEn: String,
  val osSummaryTr: String,
  val displaySummaryEn: String,
  val displaySummaryTr: String,
  val chipsetSummary: String,
  val memoryStorageSummary: String,
  val cameraSummaryEn: String,
  val cameraSummaryTr: String,
  val batterySummaryEn: String,
  val batterySummaryTr: String,
  val isCurrentlySold: Boolean,
  val supportsAndroid41: Boolean = false,
) {
  fun releaseMonth(lang: AppLanguage): String =
    if (lang == AppLanguage.TR) releaseMonthTr else releaseMonthEn

  fun salesAndAvailability(lang: AppLanguage): String =
    if (lang == AppLanguage.TR) salesAndAvailabilityTr else salesAndAvailabilityEn

  fun osSummary(lang: AppLanguage): String =
    if (lang == AppLanguage.TR) osSummaryTr else osSummaryEn

  fun displaySummary(lang: AppLanguage): String =
    if (lang == AppLanguage.TR) displaySummaryTr else displaySummaryEn

  fun cameraSummary(lang: AppLanguage): String =
    if (lang == AppLanguage.TR) cameraSummaryTr else cameraSummaryEn

  fun batterySummary(lang: AppLanguage): String =
    if (lang == AppLanguage.TR) batterySummaryTr else batterySummaryEn
}

data class WorldCountry(
  val code: String,
  val name: String,
  val currencyCode: String,
  val currencySymbol: String,
  val primaryLanguageCode: String,
  val primaryLanguageName: String,
  val flagText: String,
)

data class WorldLanguage(
  val code: String,
  val displayName: String,
  val nativeName: String,
  val appUiSupported: Boolean,
)

data class WorldCurrency(
  val code: String,
  val displayName: String,
  val symbol: String,
  val unitsPerUsd: Double?,
)
