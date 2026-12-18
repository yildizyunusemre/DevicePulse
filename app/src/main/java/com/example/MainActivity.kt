package com.example

import android.annotation.SuppressLint
import android.annotation.TargetApi
import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.WindowInsets
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.window.OnBackInvokedCallback
import android.window.OnBackInvokedDispatcher
import com.example.data.DeviceInspector
import com.example.data.PhoneMarketCatalog
import com.example.data.SystemTestRunner
import com.example.data.WorldDirectory
import com.example.model.AppLanguage
import com.example.model.BenchmarkSuiteResult
import com.example.model.DeviceSnapshot
import com.example.model.FeatureCategory
import com.example.model.MarketBrand
import com.example.model.PhoneMarketEntry
import com.example.model.WorldCountry
import com.example.model.WorldCurrency
import com.example.model.WorldLanguage
import com.example.ui.AppStrings
import com.example.ui.ArcGaugeView
import com.example.ui.LunaIconDrawable
import com.example.ui.LunaIconKind
import com.example.ui.LunaPalette
import com.example.ui.LunaPalettes
import com.example.ui.LunaTypefaces
import com.example.ui.WorldPickers
import com.example.ui.dpInt
import com.example.ui.roundedDrawable
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class MainActivity : Activity(), SensorEventListener {

  private enum class Tab {
    MY_PHONE,
    SPECS,
    TESTS,
    MARKET,
    WORLD,
  }

  private enum class WorldMode {
    COUNTRIES,
    LANGUAGES,
    CURRENCIES,
  }

  private val prefsName = "devicepulse_prefs"
  private val keyDarkTheme = "dark_theme"
  private val keyLanguage = "app_language"
  private val keyCurrencyCode = "selected_currency_code"
  private val keyCountryCode = "selected_country_code"

  private val uiScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

  private lateinit var inspector: DeviceInspector
  private lateinit var testRunner: SystemTestRunner
  private lateinit var typefaces: LunaTypefaces

  private var isDarkTheme: Boolean = true
  private var language: AppLanguage = AppLanguage.EN
  private var selectedCurrencyCode: String = "TRY"
  private var selectedCountryCode: String = "TR"
  private var fxFromCode: String = "USD"
  private var fxToCode: String = "TRY"

  private var palette: LunaPalette = LunaPalettes.Night
  private var activeTab: Tab = Tab.MY_PHONE
  private var selectedFeatureCategory: FeatureCategory = FeatureCategory.ALL
  private var featureQuery: String = ""
  private var selectedMarketBrand: MarketBrand = MarketBrand.ALL
  private var marketQuery: String = ""
  private var worldMode: WorldMode = WorldMode.COUNTRIES
  private var worldQuery: String = ""

  private var snapshot: DeviceSnapshot? = null
  private var benchmarkResult = BenchmarkSuiteResult()
  private var suiteJob: Job? = null

  private var cachedCountries: List<WorldCountry> = emptyList()
  private var cachedLanguages: List<WorldLanguage> = emptyList()
  private var cachedCurrencies: List<WorldCurrency> = emptyList()

  private var sensorManager: SensorManager? = null
  private var liveSensorsActive: Boolean = false
  private var accelText: String = "Accel: --"
  private var lightText: String = "Light: --"
  private var magText: String = "Mag: --"
  private var hwFeedbackState: Int = 0

  private var backCallback: Any? = null

  // Views
  private lateinit var rootContainer: LinearLayout
  private lateinit var topHeader: LinearLayout
  private lateinit var bottomNav: LinearLayout
  private lateinit var tvAppTitle: TextView
  private lateinit var tvHeaderSubtitle: TextView
  private lateinit var btnToggleLang: Button
  private lateinit var btnToggleTheme: ImageButton

  private lateinit var scrollMyPhone: ScrollView
  private lateinit var scrollSpecs: ScrollView
  private lateinit var scrollTests: ScrollView
  private lateinit var scrollMarket: ScrollView
  private lateinit var scrollWorld: ScrollView

  private lateinit var navMyPhone: LinearLayout
  private lateinit var navSpecs: LinearLayout
  private lateinit var navTests: LinearLayout
  private lateinit var navMarket: LinearLayout
  private lateinit var navWorld: LinearLayout
  private lateinit var ivNavMyPhone: ImageView
  private lateinit var ivNavSpecs: ImageView
  private lateinit var ivNavTests: ImageView
  private lateinit var ivNavMarket: ImageView
  private lateinit var ivNavWorld: ImageView
  private lateinit var tvNavMyPhone: TextView
  private lateinit var tvNavSpecs: TextView
  private lateinit var tvNavTests: TextView
  private lateinit var tvNavMarket: TextView
  private lateinit var tvNavWorld: TextView

  // My Phone tab views
  private lateinit var cardMyPhoneHero: View
  private lateinit var viewMyPhoneScrim: View
  private lateinit var tvMyPhoneBadge: TextView
  private lateinit var tvMyPhoneSubtitle: TextView
  private lateinit var tvMyPhoneTitle: TextView
  private lateinit var tvMyPhoneOs: TextView
  private lateinit var btnShareMyPhone: Button
  private lateinit var btnCopyMyPhone: Button
  private lateinit var tvMyPhoneActionFeedback: TextView
  private lateinit var cardMyPhoneDetails: LinearLayout
  private lateinit var tvMyPhoneCardHeading: TextView
  private lateinit var btnMyPhoneRefresh: Button
  private lateinit var llMyPhoneRows: LinearLayout
  private lateinit var btnMyPhoneRunTests: Button
  private lateinit var cardMyPhoneMarket: LinearLayout
  private lateinit var tvMyPhoneMarketTitle: TextView
  private lateinit var tvMyPhoneMarketBody: TextView
  private lateinit var btnMyPhoneOpenMarket: Button

  // Specs tab views
  private lateinit var cardHero: View
  private lateinit var viewHeroScrim: View
  private lateinit var tvHeroBadge: TextView
  private lateinit var tvHeroModel: TextView
  private lateinit var tvHeroOsLine: TextView
  private lateinit var cardGaugeRam: LinearLayout
  private lateinit var cardGaugeStorage: LinearLayout
  private lateinit var cardGaugeBattery: LinearLayout
  private lateinit var gaugeRam: ArcGaugeView
  private lateinit var gaugeStorage: ArcGaugeView
  private lateinit var gaugeBattery: ArcGaugeView
  private lateinit var tvGaugeRamSub: TextView
  private lateinit var tvGaugeStorageSub: TextView
  private lateinit var tvGaugeBatterySub: TextView
  private lateinit var cardHardwareSpecs: LinearLayout
  private lateinit var tvHwSectionTitle: TextView
  private lateinit var btnRefreshSpecs: Button
  private lateinit var llHardwareRows: LinearLayout
  private lateinit var cardSystemFeatures: LinearLayout
  private lateinit var tvFeaturesTitle: TextView
  private lateinit var tvFeaturesSummary: TextView
  private lateinit var etFeatureSearch: EditText
  private lateinit var llFeatureChips: LinearLayout
  private lateinit var llFeatureList: LinearLayout
  private lateinit var cardSensorsList: LinearLayout
  private lateinit var tvSensorsTitle: TextView
  private lateinit var tvSensorsSubtitle: TextView
  private lateinit var llSensorList: LinearLayout

  // Tests tab views
  private lateinit var cardTestSuite: LinearLayout
  private lateinit var tvSuiteTitle: TextView
  private lateinit var tvTestStatus: TextView
  private lateinit var btnRunAllTests: Button
  private lateinit var cardTestCpu: LinearLayout
  private lateinit var tvCpuTestTitle: TextView
  private lateinit var tvCpuResult: TextView
  private lateinit var btnTestCpu: Button
  private lateinit var cardTestMemory: LinearLayout
  private lateinit var tvMemoryTestTitle: TextView
  private lateinit var tvMemoryResult: TextView
  private lateinit var btnTestMemory: Button
  private lateinit var cardTestStorage: LinearLayout
  private lateinit var tvStorageTestTitle: TextView
  private lateinit var tvStorageResult: TextView
  private lateinit var btnTestStorage: Button
  private lateinit var cardHardwareChecks: LinearLayout
  private lateinit var tvHwChecksTitle: TextView
  private lateinit var btnTestVibration: Button
  private lateinit var btnTestAudio: Button
  private lateinit var tvHwFeedback: TextView
  private lateinit var btnToggleSensors: Button
  private lateinit var tvLiveSensors: TextView

  // Market tab views
  private lateinit var cardMarketSpotlight: LinearLayout
  private lateinit var tvMarketSpotlightTitle: TextView
  private lateinit var tvMarketSpotlightBody: TextView
  private lateinit var llCurrencyChips: LinearLayout
  private lateinit var etMarketSearch: EditText
  private lateinit var llMarketChips: LinearLayout
  private lateinit var llMarketList: LinearLayout

  // World tab views
  private lateinit var cardWorldSpotlight: LinearLayout
  private lateinit var tvWorldTitle: TextView
  private lateinit var tvWorldSummary: TextView
  private lateinit var cardFxConverter: LinearLayout
  private lateinit var tvFxTitle: TextView
  private lateinit var etFxAmount: EditText
  private lateinit var btnFxFrom: Button
  private lateinit var btnFxSwap: Button
  private lateinit var btnFxTo: Button
  private lateinit var tvFxResult: TextView
  private lateinit var llWorldModeChips: LinearLayout
  private lateinit var etWorldSearch: EditText
  private lateinit var llWorldList: LinearLayout

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_main)

    inspector = DeviceInspector(this)
    testRunner = SystemTestRunner(this)
    typefaces = LunaTypefaces(this)
    sensorManager = getSystemService(Context.SENSOR_SERVICE) as? SensorManager

    val prefs = getSharedPreferences(prefsName, Context.MODE_PRIVATE)
    isDarkTheme = prefs.getBoolean(keyDarkTheme, true)
    language = AppLanguage.fromCode(prefs.getString(keyLanguage, Locale.getDefault().language))
    selectedCurrencyCode = prefs.getString(keyCurrencyCode, "TRY") ?: "TRY"
    selectedCountryCode = prefs.getString(keyCountryCode, "TR") ?: "TR"
    fxToCode = selectedCurrencyCode
    palette = if (isDarkTheme) LunaPalettes.Night else LunaPalettes.Dawn

    bindViews()
    applyWindowInsetsIfAvailable()
    wireListeners()
    registerPredictiveBackIfSupported()

    rebuildWorldDirectory()
    refreshDeviceSnapshot()
    applyPalette()
    selectTab(Tab.MY_PHONE)
  }

  override fun onResume() {
    super.onResume()
    if (liveSensorsActive) {
      registerLiveSensors()
    }
  }

  override fun onPause() {
    super.onPause()
    unregisterLiveSensors()
  }

  override fun onDestroy() {
    unregisterLiveSensors()
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val cb = backCallback as? OnBackInvokedCallback
      if (cb != null) {
        onBackInvokedDispatcher.unregisterOnBackInvokedCallback(cb)
      }
    }
    uiScope.cancel()
    super.onDestroy()
  }

  @Suppress("DEPRECATION")
  @SuppressLint("GestureBackNavigation")
  override fun onBackPressed() {
    if (activeTab != Tab.MY_PHONE) {
      selectTab(Tab.MY_PHONE)
    } else {
      super.onBackPressed()
    }
  }

  private fun registerPredictiveBackIfSupported() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val cb = OnBackInvokedCallback {
        if (activeTab != Tab.MY_PHONE) {
          selectTab(Tab.MY_PHONE)
        } else {
          finish()
        }
      }
      backCallback = cb
      onBackInvokedDispatcher.registerOnBackInvokedCallback(
        OnBackInvokedDispatcher.PRIORITY_DEFAULT,
        cb,
      )
    }
  }

  private fun applyWindowInsetsIfAvailable() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT_WATCH) {
      rootContainer.setOnApplyWindowInsetsListener { _, insets ->
        handleInsets(insets)
      }
    }
  }

  @TargetApi(Build.VERSION_CODES.KITKAT_WATCH)
  @Suppress("DEPRECATION")
  private fun handleInsets(insets: WindowInsets): WindowInsets {
    val topInset =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        insets.getInsets(WindowInsets.Type.systemBars()).top
      } else {
        insets.systemWindowInsetTop
      }
    val bottomInset =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        insets.getInsets(WindowInsets.Type.systemBars()).bottom
      } else {
        insets.systemWindowInsetBottom
      }
    topHeader.setPadding(
      rootContainer.dpInt(18f),
      rootContainer.dpInt(14f) + topInset,
      rootContainer.dpInt(14f),
      rootContainer.dpInt(10f),
    )
    bottomNav.setPadding(
      0,
      rootContainer.dpInt(4f),
      0,
      rootContainer.dpInt(6f) + bottomInset,
    )
    return insets
  }

  private fun bindViews() {
    rootContainer = findViewById(R.id.root_container)
    topHeader = findViewById(R.id.top_header)
    bottomNav = findViewById(R.id.bottom_nav)
    tvAppTitle = findViewById(R.id.tv_app_title)
    tvHeaderSubtitle = findViewById(R.id.tv_header_subtitle)
    btnToggleLang = findViewById(R.id.btn_toggle_lang)
    btnToggleTheme = findViewById(R.id.btn_toggle_theme)

    scrollMyPhone = findViewById(R.id.scroll_my_phone)
    scrollSpecs = findViewById(R.id.scroll_specs)
    scrollTests = findViewById(R.id.scroll_tests)
    scrollMarket = findViewById(R.id.scroll_market)
    scrollWorld = findViewById(R.id.scroll_world)

    navMyPhone = findViewById(R.id.nav_my_phone)
    navSpecs = findViewById(R.id.nav_specs)
    navTests = findViewById(R.id.nav_tests)
    navMarket = findViewById(R.id.nav_market)
    navWorld = findViewById(R.id.nav_world)
    ivNavMyPhone = findViewById(R.id.iv_nav_my_phone)
    ivNavSpecs = findViewById(R.id.iv_nav_specs)
    ivNavTests = findViewById(R.id.iv_nav_tests)
    ivNavMarket = findViewById(R.id.iv_nav_market)
    ivNavWorld = findViewById(R.id.iv_nav_world)
    tvNavMyPhone = findViewById(R.id.tv_nav_my_phone)
    tvNavSpecs = findViewById(R.id.tv_nav_specs)
    tvNavTests = findViewById(R.id.tv_nav_tests)
    tvNavMarket = findViewById(R.id.tv_nav_market)
    tvNavWorld = findViewById(R.id.tv_nav_world)

    cardMyPhoneHero = findViewById(R.id.card_my_phone_hero)
    viewMyPhoneScrim = findViewById(R.id.view_my_phone_scrim)
    tvMyPhoneBadge = findViewById(R.id.tv_my_phone_badge)
    tvMyPhoneSubtitle = findViewById(R.id.tv_my_phone_subtitle)
    tvMyPhoneTitle = findViewById(R.id.tv_my_phone_title)
    tvMyPhoneOs = findViewById(R.id.tv_my_phone_os)
    btnShareMyPhone = findViewById(R.id.btn_share_my_phone)
    btnCopyMyPhone = findViewById(R.id.btn_copy_my_phone)
    tvMyPhoneActionFeedback = findViewById(R.id.tv_my_phone_action_feedback)
    cardMyPhoneDetails = findViewById(R.id.card_my_phone_details)
    tvMyPhoneCardHeading = findViewById(R.id.tv_my_phone_card_heading)
    btnMyPhoneRefresh = findViewById(R.id.btn_my_phone_refresh)
    llMyPhoneRows = findViewById(R.id.ll_my_phone_rows)
    btnMyPhoneRunTests = findViewById(R.id.btn_my_phone_run_tests)
    cardMyPhoneMarket = findViewById(R.id.card_my_phone_market)
    tvMyPhoneMarketTitle = findViewById(R.id.tv_my_phone_market_title)
    tvMyPhoneMarketBody = findViewById(R.id.tv_my_phone_market_body)
    btnMyPhoneOpenMarket = findViewById(R.id.btn_my_phone_open_market)

    cardHero = findViewById(R.id.card_hero)
    viewHeroScrim = findViewById(R.id.view_hero_scrim)
    tvHeroBadge = findViewById(R.id.tv_hero_badge)
    tvHeroModel = findViewById(R.id.tv_hero_model)
    tvHeroOsLine = findViewById(R.id.tv_hero_os_line)
    cardGaugeRam = findViewById(R.id.card_gauge_ram)
    cardGaugeStorage = findViewById(R.id.card_gauge_storage)
    cardGaugeBattery = findViewById(R.id.card_gauge_battery)
    gaugeRam = findViewById(R.id.gauge_ram)
    gaugeStorage = findViewById(R.id.gauge_storage)
    gaugeBattery = findViewById(R.id.gauge_battery)
    tvGaugeRamSub = findViewById(R.id.tv_gauge_ram_sub)
    tvGaugeStorageSub = findViewById(R.id.tv_gauge_storage_sub)
    tvGaugeBatterySub = findViewById(R.id.tv_gauge_battery_sub)
    cardHardwareSpecs = findViewById(R.id.card_hardware_specs)
    tvHwSectionTitle = findViewById(R.id.tv_hw_section_title)
    btnRefreshSpecs = findViewById(R.id.btn_refresh_specs)
    llHardwareRows = findViewById(R.id.ll_hardware_rows)
    cardSystemFeatures = findViewById(R.id.card_system_features)
    tvFeaturesTitle = findViewById(R.id.tv_features_title)
    tvFeaturesSummary = findViewById(R.id.tv_features_summary)
    etFeatureSearch = findViewById(R.id.et_feature_search)
    llFeatureChips = findViewById(R.id.ll_feature_chips)
    llFeatureList = findViewById(R.id.ll_feature_list)
    cardSensorsList = findViewById(R.id.card_sensors_list)
    tvSensorsTitle = findViewById(R.id.tv_sensors_title)
    tvSensorsSubtitle = findViewById(R.id.tv_sensors_subtitle)
    llSensorList = findViewById(R.id.ll_sensor_list)

    cardTestSuite = findViewById(R.id.card_test_suite)
    tvSuiteTitle = findViewById(R.id.tv_suite_title)
    tvTestStatus = findViewById(R.id.tv_test_status)
    btnRunAllTests = findViewById(R.id.btn_run_all_tests)
    cardTestCpu = findViewById(R.id.card_test_cpu)
    tvCpuTestTitle = findViewById(R.id.tv_cpu_test_title)
    tvCpuResult = findViewById(R.id.tv_cpu_result)
    btnTestCpu = findViewById(R.id.btn_test_cpu)
    cardTestMemory = findViewById(R.id.card_test_memory)
    tvMemoryTestTitle = findViewById(R.id.tv_memory_test_title)
    tvMemoryResult = findViewById(R.id.tv_memory_result)
    btnTestMemory = findViewById(R.id.btn_test_memory)
    cardTestStorage = findViewById(R.id.card_test_storage)
    tvStorageTestTitle = findViewById(R.id.tv_storage_test_title)
    tvStorageResult = findViewById(R.id.tv_storage_result)
    btnTestStorage = findViewById(R.id.btn_test_storage)
    cardHardwareChecks = findViewById(R.id.card_hardware_checks)
    tvHwChecksTitle = findViewById(R.id.tv_hw_checks_title)
    btnTestVibration = findViewById(R.id.btn_test_vibration)
    btnTestAudio = findViewById(R.id.btn_test_audio)
    tvHwFeedback = findViewById(R.id.tv_hw_feedback)
    btnToggleSensors = findViewById(R.id.btn_toggle_sensors)
    tvLiveSensors = findViewById(R.id.tv_live_sensors)

    cardMarketSpotlight = findViewById(R.id.card_market_spotlight)
    tvMarketSpotlightTitle = findViewById(R.id.tv_market_spotlight_title)
    tvMarketSpotlightBody = findViewById(R.id.tv_market_spotlight_body)
    llCurrencyChips = findViewById(R.id.ll_currency_chips)
    etMarketSearch = findViewById(R.id.et_market_search)
    llMarketChips = findViewById(R.id.ll_market_chips)
    llMarketList = findViewById(R.id.ll_market_list)

    cardWorldSpotlight = findViewById(R.id.card_world_spotlight)
    tvWorldTitle = findViewById(R.id.tv_world_title)
    tvWorldSummary = findViewById(R.id.tv_world_summary)
    cardFxConverter = findViewById(R.id.card_fx_converter)
    tvFxTitle = findViewById(R.id.tv_fx_title)
    etFxAmount = findViewById(R.id.et_fx_amount)
    btnFxFrom = findViewById(R.id.btn_fx_from)
    btnFxSwap = findViewById(R.id.btn_fx_swap)
    btnFxTo = findViewById(R.id.btn_fx_to)
    tvFxResult = findViewById(R.id.tv_fx_result)
    llWorldModeChips = findViewById(R.id.ll_world_mode_chips)
    etWorldSearch = findViewById(R.id.et_world_search)
    llWorldList = findViewById(R.id.ll_world_list)
  }

  private fun wireListeners() {
    navMyPhone.setOnClickListener { selectTab(Tab.MY_PHONE) }
    navSpecs.setOnClickListener { selectTab(Tab.SPECS) }
    navTests.setOnClickListener { selectTab(Tab.TESTS) }
    navMarket.setOnClickListener { selectTab(Tab.MARKET) }
    navWorld.setOnClickListener { selectTab(Tab.WORLD) }

    btnMyPhoneRefresh.setOnClickListener {
      refreshDeviceSnapshot()
      renderMyPhoneTab()
      renderSpecsTab()
      renderMarketTab()
    }

    btnMyPhoneRunTests.setOnClickListener { selectTab(Tab.TESTS) }
    btnMyPhoneOpenMarket.setOnClickListener { selectTab(Tab.MARKET) }

    btnShareMyPhone.setOnClickListener {
      val report = buildMyPhoneReportText()
      val sendIntent =
        Intent(Intent.ACTION_SEND).apply {
          type = "text/plain"
          putExtra(Intent.EXTRA_SUBJECT, tvMyPhoneTitle.text?.toString() ?: "My Phone")
          putExtra(Intent.EXTRA_TEXT, report)
        }
      try {
        startActivity(Intent.createChooser(sendIntent, AppStrings.shareMyPhoneBtn(language)))
      } catch (_: Exception) {
        copyMyPhoneReportToClipboard(report)
      }
    }

    btnCopyMyPhone.setOnClickListener {
      copyMyPhoneReportToClipboard(buildMyPhoneReportText())
    }

    btnToggleLang.setOnClickListener {
      WorldPickers.showLanguagePicker(
        context = this,
        current = language,
        palette = palette,
        typefaces = typefaces,
        onSelected = { picked ->
          setLanguageAndRefresh(picked)
        },
        onExploreAllIso = {
          worldMode = WorldMode.LANGUAGES
          selectTab(Tab.WORLD)
          renderWorldTab()
        },
      )
    }

    btnToggleTheme.setOnClickListener {
      isDarkTheme = !isDarkTheme
      getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        .edit()
        .putBoolean(keyDarkTheme, isDarkTheme)
        .apply()
      palette = if (isDarkTheme) LunaPalettes.Night else LunaPalettes.Dawn
      applyPalette()
    }

    btnRefreshSpecs.setOnClickListener {
      refreshDeviceSnapshot()
      renderMyPhoneTab()
      renderSpecsTab()
      renderMarketTab()
    }

    etFeatureSearch.addTextChangedListener(
      object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
          featureQuery = s?.toString() ?: ""
          renderFeatureRows()
        }
        override fun afterTextChanged(s: Editable?) {}
      }
    )

    etMarketSearch.addTextChangedListener(
      object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
          marketQuery = s?.toString() ?: ""
          renderMarketCards()
        }
        override fun afterTextChanged(s: Editable?) {}
      }
    )

    etWorldSearch.addTextChangedListener(
      object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
          worldQuery = s?.toString() ?: ""
          renderWorldList()
        }
        override fun afterTextChanged(s: Editable?) {}
      }
    )

    etFxAmount.addTextChangedListener(
      object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
          renderFxResult()
        }
        override fun afterTextChanged(s: Editable?) {}
      }
    )

    btnFxFrom.setOnClickListener {
      WorldPickers.showCurrencyPicker(this, cachedCurrencies, fxFromCode, language, palette, typefaces) { picked ->
        fxFromCode = picked.code
        btnFxFrom.text = fxFromCode
        renderFxResult()
      }
    }

    btnFxTo.setOnClickListener {
      WorldPickers.showCurrencyPicker(this, cachedCurrencies, fxToCode, language, palette, typefaces) { picked ->
        fxToCode = picked.code
        btnFxTo.text = fxToCode
        renderFxResult()
      }
    }

    btnFxSwap.setOnClickListener {
      val tmp = fxFromCode
      fxFromCode = fxToCode
      fxToCode = tmp
      btnFxFrom.text = fxFromCode
      btnFxTo.text = fxToCode
      renderFxResult()
    }

    btnRunAllTests.setOnClickListener { runFullSuite() }
    btnTestCpu.setOnClickListener { runSingleCpuTest() }
    btnTestMemory.setOnClickListener { runSingleMemoryTest() }
    btnTestStorage.setOnClickListener { runSingleStorageTest() }

    btnTestVibration.setOnClickListener {
      val ok = testRunner.testVibration()
      hwFeedbackState = if (ok) 1 else 2
      renderHwFeedback()
    }

    btnTestAudio.setOnClickListener {
      btnTestAudio.isEnabled = false
      hwFeedbackState = 3
      renderHwFeedback()
      uiScope.launch {
        val ok = testRunner.testAudioTone()
        hwFeedbackState = if (ok) 4 else 5
        renderHwFeedback()
        btnTestAudio.isEnabled = true
      }
    }

    btnToggleSensors.setOnClickListener {
      liveSensorsActive = !liveSensorsActive
      if (liveSensorsActive) {
        registerLiveSensors()
      } else {
        unregisterLiveSensors()
      }
      applyLocalizedLabels()
      renderLiveSensorText()
    }
  }

  private fun setLanguageAndRefresh(newLang: AppLanguage) {
    language = newLang
    getSharedPreferences(prefsName, Context.MODE_PRIVATE)
      .edit()
      .putString(keyLanguage, language.code)
      .apply()
    rebuildWorldDirectory()
    applyLocalizedLabels()
    renderMyPhoneTab()
    renderSpecsTab()
    renderTestsTab()
    renderMarketTab()
    renderWorldTab()
  }

  private fun setCurrencyCode(code: String) {
    selectedCurrencyCode = code.uppercase(Locale.US)
    fxToCode = selectedCurrencyCode
    getSharedPreferences(prefsName, Context.MODE_PRIVATE)
      .edit()
      .putString(keyCurrencyCode, selectedCurrencyCode)
      .apply()
    btnFxTo.text = fxToCode
    renderMyPhoneTab()
    renderMarketTab()
    renderWorldTab()
  }

  private fun rebuildWorldDirectory() {
    val uiLocale = language.toLocale()
    cachedCountries = WorldDirectory.getAllCountries(uiLocale)
    cachedLanguages = WorldDirectory.getAllLanguages(uiLocale)
    cachedCurrencies = WorldDirectory.getAllCurrencies(uiLocale)
  }

  private fun refreshDeviceSnapshot() {
    snapshot = inspector.captureSnapshot()
  }

  private fun selectTab(tab: Tab) {
    activeTab = tab
    scrollMyPhone.visibility = if (tab == Tab.MY_PHONE) View.VISIBLE else View.GONE
    scrollSpecs.visibility = if (tab == Tab.SPECS) View.VISIBLE else View.GONE
    scrollTests.visibility = if (tab == Tab.TESTS) View.VISIBLE else View.GONE
    scrollMarket.visibility = if (tab == Tab.MARKET) View.VISIBLE else View.GONE
    scrollWorld.visibility = if (tab == Tab.WORLD) View.VISIBLE else View.GONE
    updateBottomNavStyling()
  }

  private fun applyLocalizedLabels() {
    btnToggleLang.text = "${language.badge} ▾"
    tvNavMyPhone.text = AppStrings.navMyPhone(language)
    tvNavSpecs.text = AppStrings.navSpecs(language)
    tvNavTests.text = AppStrings.navTests(language)
    tvNavMarket.text = AppStrings.navMarket(language)
    tvNavWorld.text = AppStrings.navWorld(language)

    tvMyPhoneSubtitle.text = AppStrings.myPhoneTitle(language)
    btnShareMyPhone.text = AppStrings.shareMyPhoneBtn(language)
    btnCopyMyPhone.text = AppStrings.copyMyPhoneBtn(language)
    tvMyPhoneCardHeading.text = AppStrings.myPhoneCardHeading(language)
    btnMyPhoneRefresh.text = AppStrings.refresh(language)
    btnMyPhoneRunTests.text = AppStrings.runAllTests(language)
    tvMyPhoneMarketTitle.text = AppStrings.myPhoneMarketMatchTitle(language)
    btnMyPhoneOpenMarket.text = AppStrings.navMarket(language)

    tvHwSectionTitle.text = AppStrings.hwSectionTitle(language)
    btnRefreshSpecs.text = AppStrings.refresh(language)
    tvFeaturesTitle.text = AppStrings.featuresTitle(language)
    etFeatureSearch.hint = AppStrings.featureSearchHint(language)
    tvSensorsTitle.text = AppStrings.sensorsTitle(language)

    tvSuiteTitle.text = AppStrings.suiteTitle(language)
    btnRunAllTests.text = AppStrings.runAllTests(language)
    tvCpuTestTitle.text = AppStrings.cpuTestTitle(language)
    btnTestCpu.text = AppStrings.runCpuBtn(language)
    tvMemoryTestTitle.text = AppStrings.memoryTestTitle(language)
    btnTestMemory.text = AppStrings.runMemoryBtn(language)
    tvStorageTestTitle.text = AppStrings.storageTestTitle(language)
    btnTestStorage.text = AppStrings.runStorageBtn(language)
    tvHwChecksTitle.text = AppStrings.hwChecksTitle(language)
    btnTestVibration.text = AppStrings.testVibrationBtn(language)
    btnTestAudio.text = AppStrings.testAudioBtn(language)
    btnToggleSensors.text = AppStrings.toggleSensorsBtn(language, liveSensorsActive)

    tvMarketSpotlightTitle.text = AppStrings.marketTitle(language)
    tvWorldTitle.text = AppStrings.worldTitle(language)
    tvFxTitle.text =
      if (language == AppLanguage.TR) "Canlı Kur Çevirici (Tüm Para Birimleri)" else "FX Currency Converter (All World Currencies)"
    renderHwFeedback()
  }

  private fun applyPalette() {
    rootContainer.setBackgroundColor(palette.background)
    topHeader.setBackgroundColor(palette.surface)
    bottomNav.setBackgroundColor(palette.surface)

    tvAppTitle.typeface = typefaces.display
    tvAppTitle.setTextColor(palette.textPrimary)
    tvHeaderSubtitle.typeface = typefaces.mono
    tvHeaderSubtitle.setTextColor(palette.textSecondary)

    btnToggleLang.background =
      roundedDrawable(this, palette.primaryContainer, 12f, palette.outline, 1f)
    btnToggleLang.setTextColor(palette.onPrimaryContainer)
    btnToggleLang.typeface = typefaces.mono

    btnToggleTheme.setImageDrawable(
      LunaIconDrawable(
        this,
        if (isDarkTheme) LunaIconKind.SUN else LunaIconKind.MOON,
        palette.starlight,
        22f,
      )
    )

    // Hero scrims
    cardMyPhoneHero.background = roundedDrawable(this, palette.surfaceLow, 18f, palette.outline, 1f)
    viewMyPhoneScrim.setBackgroundColor(Color.argb(185, 7, 11, 22))
    tvMyPhoneBadge.background = roundedDrawable(this, palette.primaryContainer, 12f)
    tvMyPhoneBadge.setTextColor(palette.onPrimaryContainer)
    tvMyPhoneBadge.typeface = typefaces.mono
    tvMyPhoneSubtitle.setTextColor(palette.starlight)
    tvMyPhoneSubtitle.typeface = typefaces.mono
    tvMyPhoneTitle.setTextColor(Color.WHITE)
    tvMyPhoneTitle.typeface = typefaces.display
    tvMyPhoneOs.setTextColor(Color.parseColor("#D8E1FF"))
    tvMyPhoneOs.typeface = typefaces.body

    cardHero.background = roundedDrawable(this, palette.surfaceLow, 18f, palette.outline, 1f)
    viewHeroScrim.setBackgroundColor(Color.argb(180, 7, 11, 22))
    tvHeroBadge.background = roundedDrawable(this, palette.primaryContainer, 12f)
    tvHeroBadge.setTextColor(palette.onPrimaryContainer)
    tvHeroBadge.typeface = typefaces.mono
    tvHeroModel.setTextColor(Color.WHITE)
    tvHeroModel.typeface = typefaces.display
    tvHeroOsLine.setTextColor(Color.parseColor("#D8E1FF"))
    tvHeroOsLine.typeface = typefaces.body

    // Cards
    listOf(
      cardMyPhoneDetails,
      cardMyPhoneMarket,
      cardGaugeRam,
      cardGaugeStorage,
      cardGaugeBattery,
      cardHardwareSpecs,
      cardSystemFeatures,
      cardSensorsList,
      cardTestSuite,
      cardTestCpu,
      cardTestMemory,
      cardTestStorage,
      cardHardwareChecks,
      cardMarketSpotlight,
      cardWorldSpotlight,
      cardFxConverter,
    ).forEach { card ->
      card.background = roundedDrawable(this, palette.surfaceLow, 16f, palette.outline, 1f)
    }

    // Section titles
    listOf(
      tvMyPhoneCardHeading,
      tvMyPhoneMarketTitle,
      tvHwSectionTitle,
      tvFeaturesTitle,
      tvSensorsTitle,
      tvSuiteTitle,
      tvCpuTestTitle,
      tvMemoryTestTitle,
      tvStorageTestTitle,
      tvHwChecksTitle,
      tvMarketSpotlightTitle,
      tvWorldTitle,
      tvFxTitle,
    ).forEach { tv ->
      tv.typeface = typefaces.display
      tv.setTextColor(palette.textPrimary)
    }

    // Body/subtitle texts
    listOf(
      tvMyPhoneMarketBody,
      tvGaugeRamSub,
      tvGaugeStorageSub,
      tvGaugeBatterySub,
      tvFeaturesSummary,
      tvSensorsSubtitle,
      tvTestStatus,
      tvCpuResult,
      tvMemoryResult,
      tvStorageResult,
      tvHwFeedback,
      tvMarketSpotlightBody,
      tvWorldSummary,
    ).forEach { tv ->
      tv.typeface = typefaces.body
      tv.setTextColor(palette.textSecondary)
    }

    tvMyPhoneActionFeedback.typeface = typefaces.mono
    tvMyPhoneActionFeedback.setTextColor(palette.restMint)
    tvMyPhoneActionFeedback.background =
      roundedDrawable(this, palette.surfaceContainer, 10f, palette.restMint, 1f)

    tvFxResult.typeface = typefaces.mono
    tvFxResult.setTextColor(palette.starlight)

    tvLiveSensors.typeface = typefaces.mono
    tvLiveSensors.setTextColor(palette.restMint)
    tvLiveSensors.background = roundedDrawable(this, palette.surfaceContainer, 10f, palette.outline, 1f)

    // Inputs
    listOf(etFeatureSearch, etMarketSearch, etWorldSearch, etFxAmount).forEach { et ->
      et.background = roundedDrawable(this, palette.surfaceContainer, 12f, palette.outline, 1f)
      et.setTextColor(palette.textPrimary)
      et.setHintTextColor(palette.textSecondary)
      et.typeface = typefaces.body
    }

    // Primary & secondary buttons
    btnShareMyPhone.background = roundedDrawable(this, palette.primary, 12f)
    btnShareMyPhone.setTextColor(palette.onPrimary)
    btnShareMyPhone.typeface = typefaces.display

    btnRunAllTests.background = roundedDrawable(this, palette.primary, 12f)
    btnRunAllTests.setTextColor(palette.onPrimary)
    btnRunAllTests.typeface = typefaces.display

    listOf(
      btnCopyMyPhone,
      btnMyPhoneRefresh,
      btnMyPhoneRunTests,
      btnMyPhoneOpenMarket,
      btnRefreshSpecs,
      btnTestCpu,
      btnTestMemory,
      btnTestStorage,
      btnTestVibration,
      btnTestAudio,
      btnToggleSensors,
      btnFxFrom,
      btnFxSwap,
      btnFxTo,
    ).forEach { btn ->
      btn.background = roundedDrawable(this, palette.primaryContainer, 10f, palette.outline, 1f)
      btn.setTextColor(palette.onPrimaryContainer)
      btn.typeface = typefaces.body
    }

    applyLocalizedLabels()
    updateBottomNavStyling()
    renderMyPhoneTab()
    renderSpecsTab()
    renderTestsTab()
    renderMarketTab()
    renderWorldTab()
  }

  private fun updateBottomNavStyling() {
    val myPhoneColor = if (activeTab == Tab.MY_PHONE) palette.primary else palette.textSecondary
    val specsColor = if (activeTab == Tab.SPECS) palette.primary else palette.textSecondary
    val testsColor = if (activeTab == Tab.TESTS) palette.primary else palette.textSecondary
    val marketColor = if (activeTab == Tab.MARKET) palette.primary else palette.textSecondary
    val worldColor = if (activeTab == Tab.WORLD) palette.primary else palette.textSecondary

    ivNavMyPhone.setImageDrawable(LunaIconDrawable(this, LunaIconKind.PHONE, myPhoneColor, 20f))
    ivNavSpecs.setImageDrawable(LunaIconDrawable(this, LunaIconKind.CHIP, specsColor, 20f))
    ivNavTests.setImageDrawable(LunaIconDrawable(this, LunaIconKind.GAUGE, testsColor, 20f))
    ivNavMarket.setImageDrawable(LunaIconDrawable(this, LunaIconKind.STORE, marketColor, 20f))
    ivNavWorld.setImageDrawable(LunaIconDrawable(this, LunaIconKind.GLOBE, worldColor, 20f))

    tvNavMyPhone.setTextColor(myPhoneColor)
    tvNavSpecs.setTextColor(specsColor)
    tvNavTests.setTextColor(testsColor)
    tvNavMarket.setTextColor(marketColor)
    tvNavWorld.setTextColor(worldColor)

    tvNavMyPhone.typeface = if (activeTab == Tab.MY_PHONE) typefaces.display else typefaces.body
    tvNavSpecs.typeface = if (activeTab == Tab.SPECS) typefaces.display else typefaces.body
    tvNavTests.typeface = if (activeTab == Tab.TESTS) typefaces.display else typefaces.body
    tvNavMarket.typeface = if (activeTab == Tab.MARKET) typefaces.display else typefaces.body
    tvNavWorld.typeface = if (activeTab == Tab.WORLD) typefaces.display else typefaces.body
  }

  private fun copyMyPhoneReportToClipboard(report: String) {
    val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    cm?.setPrimaryClip(ClipData.newPlainText("DevicePulse", report))
    tvMyPhoneActionFeedback.text = AppStrings.copiedFeedback(language)
    tvMyPhoneActionFeedback.visibility = View.VISIBLE
  }

  private fun buildMyPhoneReportText(): String {
    val s = snapshot ?: return "DevicePulse"
    val fullName = "${s.identity.manufacturer} ${s.identity.model}".trim()
    val supportedFeatures = s.features.count { it.available }
    val matched =
      PhoneMarketCatalog.findMatchingDevice(s.identity.manufacturer, s.identity.model, s.identity.product)
    return buildString {
      append("📱 ").append(fullName).append(" — ").append(AppStrings.myPhoneTitle(language)).append("\n")
      append("• ").append(AppStrings.rowOsBuild(language)).append(": Android ").append(s.identity.androidVersion)
        .append(" (API ").append(s.identity.apiLevel).append(") • ").append(s.identity.buildId).append("\n")
      append("• ").append(AppStrings.rowModelProduct(language)).append(": ")
        .append(s.identity.model).append(" / ").append(s.identity.device).append(" (").append(s.identity.product).append(")\n")
      append("• ").append(AppStrings.rowCpuAbis(language)).append(": ")
        .append(s.cpu.coreCount).append(" cores • ").append(s.cpu.supportedAbis).append("\n")
      append("• ").append(AppStrings.rowBoardSoc(language)).append(": ")
        .append(s.cpu.hardwareName).append(" / ").append(s.cpu.board).append("\n")
      append("• ").append(AppStrings.rowRamHeap(language)).append(": ")
        .append(s.memory.totalRamMb).append(" MB (").append(s.memory.availableRamMb).append(" MB free)\n")
      append("• ").append(AppStrings.rowStorage(language)).append(": ")
        .append(String.format(Locale.US, "%.2f GB (%.2f GB free)", s.storage.totalGb, s.storage.freeGb)).append("\n")
      append("• ").append(AppStrings.rowDisplay(language)).append(": ")
        .append(String.format(Locale.US, "%d×%d px • %d dpi • %.1f\" • %.0f Hz", s.display.widthPx, s.display.heightPx, s.display.densityDpi, s.display.diagonalInches, s.display.refreshRateHz)).append("\n")
      append("• ").append(AppStrings.rowBattery(language)).append(": ")
        .append("${s.battery.levelPercent}% (${s.battery.statusLabel}, ${s.battery.temperatureC}°C)\n")
      append("• ").append(AppStrings.featuresTitle(language)).append(": $supportedFeatures/${s.features.size} • ")
        .append(AppStrings.sensorsTitle(language)).append(": ${s.sensors.size}\n")
      benchmarkResult.cpu?.let { c ->
        append("• CPU Benchmark: 1-core ${c.singleCoreMs} ms / Multi ${c.multiCoreMs} ms (${String.format(Locale.US, "%.1f", c.multiCoreMops)} MOPS)\n")
      }
      benchmarkResult.memory?.let { m ->
        append("• RAM Benchmark: Write ${String.format(Locale.US, "%.0f", m.writeBandwidthMbps)} MB/s / Copy ${String.format(Locale.US, "%.0f", m.copyBandwidthMbps)} MB/s\n")
      }
      benchmarkResult.storage?.let { d ->
        append("• Disk Benchmark: Write ${String.format(Locale.US, "%.1f", d.writeMbps)} MB/s / Read ${String.format(Locale.US, "%.1f", d.readMbps)} MB/s\n")
      }
      if (matched != null) {
        append("\n🏷️ ").append(matched.modelName).append(" (").append(matched.releaseMonth(language)).append(")\n")
        append("• ").append(AppStrings.metricPrice(language)).append(": ")
          .append(PhoneMarketCatalog.formatCurrentPriceFor(matched, selectedCurrencyCode, true, language)).append("\n")
        append("• ").append(AppStrings.metricSales(language)).append(": ")
          .append(matched.salesAndAvailability(language)).append("\n")
      }
    }.trim()
  }

  private fun renderMyPhoneTab() {
    val s = snapshot ?: return
    val fullName = "${s.identity.manufacturer} ${s.identity.model}".trim()
    tvMyPhoneBadge.text = AppStrings.heroBadge(language, s.identity.apiLevel)
    tvMyPhoneTitle.text = fullName
    tvMyPhoneOs.text =
      AppStrings.heroOsLine(
        language,
        s.identity.androidVersion,
        s.cpu.coreCount,
        s.cpu.primaryAbi,
        s.display.widthPx,
        s.display.heightPx,
      )

    llMyPhoneRows.removeAllViews()
    val supportedFeatures = s.features.count { it.available }
    val benchmarkText =
      buildList {
        benchmarkResult.cpu?.let { add("CPU ${String.format(Locale.US, "%.1f", it.multiCoreMops)} MOPS") }
        benchmarkResult.memory?.let { add("RAM ${String.format(Locale.US, "%.0f", it.copyBandwidthMbps)} MB/s") }
        benchmarkResult.storage?.let { add("Disk ${String.format(Locale.US, "%.1f", it.readMbps)} MB/s") }
      }.joinToString(" • ").ifEmpty { AppStrings.notTestedYet(language) }

    val rows =
      listOf(
        AppStrings.rowModelProduct(language) to
          "${s.identity.manufacturer} ${s.identity.model} (${s.identity.brand} / ${s.identity.device} / ${s.identity.product})",
        AppStrings.rowOsBuild(language) to
          "Android ${s.identity.androidVersion} (API ${s.identity.apiLevel}) • ${s.identity.buildId}",
        AppStrings.rowCpuAbis(language) to "${s.cpu.coreCount} • ${s.cpu.supportedAbis}",
        AppStrings.rowBoardSoc(language) to "${s.cpu.hardwareName} / ${s.cpu.board}",
        AppStrings.rowRamHeap(language) to
          "${s.memory.totalRamMb} MB (${s.memory.availableRamMb} MB free) • Heap ${s.memory.memoryClassMb} MB",
        AppStrings.rowStorage(language) to
          String.format(Locale.US, "%.2f GB (%.2f GB free)", s.storage.totalGb, s.storage.freeGb),
        AppStrings.rowDisplay(language) to
          String.format(
            Locale.US,
            "%d × %d px • %d dpi • %.1f\" • %.0f Hz",
            s.display.widthPx,
            s.display.heightPx,
            s.display.densityDpi,
            s.display.diagonalInches,
            s.display.refreshRateHz,
          ),
        AppStrings.rowBattery(language) to
          "${s.battery.levelPercent}% (${s.battery.statusLabel}, ${s.battery.healthLabel}) • ${s.battery.temperatureC}°C • ${s.battery.technology}",
        "${AppStrings.featuresTitle(language)} & ${AppStrings.sensorsTitle(language)}" to
          "$supportedFeatures / ${s.features.size} (${s.declaredFeatureCount} OS) • ${s.sensors.size} sensors",
        AppStrings.suiteTitle(language) to benchmarkText,
      )
    rows.forEachIndexed { idx, (k, v) ->
      llMyPhoneRows.addView(createKeyValueRow(k, v, showDivider = idx < rows.lastIndex))
    }

    val matched =
      PhoneMarketCatalog.findMatchingDevice(
        s.identity.manufacturer,
        s.identity.model,
        s.identity.product,
      )
    tvMyPhoneMarketBody.text =
      if (matched != null) {
        val currentPrice =
          PhoneMarketCatalog.formatCurrentPriceFor(
            matched,
            selectedCurrencyCode,
            includeDualWithTryAndUsd = true,
            lang = language,
          )
        val launchPrice = PhoneMarketCatalog.formatLaunchPriceFor(matched, selectedCurrencyCode, language)
        "${matched.modelName} (${matched.releaseMonth(language)})\n" +
          "${AppStrings.metricPrice(language)}: $currentPrice\n" +
          "${AppStrings.metricLaunch(language)}: $launchPrice\n" +
          "${AppStrings.metricSales(language)}: ${matched.salesAndAvailability(language)}"
      } else {
        if (language == AppLanguage.TR) {
          "Canlı cihaz (${s.identity.manufacturer} ${s.identity.model}) doğrudan donanımdan okundu. Piyasa fiyatlarını ve satış verilerini görmek için Piyasa sekmesini açabilirsiniz (${PhoneMarketCatalog.entries.size} model)."
        } else {
          "Live hardware read directly from ${s.identity.manufacturer} ${s.identity.model}. Open Market to browse release years, prices in $selectedCurrencyCode, and sales across ${PhoneMarketCatalog.entries.size} models."
        }
      }
  }

  private fun renderSpecsTab() {
    val s = snapshot ?: return
    tvHeaderSubtitle.text = AppStrings.headerSubtitle(language, s.identity.androidVersion, s.identity.apiLevel)
    tvHeroBadge.text = AppStrings.heroBadge(language, s.identity.apiLevel)
    tvHeroModel.text = "${s.identity.manufacturer} ${s.identity.model}".trim()
    tvHeroOsLine.text =
      AppStrings.heroOsLine(
        language,
        s.identity.androidVersion,
        s.cpu.coreCount,
        s.cpu.primaryAbi,
        s.display.widthPx,
        s.display.heightPx,
      )

    val ramFrac =
      if (s.memory.totalRamMb > 0L) s.memory.usedRamMb.toFloat() / s.memory.totalRamMb.toFloat() else 0f
    gaugeRam.setGaugeData(
      fraction = ramFrac,
      centerLabel = "${(ramFrac * 100).toInt()}%",
      caption = AppStrings.gaugeRam(language),
      palette = palette,
      accentColor = palette.primary,
      typefaces = typefaces,
    )
    tvGaugeRamSub.text =
      String.format(Locale.US, "%.1f / %.1f GB", s.memory.usedRamMb / 1024.0, s.memory.totalRamMb / 1024.0)

    val storFrac =
      if (s.storage.totalGb > 0.0) (s.storage.usedGb / s.storage.totalGb).toFloat() else 0f
    gaugeStorage.setGaugeData(
      fraction = storFrac,
      centerLabel = "${(storFrac * 100).toInt()}%",
      caption = AppStrings.gaugeStorage(language),
      palette = palette,
      accentColor = palette.starlight,
      typefaces = typefaces,
    )
    tvGaugeStorageSub.text =
      String.format(Locale.US, "%.1f / %.1f GB", s.storage.usedGb, s.storage.totalGb)

    val batFrac = s.battery.levelPercent / 100f
    gaugeBattery.setGaugeData(
      fraction = batFrac,
      centerLabel = "${s.battery.levelPercent}%",
      caption = AppStrings.gaugeBattery(language),
      palette = palette,
      accentColor = palette.restMint,
      typefaces = typefaces,
    )
    tvGaugeBatterySub.text = "${s.battery.statusLabel} • ${s.battery.temperatureC}°C"

    llHardwareRows.removeAllViews()
    val rows =
      listOf(
        AppStrings.rowModelProduct(language) to "${s.identity.model} (${s.identity.product})",
        AppStrings.rowOsBuild(language) to
          "Android ${s.identity.androidVersion} (API ${s.identity.apiLevel}) • ${s.identity.buildId}",
        AppStrings.rowCpuAbis(language) to "${s.cpu.coreCount} • ${s.cpu.supportedAbis}",
        AppStrings.rowBoardSoc(language) to "${s.cpu.hardwareName} / ${s.cpu.board}",
        AppStrings.rowRamHeap(language) to
          "${s.memory.totalRamMb} MB (${s.memory.availableRamMb} MB free) • ${s.memory.memoryClassMb} MB",
        AppStrings.rowStorage(language) to
          String.format(Locale.US, "%.2f GB (%.2f GB free)", s.storage.totalGb, s.storage.freeGb),
        AppStrings.rowDisplay(language) to
          String.format(
            Locale.US,
            "%d × %d px • %d dpi • %.1f\" • %.0f Hz",
            s.display.widthPx,
            s.display.heightPx,
            s.display.densityDpi,
            s.display.diagonalInches,
            s.display.refreshRateHz,
          ),
        AppStrings.rowBattery(language) to
          "${s.battery.levelPercent}% (${s.battery.statusLabel}, ${s.battery.healthLabel}) • ${s.battery.voltageMv} mV • ${s.battery.technology}",
      )
    rows.forEachIndexed { idx, (k, v) ->
      llHardwareRows.addView(createKeyValueRow(k, v, showDivider = idx < rows.lastIndex))
    }

    val supportedCount = s.features.count { it.available }
    tvFeaturesSummary.text =
      AppStrings.featuresSummary(language, supportedCount, s.features.size, s.declaredFeatureCount)

    renderFeatureChips()
    renderFeatureRows()

    tvSensorsSubtitle.text = AppStrings.sensorsSubtitle(language, s.sensors.size)
    llSensorList.removeAllViews()
    if (s.sensors.isEmpty()) {
      llSensorList.addView(createInfoNote("No hardware sensors exposed."))
    } else {
      s.sensors.forEachIndexed { idx, sensor ->
        llSensorList.addView(
          createKeyValueRow(
            "${sensor.typeName} • ${sensor.vendor}",
            String.format(Locale.US, "%s (%.2f mA)", sensor.name, sensor.powerMa),
            showDivider = idx < s.sensors.lastIndex,
          )
        )
      }
    }
  }

  private fun renderFeatureChips() {
    llFeatureChips.removeAllViews()
    FeatureCategory.values().forEach { cat ->
      val selected = cat == selectedFeatureCategory
      val chip = createPillChip(AppStrings.categoryLabel(cat, language), selected, palette.primary, palette.onPrimary) {
        selectedFeatureCategory = cat
        renderFeatureChips()
        renderFeatureRows()
      }
      llFeatureChips.addView(chip)
    }
  }

  private fun renderFeatureRows() {
    val s = snapshot ?: return
    val q = featureQuery.trim().lowercase(Locale.US)
    val filtered =
      s.features.filter { item ->
        val localName = AppStrings.translateFeatureName(language, item.rawFeature, item.name)
        val catOk = selectedFeatureCategory == FeatureCategory.ALL || item.category == selectedFeatureCategory
        val qOk =
          q.isEmpty() ||
            item.name.lowercase(Locale.US).contains(q) ||
            localName.lowercase(Locale.US).contains(q) ||
            item.rawFeature.lowercase(Locale.US).contains(q)
        catOk && qOk
      }

    llFeatureList.removeAllViews()
    if (filtered.isEmpty()) {
      llFeatureList.addView(createInfoNote("—"))
      return
    }

    filtered.forEachIndexed { idx, item ->
      val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(0, dpInt(8f), 0, dpInt(8f))
      }

      val icon = ImageView(this).apply {
        val kind = if (item.available) LunaIconKind.CHECK else LunaIconKind.CLOSE
        val color = if (item.available) palette.restMint else palette.rose
        setImageDrawable(LunaIconDrawable(this@MainActivity, kind, color, 18f))
        val lp = LinearLayout.LayoutParams(dpInt(20f), dpInt(20f))
        lp.rightMargin = dpInt(10f)
        layoutParams = lp
        contentDescription =
          if (item.available) AppStrings.supportedYes(language) else AppStrings.supportedNo(language)
      }

      val textCol = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
      }

      val tvTitle = TextView(this).apply {
        text = AppStrings.translateFeatureName(language, item.rawFeature, item.name)
        textSize = 13f
        typeface = typefaces.body
        setTextColor(palette.textPrimary)
      }
      val tvSub = TextView(this).apply {
        text = item.rawFeature
        textSize = 11f
        typeface = typefaces.mono
        setTextColor(palette.textSecondary)
      }
      textCol.addView(tvTitle)
      textCol.addView(tvSub)

      val tvStatus = TextView(this).apply {
        text =
          if (item.available) AppStrings.supportedYes(language) else AppStrings.supportedNo(language)
        textSize = 11f
        typeface = typefaces.mono
        setTextColor(if (item.available) palette.restMint else palette.rose)
      }

      row.addView(icon)
      row.addView(textCol)
      row.addView(tvStatus)
      llFeatureList.addView(row)

      if (idx < filtered.lastIndex) {
        llFeatureList.addView(createDivider())
      }
    }
  }

  private fun runFullSuite() {
    if (benchmarkResult.isRunning) return
    val memClass = snapshot?.memory?.memoryClassMb ?: 64
    suiteJob?.cancel()
    suiteJob =
      uiScope.launch {
        benchmarkResult = benchmarkResult.copy(isRunning = true, activeStepLabel = "CPU...")
        renderTestsTab()
        val cpu = testRunner.runCpuBenchmark()
        benchmarkResult = benchmarkResult.copy(cpu = cpu, activeStepLabel = "RAM...")
        renderTestsTab()

        val mem = testRunner.runMemoryBenchmark(memClass)
        benchmarkResult = benchmarkResult.copy(memory = mem, activeStepLabel = "Storage...")
        renderTestsTab()

        val disk = testRunner.runStorageBenchmark()
        benchmarkResult =
          benchmarkResult.copy(
            storage = disk,
            isRunning = false,
            activeStepLabel = if (language == AppLanguage.TR) "Tamamlandı" else "Completed",
            completedAtMs = System.currentTimeMillis(),
          )
        renderMyPhoneTab()
        renderTestsTab()
      }
  }

  private fun runSingleCpuTest() {
    if (benchmarkResult.isRunning) return
    uiScope.launch {
      benchmarkResult = benchmarkResult.copy(isRunning = true, activeStepLabel = "CPU...")
      renderTestsTab()
      val cpu = testRunner.runCpuBenchmark()
      benchmarkResult = benchmarkResult.copy(cpu = cpu, isRunning = false, activeStepLabel = "CPU OK")
      renderMyPhoneTab()
      renderTestsTab()
    }
  }

  private fun runSingleMemoryTest() {
    if (benchmarkResult.isRunning) return
    val memClass = snapshot?.memory?.memoryClassMb ?: 64
    uiScope.launch {
      benchmarkResult = benchmarkResult.copy(isRunning = true, activeStepLabel = "RAM...")
      renderTestsTab()
      val mem = testRunner.runMemoryBenchmark(memClass)
      benchmarkResult = benchmarkResult.copy(memory = mem, isRunning = false, activeStepLabel = "RAM OK")
      renderMyPhoneTab()
      renderTestsTab()
    }
  }

  private fun runSingleStorageTest() {
    if (benchmarkResult.isRunning) return
    uiScope.launch {
      benchmarkResult = benchmarkResult.copy(isRunning = true, activeStepLabel = "Disk...")
      renderTestsTab()
      val disk = testRunner.runStorageBenchmark()
      benchmarkResult = benchmarkResult.copy(storage = disk, isRunning = false, activeStepLabel = "Disk OK")
      renderMyPhoneTab()
      renderTestsTab()
    }
  }

  private fun renderTestsTab() {
    val busy = benchmarkResult.isRunning
    btnRunAllTests.isEnabled = !busy
    btnTestCpu.isEnabled = !busy
    btnTestMemory.isEnabled = !busy
    btnTestStorage.isEnabled = !busy

    tvTestStatus.text =
      benchmarkResult.activeStepLabel.ifBlank { AppStrings.testStatusDefault(language) }

    tvCpuResult.text =
      benchmarkResult.cpu?.let { c ->
        String.format(
          Locale.US,
          "1-core: %d ms • Multi: %d ms • %.1f MOPS (%d)",
          c.singleCoreMs,
          c.multiCoreMs,
          c.multiCoreMops,
          c.primesVerified,
        )
      } ?: AppStrings.notTestedYet(language)

    tvMemoryResult.text =
      benchmarkResult.memory?.let { m ->
        String.format(
          Locale.US,
          "%d MB • Write: %.0f MB/s • Copy: %.0f MB/s",
          m.bufferMb,
          m.writeBandwidthMbps,
          m.copyBandwidthMbps,
        )
      } ?: AppStrings.notTestedYet(language)

    tvStorageResult.text =
      benchmarkResult.storage?.let { d ->
        String.format(
          Locale.US,
          "%d MB • Write: %.1f MB/s • Read: %.1f MB/s",
          d.fileMb,
          d.writeMbps,
          d.readMbps,
        )
      } ?: AppStrings.notTestedYet(language)

    renderLiveSensorText()
    renderHwFeedback()
  }

  private fun renderHwFeedback() {
    tvHwFeedback.text =
      when (hwFeedbackState) {
        1 -> if (language == AppLanguage.TR) "Titreşim doğrulandı (140 ms)." else "Vibration pulsed (140 ms)."
        2 -> if (language == AppLanguage.TR) "Titreşim motoru bulunamadı." else "No vibrator reported."
        3 -> if (language == AppLanguage.TR) "440 Hz çalınıyor..." else "Playing 440 Hz tone..."
        4 -> if (language == AppLanguage.TR) "440 Hz ses çalındı." else "440 Hz tone played."
        5 -> if (language == AppLanguage.TR) "Ses çıkışı kullanılamıyor." else "Audio unavailable."
        else -> AppStrings.testStatusDefault(language)
      }
  }

  private fun registerLiveSensors() {
    val sm = sensorManager ?: return
    sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let { sm.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
    sm.getDefaultSensor(Sensor.TYPE_LIGHT)?.let { sm.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
    sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)?.let { sm.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
  }

  private fun unregisterLiveSensors() {
    sensorManager?.unregisterListener(this)
  }

  override fun onSensorChanged(event: SensorEvent?) {
    if (event == null || !liveSensorsActive) return
    when (event.sensor.type) {
      Sensor.TYPE_ACCELEROMETER ->
        accelText =
          String.format(Locale.US, "Accel: X=%.2f Y=%.2f Z=%.2f m/s²", event.values[0], event.values[1], event.values[2])
      Sensor.TYPE_LIGHT ->
        lightText = String.format(Locale.US, "Light: %.1f lx", event.values[0])
      Sensor.TYPE_MAGNETIC_FIELD ->
        magText =
          String.format(Locale.US, "Mag: X=%.1f Y=%.1f Z=%.1f µT", event.values[0], event.values[1], event.values[2])
    }
    renderLiveSensorText()
  }

  override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

  private fun renderLiveSensorText() {
    tvLiveSensors.text =
      if (!liveSensorsActive) "Sensors idle" else "$accelText\n$lightText\n$magText"
  }

  private fun renderMarketTab() {
    val countryName =
      cachedCountries.firstOrNull { it.code.equals(selectedCountryCode, true) }?.name ?: selectedCountryCode
    val s = snapshot
    val matched =
      if (s != null) {
        PhoneMarketCatalog.findMatchingDevice(
          s.identity.manufacturer,
          s.identity.model,
          s.identity.product,
        )
      } else {
        null
      }

    tvMarketSpotlightBody.text =
      if (matched != null) {
        "${matched.modelName} (${matched.releaseMonth(language)}) • ${PhoneMarketCatalog.entries.size} models • $countryName • $selectedCurrencyCode"
      } else {
        "${PhoneMarketCatalog.entries.size} models • $countryName • ${language.displayName} • $selectedCurrencyCode (${cachedCurrencies.size} ISO currencies)"
      }

    renderMarketCurrencyChips()
    renderMarketChips()
    renderMarketCards()
  }

  private fun renderMarketCurrencyChips() {
    llCurrencyChips.removeAllViews()
    val quickCodes = listOf("TRY", "USD", "EUR", "GBP", "JPY", "AZN", "AED", "INR", "BRL")
    quickCodes.forEach { code ->
      val selected = selectedCurrencyCode.equals(code, ignoreCase = true)
      val chip = createPillChip(code, selected, palette.restMint, palette.onMint) {
        setCurrencyCode(code)
      }
      llCurrencyChips.addView(chip)
    }
    val customLabel =
      if (quickCodes.none { it.equals(selectedCurrencyCode, true) }) {
        "$selectedCurrencyCode • All (${cachedCurrencies.size}) ▾"
      } else {
        "All (${cachedCurrencies.size}) ▾"
      }
    val allSelected = quickCodes.none { it.equals(selectedCurrencyCode, true) }
    llCurrencyChips.addView(
      createPillChip(customLabel, allSelected, palette.restMint, palette.onMint) {
        WorldPickers.showCurrencyPicker(
          context = this,
          currencies = cachedCurrencies,
          currentCode = selectedCurrencyCode,
          lang = language,
          palette = palette,
          typefaces = typefaces,
        ) { picked ->
          setCurrencyCode(picked.code)
        }
      }
    )
  }

  private fun renderMarketChips() {
    llMarketChips.removeAllViews()
    MarketBrand.values().forEach { brand ->
      val selected = brand == selectedMarketBrand
      llMarketChips.addView(
        createPillChip(AppStrings.brandLabel(brand, language), selected, palette.primary, palette.onPrimary) {
          selectedMarketBrand = brand
          renderMarketChips()
          renderMarketCards()
        }
      )
    }
  }

  private fun renderMarketCards() {
    val items = PhoneMarketCatalog.filter(selectedMarketBrand, marketQuery, language)
    llMarketList.removeAllViews()
    if (items.isEmpty()) {
      llMarketList.addView(createInfoNote("—"))
      return
    }
    items.forEach { entry ->
      llMarketList.addView(createMarketCard(entry))
    }
  }

  private fun createMarketCard(entry: PhoneMarketEntry): View {
    val card = LinearLayout(this).apply {
      orientation = LinearLayout.VERTICAL
      background = roundedDrawable(this@MainActivity, palette.surfaceLow, 16f, palette.outline, 1f)
      setPadding(dpInt(16f), dpInt(14f), dpInt(16f), dpInt(14f))
      val lp = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT,
      )
      lp.bottomMargin = dpInt(12f)
      layoutParams = lp
    }

    val headerRow = LinearLayout(this).apply {
      orientation = LinearLayout.HORIZONTAL
      gravity = Gravity.CENTER_VERTICAL
    }

    val titleCol = LinearLayout(this).apply {
      orientation = LinearLayout.VERTICAL
      layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
    }

    val tvModel = TextView(this).apply {
      text = entry.modelName
      textSize = 17f
      typeface = typefaces.display
      setTextColor(palette.textPrimary)
    }

    val tvRelease = TextView(this).apply {
      text = "${entry.brandDisplay} • ${entry.releaseMonth(language)} (${entry.releaseYear})"
      textSize = 12f
      typeface = typefaces.mono
      setTextColor(palette.primary)
    }
    titleCol.addView(tvModel)
    titleCol.addView(tvRelease)

    val tvStatusPill = TextView(this).apply {
      text =
        if (entry.isCurrentlySold) AppStrings.badgeSold(language) else AppStrings.badgeDiscontinued(language)
      textSize = 10f
      typeface = typefaces.mono
      setTextColor(if (entry.isCurrentlySold) palette.onMint else palette.textPrimary)
      background =
        roundedDrawable(
          this@MainActivity,
          if (entry.isCurrentlySold) palette.restMint else palette.surfaceHigh,
          10f,
        )
      setPadding(dpInt(8f), dpInt(4f), dpInt(8f), dpInt(4f))
    }

    headerRow.addView(titleCol)
    headerRow.addView(tvStatusPill)
    card.addView(headerRow)

    val currentPriceText =
      PhoneMarketCatalog.formatCurrentPriceFor(
        entry = entry,
        currencyCode = selectedCurrencyCode,
        includeDualWithTryAndUsd = true,
        lang = language,
      )
    val launchPriceText = PhoneMarketCatalog.formatLaunchPriceFor(entry, selectedCurrencyCode, language)

    card.addView(createMarketMetric(AppStrings.metricPrice(language), currentPriceText, highlight = true))
    card.addView(createMarketMetric(AppStrings.metricLaunch(language), launchPriceText))
    card.addView(createMarketMetric(AppStrings.metricSales(language), entry.salesAndAvailability(language)))
    card.addView(createMarketMetric("Chipset / SoC", entry.chipsetSummary))
    card.addView(createMarketMetric(AppStrings.rowDisplay(language), entry.displaySummary(language)))
    card.addView(createMarketMetric(AppStrings.rowRamHeap(language), entry.memoryStorageSummary))
    card.addView(
      createMarketMetric(
        "Camera & Battery",
        "${entry.cameraSummary(language)} • ${entry.batterySummary(language)}",
      )
    )
    card.addView(createMarketMetric(AppStrings.rowOsBuild(language), entry.osSummary(language)))

    val btnCompare = Button(this).apply {
      text = AppStrings.compareBtn(language)
      textSize = 13f
      isAllCaps = false
      typeface = typefaces.display
      setTextColor(palette.onPrimaryContainer)
      background = roundedDrawable(this@MainActivity, palette.primaryContainer, 10f, palette.outline, 1f)
      minHeight = dpInt(48f)
      val lp = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT,
      )
      lp.topMargin = dpInt(10f)
      layoutParams = lp
      setOnClickListener { showCompareDialog(entry) }
    }
    card.addView(btnCompare)

    return card
  }

  private fun renderWorldTab() {
    val countryName =
      cachedCountries.firstOrNull { it.code.equals(selectedCountryCode, true) }?.name ?: selectedCountryCode
    tvWorldSummary.text =
      "$countryName ($selectedCountryCode) • ${language.displayName} • $selectedCurrencyCode | " +
        "${cachedCountries.size} countries • ${cachedLanguages.size} languages • ${cachedCurrencies.size} currencies"

    btnFxFrom.text = fxFromCode
    btnFxTo.text = fxToCode
    renderFxResult()
    renderWorldModeChips()
    renderWorldList()
  }

  private fun renderFxResult() {
    val amount = etFxAmount.text?.toString()?.toDoubleOrNull() ?: 1.0
    val converted = WorldDirectory.convert(amount, fxFromCode, fxToCode)
    val uiLocale = language.toLocale()
    tvFxResult.text =
      if (converted != null) {
        "${WorldDirectory.formatMoney(amount, fxFromCode, uiLocale)} = ${WorldDirectory.formatMoney(converted, fxToCode, uiLocale)}"
      } else {
        "FX rate unavailable for $fxFromCode -> $fxToCode"
      }
  }

  private fun renderWorldModeChips() {
    llWorldModeChips.removeAllViews()
    val modes =
      listOf(
        WorldMode.COUNTRIES to AppStrings.worldTabCountries(language, cachedCountries.size),
        WorldMode.LANGUAGES to AppStrings.worldTabLanguages(language, cachedLanguages.size),
        WorldMode.CURRENCIES to AppStrings.worldTabCurrencies(language, cachedCurrencies.size),
      )
    modes.forEach { (mode, label) ->
      llWorldModeChips.addView(
        createPillChip(label, worldMode == mode, palette.primary, palette.onPrimary) {
          worldMode = mode
          renderWorldModeChips()
          renderWorldList()
        }
      )
    }
  }

  private fun renderWorldList() {
    llWorldList.removeAllViews()
    val q = worldQuery.trim().lowercase(Locale.US)

    when (worldMode) {
      WorldMode.COUNTRIES -> {
        val filtered =
          cachedCountries.filter { c ->
            q.isEmpty() ||
              c.name.lowercase(Locale.US).contains(q) ||
              c.code.lowercase(Locale.US).contains(q) ||
              c.currencyCode.lowercase(Locale.US).contains(q) ||
              c.primaryLanguageName.lowercase(Locale.US).contains(q)
          }.take(90)

        filtered.forEach { c ->
          val active = c.code.equals(selectedCountryCode, true)
          val row = createWorldRow(
            title = "${c.flagText} ${c.name} (${c.code})",
            subtitle = "${c.currencyCode} (${c.currencySymbol}) • ${c.primaryLanguageName}",
            badge = if (active) "ACTIVE" else c.currencyCode,
            highlighted = active,
          ) {
            selectedCountryCode = c.code
            getSharedPreferences(prefsName, Context.MODE_PRIVATE)
              .edit()
              .putString(keyCountryCode, c.code)
              .apply()
            val matchedUiLang = AppLanguage.values().firstOrNull { it.code == c.primaryLanguageCode }
            if (matchedUiLang != null) {
              language = matchedUiLang
              getSharedPreferences(prefsName, Context.MODE_PRIVATE)
                .edit()
                .putString(keyLanguage, language.code)
                .apply()
              rebuildWorldDirectory()
            }
            setCurrencyCode(c.currencyCode)
          }
          llWorldList.addView(row)
        }
      }

      WorldMode.LANGUAGES -> {
        val filtered =
          cachedLanguages.filter { l ->
            q.isEmpty() ||
              l.displayName.lowercase(Locale.US).contains(q) ||
              l.nativeName.lowercase(Locale.US).contains(q) ||
              l.code.lowercase(Locale.US).contains(q)
          }.take(90)

        filtered.forEach { l ->
          val active = l.code.equals(language.code, true)
          val badge =
            when {
              active -> "ACTIVE"
              l.appUiSupported -> "UI READY"
              else -> l.code.uppercase(Locale.US)
            }
          val row = createWorldRow(
            title = "${l.displayName} (${l.code})",
            subtitle = l.nativeName,
            badge = badge,
            highlighted = active || l.appUiSupported,
          ) {
            val supported = AppLanguage.values().firstOrNull { it.code == l.code }
            if (supported != null) {
              setLanguageAndRefresh(supported)
            } else {
              AlertDialog.Builder(this)
                .setTitle("${l.displayName} (${l.code})")
                .setMessage(
                  "Native: ${l.nativeName}\nISO 639 code: ${l.code}\n\n" +
                    "Full UI labels are available for 14 global languages (EN, TR, ES, DE, FR, IT, PT, RU, AR, HI, JA, KO, ZH, ID); country and currency names automatically use system locale formatting."
                )
                .setPositiveButton("OK", null)
                .show()
            }
          }
          llWorldList.addView(row)
        }
      }

      WorldMode.CURRENCIES -> {
        val filtered =
          cachedCurrencies.filter { c ->
            q.isEmpty() ||
              c.code.lowercase(Locale.US).contains(q) ||
              c.displayName.lowercase(Locale.US).contains(q) ||
              c.symbol.lowercase(Locale.US).contains(q)
          }.take(90)

        filtered.forEach { c ->
          val active = c.code.equals(selectedCurrencyCode, true)
          val rateSub =
            c.unitsPerUsd?.let { String.format(Locale.US, "1 USD ≈ %.2f %s", it, c.code) }
              ?: "ISO 4217 currency"
          val row = createWorldRow(
            title = "${c.code} (${c.symbol}) — ${c.displayName}",
            subtitle = rateSub,
            badge = if (active) "ACTIVE" else c.symbol,
            highlighted = active,
          ) {
            setCurrencyCode(c.code)
          }
          llWorldList.addView(row)
        }
      }
    }
  }

  private fun createWorldRow(
    title: String,
    subtitle: String,
    badge: String,
    highlighted: Boolean,
    onClick: () -> Unit,
  ): View {
    val row = LinearLayout(this).apply {
      orientation = LinearLayout.HORIZONTAL
      gravity = Gravity.CENTER_VERTICAL
      background =
        roundedDrawable(
          this@MainActivity,
          if (highlighted) palette.surfaceContainer else palette.surfaceLow,
          12f,
          if (highlighted) palette.primary else palette.outline,
          1f,
        )
      setPadding(dpInt(14f), dpInt(10f), dpInt(14f), dpInt(10f))
      minimumHeight = dpInt(48f)
      val lp = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT,
      )
      lp.bottomMargin = dpInt(8f)
      layoutParams = lp
      setOnClickListener { onClick() }
    }

    val col = LinearLayout(this).apply {
      orientation = LinearLayout.VERTICAL
      layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
    }
    col.addView(
      TextView(this).apply {
        text = title
        textSize = 14f
        typeface = typefaces.display
        setTextColor(palette.textPrimary)
      }
    )
    col.addView(
      TextView(this).apply {
        text = subtitle
        textSize = 12f
        typeface = typefaces.body
        setTextColor(palette.textSecondary)
      }
    )

    val tvBadge = TextView(this).apply {
      text = badge
      textSize = 11f
      typeface = typefaces.mono
      setTextColor(if (highlighted) palette.onMint else palette.onPrimaryContainer)
      background =
        roundedDrawable(
          this@MainActivity,
          if (highlighted) palette.restMint else palette.primaryContainer,
          8f,
        )
      setPadding(dpInt(8f), dpInt(4f), dpInt(8f), dpInt(4f))
    }

    row.addView(col)
    row.addView(tvBadge)
    return row
  }

  private fun showCompareDialog(entry: PhoneMarketEntry) {
    val s = snapshot ?: return
    val currentTitle = "${s.identity.manufacturer} ${s.identity.model}".trim()
    val priceLine =
      PhoneMarketCatalog.formatCurrentPriceFor(entry, selectedCurrencyCode, includeDualWithTryAndUsd = true, language)
    val launchLine = PhoneMarketCatalog.formatLaunchPriceFor(entry, selectedCurrencyCode, language)
    val message =
      buildString {
        append("DEVICE: ").append(currentTitle).append('\n')
        append("• Android ").append(s.identity.androidVersion).append(" (API ").append(s.identity.apiLevel).append(")\n")
        append("• CPU: ").append(s.cpu.coreCount).append(" (").append(s.cpu.primaryAbi).append(")\n")
        append("• RAM: ").append(s.memory.totalRamMb).append(" MB • Storage: ")
        append(String.format(Locale.US, "%.1f GB", s.storage.totalGb)).append("\n\n")

        append("CATALOG: ").append(entry.modelName).append('\n')
        append("• ").append(entry.releaseMonth(language)).append('\n')
        append("• ").append(priceLine).append('\n')
        append("• Launch: ").append(launchLine).append('\n')
        append("• ").append(entry.salesAndAvailability(language)).append('\n')
        append("• ").append(entry.chipsetSummary).append(" • ").append(entry.memoryStorageSummary)
      }

    AlertDialog.Builder(this)
      .setTitle(entry.modelName)
      .setMessage(message)
      .setPositiveButton("OK", null)
      .show()
  }

  private fun createPillChip(
    label: String,
    selected: Boolean,
    activeBg: Int,
    activeFg: Int,
    onClick: () -> Unit,
  ): TextView {
    return TextView(this).apply {
      text = label
      textSize = 12f
      typeface = if (selected) typefaces.display else typefaces.body
      setTextColor(if (selected) activeFg else palette.textPrimary)
      background =
        roundedDrawable(
          this@MainActivity,
          if (selected) activeBg else palette.surfaceContainer,
          16f,
          if (selected) null else palette.outline,
          1f,
        )
      minHeight = dpInt(48f)
      gravity = Gravity.CENTER
      setPadding(dpInt(14f), dpInt(8f), dpInt(14f), dpInt(8f))
      val lp = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.WRAP_CONTENT,
        LinearLayout.LayoutParams.WRAP_CONTENT,
      )
      lp.rightMargin = dpInt(8f)
      layoutParams = lp
      setOnClickListener { onClick() }
    }
  }

  private fun createMarketMetric(label: String, value: String, highlight: Boolean = false): View {
    val row = LinearLayout(this).apply {
      orientation = LinearLayout.VERTICAL
      val lp = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT,
      )
      lp.topMargin = dpInt(6f)
      layoutParams = lp
    }
    row.addView(
      TextView(this).apply {
        text = label
        textSize = 11f
        typeface = typefaces.mono
        setTextColor(palette.textSecondary)
      }
    )
    row.addView(
      TextView(this).apply {
        text = value
        textSize = 13f
        typeface = if (highlight) typefaces.display else typefaces.body
        setTextColor(if (highlight) palette.starlight else palette.textPrimary)
      }
    )
    return row
  }

  private fun createKeyValueRow(label: String, value: String, showDivider: Boolean): View {
    val wrapper = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    val row = LinearLayout(this).apply {
      orientation = LinearLayout.VERTICAL
      setPadding(0, dpInt(7f), 0, dpInt(7f))
    }
    row.addView(
      TextView(this).apply {
        text = label
        textSize = 11f
        typeface = typefaces.mono
        setTextColor(palette.textSecondary)
      }
    )
    row.addView(
      TextView(this).apply {
        text = value
        textSize = 13f
        typeface = typefaces.body
        setTextColor(palette.textPrimary)
      }
    )
    wrapper.addView(row)
    if (showDivider) wrapper.addView(createDivider())
    return wrapper
  }

  private fun createDivider(): View {
    return View(this).apply {
      setBackgroundColor(palette.gridLine)
      layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 1)
    }
  }

  private fun createInfoNote(message: String): TextView {
    return TextView(this).apply {
      text = message
      textSize = 13f
      typeface = typefaces.body
      setTextColor(palette.textSecondary)
      setPadding(0, dpInt(8f), 0, dpInt(8f))
    }
  }
}
