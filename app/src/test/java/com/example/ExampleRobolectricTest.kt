package com.example

import android.content.ClipboardManager
import android.content.Context
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.example.data.DeviceInspector
import com.example.data.PhoneMarketCatalog
import com.example.data.SystemTestRunner
import com.example.data.WorldDirectory
import com.example.model.AppLanguage
import com.example.model.MarketBrand
import java.util.Locale
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `app name matches DevicePulse`() {
    val context = RuntimeEnvironment.getApplication()
    assertEquals("DevicePulse", context.getString(R.string.app_name))
  }

  @Test
  fun `world directory enumerates all ISO countries languages currencies and FX rates`() {
    val countries = WorldDirectory.getAllCountries(Locale.US)
    val languages = WorldDirectory.getAllLanguages(Locale.US)
    val currencies = WorldDirectory.getAllCurrencies(Locale.US)

    assertTrue(countries.size >= 240)
    assertTrue(languages.size >= 150)
    assertTrue(currencies.size >= 100)
    assertTrue(countries.any { it.code == "TR" && it.currencyCode == "TRY" })
    assertTrue(countries.any { it.code == "DE" && it.currencyCode == "EUR" })
    assertTrue(countries.any { it.code == "JP" && it.currencyCode == "JPY" })

    val usdToTry = WorldDirectory.convert(100.0, "USD", "TRY")
    assertNotNull(usdToTry)
    assertTrue(usdToTry!! > 4000.0)
  }

  @Test
  fun `phone market catalog formats Galaxy A36 5G in TRY USD EUR and JPY`() {
    val a36 = PhoneMarketCatalog.findMatchingDevice("Samsung", "SM-A366B", "a36")
    assertNotNull(a36)
    assertEquals(2025, a36!!.releaseYear)

    val tryDual = PhoneMarketCatalog.formatCurrentPriceFor(a36, "TRY", true, AppLanguage.TR)
    assertTrue(tryDual.contains("TL"))
    assertTrue(tryDual.contains("$"))

    val eurPrice = PhoneMarketCatalog.formatCurrentPriceFor(a36, "EUR", false, AppLanguage.DE)
    assertTrue(eurPrice.contains("€") || eurPrice.contains("EUR"))

    val classics = PhoneMarketCatalog.filter(MarketBrand.ANDROID_4_1, "")
    assertTrue(classics.any { it.id == "galaxy_s3_jellybean" })
    assertTrue(classics.any { it.id == "galaxy_note_2_jellybean" })
    assertTrue(PhoneMarketCatalog.entries.size >= 24)
    assertTrue(PhoneMarketCatalog.filter(MarketBrand.XIAOMI, "").isNotEmpty())
    assertTrue(PhoneMarketCatalog.filter(MarketBrand.APPLE, "").size >= 4)
    assertTrue(PhoneMarketCatalog.filter(MarketBrand.HONOR_HUAWEI, "").isNotEmpty())
    assertTrue(PhoneMarketCatalog.filter(MarketBrand.ONEPLUS_OPPO_VIVO, "").isNotEmpty())
  }

  @Test
  fun `device inspector and system benchmarks execute cleanly`() {
    val context = RuntimeEnvironment.getApplication()
    val inspector = DeviceInspector(context)
    val snapshot = inspector.captureSnapshot()
    assertTrue(snapshot.cpu.coreCount >= 1)
    assertTrue(snapshot.memory.totalRamMb > 0L)
    assertTrue(snapshot.features.isNotEmpty())

    val runner = SystemTestRunner(context)
    runBlocking {
      val cpu = runner.runCpuBenchmark()
      assertTrue(cpu.primesVerified > 0)
      assertTrue(cpu.multiCoreMops > 0.0)

      val mem = runner.runMemoryBenchmark(snapshot.memory.memoryClassMb)
      assertTrue(mem.writeBandwidthMbps > 0.0)
      assertTrue(mem.copyBandwidthMbps > 0.0)

      val disk = runner.runStorageBenchmark()
      assertTrue(disk.writeMbps > 0.0)
      assertTrue(disk.readMbps > 0.0)
    }
  }

  @Test
  @Config(sdk = [23])
  fun `main activity launches and navigates all five tabs on legacy SDK`() {
    verifyMainActivityJourney()
  }

  @Test
  @Config(sdk = [36])
  fun `main activity launches and navigates all five tabs on modern Android`() {
    verifyMainActivityJourney()
  }

  private fun verifyMainActivityJourney() {
    val controller = Robolectric.buildActivity(MainActivity::class.java).create().start().resume()
    val activity = controller.get()

    val tvTitle = activity.findViewById<TextView>(R.id.tv_app_title)
    assertEquals("DevicePulse", tvTitle.text.toString())

    assertEquals(View.VISIBLE, activity.findViewById<ScrollView>(R.id.scroll_my_phone).visibility)
    assertTrue(activity.findViewById<LinearLayout>(R.id.ll_my_phone_rows).childCount >= 5)

    activity.findViewById<View>(R.id.btn_copy_my_phone).performClick()
    val feedback = activity.findViewById<TextView>(R.id.tv_my_phone_action_feedback)
    assertEquals(View.VISIBLE, feedback.visibility)
    val cm = activity.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clipText = cm.primaryClip?.getItemAt(0)?.text?.toString() ?: ""
    assertTrue(clipText.contains("Android"))

    activity.findViewById<View>(R.id.nav_specs).performClick()
    assertEquals(View.VISIBLE, activity.findViewById<ScrollView>(R.id.scroll_specs).visibility)
    assertTrue(activity.findViewById<LinearLayout>(R.id.ll_feature_list).childCount > 0)

    activity.findViewById<View>(R.id.nav_tests).performClick()
    assertEquals(View.VISIBLE, activity.findViewById<ScrollView>(R.id.scroll_tests).visibility)

    activity.findViewById<View>(R.id.nav_market).performClick()
    assertEquals(View.VISIBLE, activity.findViewById<ScrollView>(R.id.scroll_market).visibility)
    assertTrue(activity.findViewById<LinearLayout>(R.id.ll_currency_chips).childCount >= 5)
    assertTrue(activity.findViewById<LinearLayout>(R.id.ll_market_list).childCount > 0)

    activity.findViewById<View>(R.id.nav_world).performClick()
    assertEquals(View.VISIBLE, activity.findViewById<ScrollView>(R.id.scroll_world).visibility)
    assertTrue(activity.findViewById<LinearLayout>(R.id.ll_world_list).childCount > 10)
    assertTrue(activity.findViewById<TextView>(R.id.tv_fx_result).text.isNotEmpty())

    activity.findViewById<View>(R.id.nav_my_phone).performClick()
    assertEquals(View.VISIBLE, activity.findViewById<ScrollView>(R.id.scroll_my_phone).visibility)

    activity.findViewById<View>(R.id.btn_toggle_theme).performClick()
    controller.pause().stop().destroy()
  }
}
