package com.example.ui

import com.example.model.AppLanguage
import com.example.model.FeatureCategory
import com.example.model.MarketBrand

object AppStrings {

  private fun pick(
    lang: AppLanguage,
    en: String,
    tr: String,
    es: String = en,
    de: String = en,
    fr: String = en,
    it: String = en,
    pt: String = en,
    ru: String = en,
    ar: String = en,
    hi: String = en,
    ja: String = en,
    ko: String = en,
    zh: String = en,
    id: String = en,
  ): String =
    when (lang) {
      AppLanguage.EN -> en
      AppLanguage.TR -> tr
      AppLanguage.ES -> es
      AppLanguage.DE -> de
      AppLanguage.FR -> fr
      AppLanguage.IT -> it
      AppLanguage.PT -> pt
      AppLanguage.RU -> ru
      AppLanguage.AR -> ar
      AppLanguage.HI -> hi
      AppLanguage.JA -> ja
      AppLanguage.KO -> ko
      AppLanguage.ZH -> zh
      AppLanguage.ID -> id
    }

  fun navMyPhone(lang: AppLanguage) =
    pick(
      lang,
      en = "My Phone",
      tr = "Telefonum",
      es = "Mi Móvil",
      de = "Mein Gerät",
      fr = "Mon Tel",
      it = "Mio Tel",
      pt = "Meu Cel",
      ru = "Мой тел.",
      ar = "هاتفي",
      hi = "मेरा फ़ोन",
      ja = "端末情報",
      ko = "내 폰",
      zh = "我的手机",
      id = "HP Saya",
    )

  fun navSpecs(lang: AppLanguage) =
    pick(
      lang,
      en = "Specs",
      tr = "Özellikler",
      es = "Specs",
      de = "Daten",
      fr = "Specs",
      it = "Specs",
      pt = "Specs",
      ru = "Характер.",
      ar = "المواصفات",
      hi = "विवरण",
      ja = "仕様",
      ko = "사양",
      zh = "规格",
      id = "Spek",
    )

  fun navTests(lang: AppLanguage) =
    pick(
      lang,
      en = "Tests",
      tr = "Testler",
      es = "Pruebas",
      de = "Tests",
      fr = "Tests",
      it = "Test",
      pt = "Testes",
      ru = "Тесты",
      ar = "اختبارات",
      hi = "परीक्षण",
      ja = "テスト",
      ko = "테스트",
      zh = "测试",
      id = "Tes",
    )

  fun navMarket(lang: AppLanguage) =
    pick(
      lang,
      en = "Market",
      tr = "Piyasa",
      es = "Mercado",
      de = "Markt",
      fr = "Marché",
      it = "Mercato",
      pt = "Mercado",
      ru = "Рынок",
      ar = "السوق",
      hi = "बाज़ार",
      ja = "市場",
      ko = "시장",
      zh = "市场",
      id = "Pasar",
    )

  fun navWorld(lang: AppLanguage) =
    pick(
      lang,
      en = "World",
      tr = "Dünya",
      es = "Mundo",
      de = "Welt",
      fr = "Monde",
      it = "Mondo",
      pt = "Mundo",
      ru = "Мир",
      ar = "العالم",
      hi = "विश्व",
      ja = "世界",
      ko = "세계",
      zh = "全球",
      id = "Dunia",
    )

  fun headerSubtitle(lang: AppLanguage, os: String, api: Int): String =
    pick(
      lang,
      en = "Android $os (API $api) • Min API 16 (4.1)",
      tr = "Android $os (API $api) • En Az API 16 (4.1)",
      es = "Android $os (API $api) • Mín API 16 (4.1)",
      de = "Android $os (API $api) • Min API 16 (4.1)",
      fr = "Android $os (API $api) • Min API 16 (4.1)",
      it = "Android $os (API $api) • Min API 16 (4.1)",
      pt = "Android $os (API $api) • Mín API 16 (4.1)",
      ru = "Android $os (API $api) • Мин. API 16 (4.1)",
      ar = "أندرويد $os (API $api) • الحد الأدنى API 16",
      hi = "Android $os (API $api) • न्यूनतम API 16",
      ja = "Android $os (API $api) • 最小 API 16",
      ko = "Android $os (API $api) • 최소 API 16",
      zh = "Android $os (API $api) • 最低 API 16",
      id = "Android $os (API $api) • Min API 16 (4.1)",
    )

  fun heroBadge(lang: AppLanguage, api: Int): String =
    pick(
      lang,
      en = "API $api • ANDROID 4.1+ READY",
      tr = "API $api • ANDROID 4.1+ UYUMLU",
      es = "API $api • LISTO ANDROID 4.1+",
      de = "API $api • ANDROID 4.1+ BEREIT",
      fr = "API $api • PRÊT ANDROID 4.1+",
      it = "API $api • PRONTO ANDROID 4.1+",
      pt = "API $api • PRONTO ANDROID 4.1+",
      ru = "API $api • ANDROID 4.1+",
      ar = "API $api • متوافق مع أندرويد 4.1+",
      hi = "API $api • ANDROID 4.1+ तैयार",
      ja = "API $api • ANDROID 4.1+ 対応",
      ko = "API $api • ANDROID 4.1+ 지원",
      zh = "API $api • 支持 ANDROID 4.1+",
      id = "API $api • SIAP ANDROID 4.1+",
    )

  fun heroOsLine(lang: AppLanguage, os: String, cores: Int, abi: String, w: Int, h: Int): String {
    val coresWord =
      pick(
        lang,
        en = "cores",
        tr = "çekirdek",
        es = "núcleos",
        de = "Kerne",
        fr = "cœurs",
        it = "core",
        pt = "núcleos",
        ru = "ядер",
        ar = "أنوية",
        hi = "कोर",
        ja = "コア",
        ko = "코어",
        zh = "核心",
        id = "inti",
      )
    return "Android $os • $cores $coresWord ($abi) • $w×$h"
  }

  fun gaugeRam(lang: AppLanguage) = "RAM"

  fun gaugeStorage(lang: AppLanguage) =
    pick(
      lang,
      en = "Storage",
      tr = "Depolama",
      es = "Almac.",
      de = "Speicher",
      fr = "Stockage",
      it = "Memoria",
      pt = "Armaz.",
      ru = "Память",
      ar = "التخزين",
      hi = "स्टोरेज",
      ja = "容量",
      ko = "저장소",
      zh = "存储",
      id = "Memori",
    )

  fun gaugeBattery(lang: AppLanguage) =
    pick(
      lang,
      en = "Battery",
      tr = "Pil",
      es = "Batería",
      de = "Akku",
      fr = "Batterie",
      it = "Batteria",
      pt = "Bateria",
      ru = "Батарея",
      ar = "البطارية",
      hi = "बैटरी",
      ja = "電池",
      ko = "배터리",
      zh = "电池",
      id = "Baterai",
    )

  fun hwSectionTitle(lang: AppLanguage) =
    pick(
      lang,
      en = "Hardware & Display Specs",
      tr = "Donanım ve Ekran Özellikleri",
      es = "Hardware y Pantalla",
      de = "Hardware & Display",
      fr = "Matériel & Écran",
      it = "Hardware e Schermo",
      pt = "Hardware e Tela",
      ru = "Оборудование и экран",
      ar = "العتاد والشاشة",
      hi = "हार्डवेयर और डिस्प्ले",
      ja = "ハードウェアと画面",
      ko = "하드웨어 및 디스플레이",
      zh = "硬件与屏幕规格",
      id = "Perangkat Keras & Layar",
    )

  fun refresh(lang: AppLanguage) =
    pick(
      lang,
      en = "Refresh",
      tr = "Yenile",
      es = "Actualizar",
      de = "Aktualis.",
      fr = "Actualiser",
      it = "Aggiorna",
      pt = "Atualizar",
      ru = "Обновить",
      ar = "تحديث",
      hi = "रीफ़्रेश",
      ja = "更新",
      ko = "새로고침",
      zh = "刷新",
      id = "Segarkan",
    )

  fun featuresTitle(lang: AppLanguage) =
    pick(
      lang,
      en = "System Features",
      tr = "Sistem Özellikleri",
      es = "Funciones del sistema",
      de = "Systemfunktionen",
      fr = "Fonctions système",
      it = "Funzioni di sistema",
      pt = "Recursos do sistema",
      ru = "Функции системы",
      ar = "ميزات النظام",
      hi = "सिस्टम सुविधाएँ",
      ja = "システム機能",
      ko = "시스템 기능",
      zh = "系统功能",
      id = "Fitur Sistem",
    )

  fun featuresSummary(lang: AppLanguage, supported: Int, total: Int, declared: Int): String =
    pick(
      lang,
      en = "$supported available of $total tracked ($declared OS declared)",
      tr = "$total özellikten $supported tanesi destekleniyor ($declared OS beyan)",
      es = "$supported disponibles de $total ($declared del SO)",
      de = "$supported von $total verfügbar ($declared vom OS)",
      fr = "$supported sur $total disponibles ($declared par l'OS)",
      it = "$supported su $total disponibili ($declared dal SO)",
      pt = "$supported de $total disponíveis ($declared pelo SO)",
      ru = "$supported доступно из $total ($declared ОС)",
      ar = "$supported متاح من $total ($declared من النظام)",
      hi = "$total में से $supported उपलब्ध ($declared OS घोषित)",
      ja = "$total 中 $supported 利用可能 (OS宣言 $declared)",
      ko = "$total 중 $supported 사용 가능 (OS 선언 $declared)",
      zh = "$total 项中有 $supported 项可用 (系统声明 $declared)",
      id = "$supported tersedia dari $total ($declared OS)",
    )

  fun featureSearchHint(lang: AppLanguage) =
    pick(
      lang,
      en = "Filter features (NFC, GPS, Gyro...)",
      tr = "Özellik ara (NFC, GPS, Jiroskop...)",
      es = "Buscar función (NFC, GPS...)",
      de = "Funktion suchen (NFC, GPS...)",
      fr = "Filtrer (NFC, GPS...)",
      it = "Cerca funzioni (NFC, GPS...)",
      pt = "Filtrar recursos (NFC, GPS...)",
      ru = "Поиск функций (NFC, GPS...)",
      ar = "ابحث عن ميزة (NFC، GPS...)",
      hi = "फ़ीचर खोजें (NFC, GPS...)",
      ja = "機能を検索 (NFC, GPS...)",
      ko = "기능 검색 (NFC, GPS...)",
      zh = "筛选功能 (NFC, GPS...)",
      id = "Cari fitur (NFC, GPS...)",
    )

  fun categoryLabel(cat: FeatureCategory, lang: AppLanguage): String =
    when (cat) {
      FeatureCategory.ALL ->
        pick(lang, "All", "Tümü", "Todos", "Alle", "Tous", "Tutti", "Todos", "Все", "الكل", "सभी", "すべて", "전체", "全部", "Semua")
      FeatureCategory.HARDWARE ->
        pick(lang, "Hardware", "Donanım", "Hardware", "Hardware", "Matériel", "Hardware", "Hardware", "Железо", "العتاد", "हार्डवेयर", "ハード", "하드웨어", "硬件", "Perangkat")
      FeatureCategory.SENSORS ->
        pick(lang, "Sensors", "Sensörler", "Sensores", "Sensoren", "Capteurs", "Sensori", "Sensores", "Датчики", "المستشعرات", "सेंसर", "センサー", "센서", "传感器", "Sensor")
      FeatureCategory.CONNECTIVITY ->
        pick(lang, "Connectivity", "Bağlantı", "Conectividad", "Verbindung", "Réseau", "Connettività", "Conexão", "Связь", "الاتصال", "कनेक्टिविटी", "通信", "연결", "连接", "Koneksi")
      FeatureCategory.MEDIA ->
        pick(lang, "Media", "Medya", "Medios", "Medien", "Média", "Media", "Mídia", "Медиа", "الوسائط", "मीडिया", "メディア", "미디어", "媒体", "Media")
    }

  fun brandLabel(brand: MarketBrand, lang: AppLanguage): String =
    when (brand) {
      MarketBrand.ALL ->
        pick(lang, "All Models", "Tüm Modeller", "Todos", "Alle", "Tous", "Tutti", "Todos", "Все модели", "كل الهواتف", "सभी मॉडल", "すべて", "전체 모델", "全部机型", "Semua Model")
      MarketBrand.SAMSUNG -> "Samsung"
      MarketBrand.APPLE -> "Apple"
      MarketBrand.XIAOMI -> "Xiaomi / Redmi / POCO"
      MarketBrand.GOOGLE -> "Google Pixel"
      MarketBrand.ONEPLUS_OPPO_VIVO -> "OnePlus / OPPO / Vivo"
      MarketBrand.HONOR_HUAWEI -> "Honor / Huawei"
      MarketBrand.OTHER_BRANDS -> "Nothing / Moto / Sony"
      MarketBrand.ANDROID_4_1 ->
        pick(
          lang,
          en = "Android 4.1 Classics",
          tr = "Android 4.1 Klasikleri",
          es = "Clásicos Android 4.1",
          de = "Android 4.1 Klassiker",
          fr = "Classiques Android 4.1",
          it = "Classici Android 4.1",
          pt = "Clássicos Android 4.1",
          ru = "Классика Android 4.1",
          ar = "كلاسيكيات أندرويد 4.1",
          hi = "Android 4.1 क्लासिक्स",
          ja = "Android 4.1 名機",
          ko = "Android 4.1 클래식",
          zh = "Android 4.1 经典机型",
          id = "Klasik Android 4.1",
        )
    }

  fun supportedYes(lang: AppLanguage) =
    pick(lang, "YES", "VAR", "SÍ", "JA", "OUI", "SÌ", "SIM", "ДА", "نعم", "हाँ", "あり", "있음", "支持", "YA")

  fun supportedNo(lang: AppLanguage) =
    pick(lang, "NO", "YOK", "NO", "NEIN", "NON", "NO", "NÃO", "НЕТ", "لا", "नहीं", "なし", "없음", "无", "TIDAK")

  fun sensorsTitle(lang: AppLanguage) =
    pick(lang, "Hardware Sensors", "Donanım Sensörleri", "Sensores", "Sensoren", "Capteurs", "Sensori", "Sensores", "Датчики", "المستشعرات", "सेंसर", "センサー", "센서", "传感器", "Sensor Perangkat")

  fun sensorsSubtitle(lang: AppLanguage, count: Int): String =
    pick(
      lang,
      en = "$count sensors reported by SensorManager",
      tr = "SensorManager tarafından $count sensör algılandı",
      es = "$count sensores detectados",
      de = "$count Sensoren erkannt",
      fr = "$count capteurs détectés",
      it = "$count sensori rilevati",
      pt = "$count sensores detectados",
      ru = "Обнаружено датчиков: $count",
      ar = "تم اكتشاف $count مستشعر",
      hi = "$count सेंसर मिले",
      ja = "$count 個のセンサーを検出",
      ko = "$count 개 센서 감지됨",
      zh = "检测到 $count 个传感器",
      id = "$count sensor terdeteksi",
    )

  fun rowModelProduct(lang: AppLanguage) = pick(lang, "Model / Product", "Model / Ürün", "Modelo", "Modell", "Modèle", "Modello", "Modelo", "Модель", "الطراز", "मॉडल", "モデル", "모델", "型号", "Model")
  fun rowOsBuild(lang: AppLanguage) = pick(lang, "OS & Build", "Sistem & Derleme", "SO y Compilación", "OS & Build", "OS & Build", "SO e Build", "SO e Build", "ОС и сборка", "النظام والبناء", "ओएस और बिल्ड", "OSとビルド", "OS 및 빌드", "系统版本", "OS & Build")
  fun rowCpuAbis(lang: AppLanguage) = pick(lang, "CPU & ABIs", "İşlemci & Mimari", "CPU y ABIs", "CPU & ABIs", "CPU & ABI", "CPU e ABI", "CPU e ABIs", "ЦП и ABI", "المعالج", "CPU और ABI", "CPUとABI", "CPU 및 ABI", "处理器与架构", "CPU & ABI")
  fun rowBoardSoc(lang: AppLanguage) = pick(lang, "Board / SoC", "Kart / Çipset", "Placa / SoC", "Board / SoC", "Carte / SoC", "Scheda / SoC", "Placa / SoC", "Плата / SoC", "اللوحة", "बोर्ड / SoC", "ボード / SoC", "보드 / SoC", "主板 / 芯片", "Board / SoC")
  fun rowRamHeap(lang: AppLanguage) = pick(lang, "RAM & Heap", "RAM & Bellek", "RAM y Heap", "RAM & Heap", "RAM & Heap", "RAM e Heap", "RAM e Heap", "ОЗУ", "الذاكرة", "RAM", "RAM", "RAM", "运行内存", "RAM")
  fun rowStorage(lang: AppLanguage) = gaugeStorage(lang)
  fun rowDisplay(lang: AppLanguage) = pick(lang, "Display", "Ekran", "Pantalla", "Bildschirm", "Écran", "Schermo", "Tela", "Экран", "الشاشة", "डिस्प्ले", "ディスプレイ", "디스플레이", "屏幕", "Layar")
  fun rowBattery(lang: AppLanguage) = gaugeBattery(lang)

  fun suiteTitle(lang: AppLanguage) =
    pick(lang, "System Diagnostic Suite", "Sistem Tanılama Paketi", "Diagnóstico del sistema", "Systemdiagnose", "Suite de diagnostic", "Diagnostica di sistema", "Diagnóstico do sistema", "Диагностика системы", "تشخيص النظام", "सिस्टम डायग्नोस्टिक्स", "システム診断", "시스템 진단", "系统诊断套件", "Diagnostik Sistem")

  fun testStatusDefault(lang: AppLanguage) =
    pick(
      lang,
      en = "Run real CPU, RAM, storage, vibration, audio, and live sensor checks.",
      tr = "Gerçek CPU, RAM, depolama, titreşim, ses ve canlı sensör testlerini çalıştırın.",
      es = "Ejecuta pruebas reales de CPU, RAM, disco, vibración, audio y sensores.",
      de = "Echte CPU-, RAM-, Speicher-, Vibrations-, Audio- und Sensortests ausführen.",
      fr = "Lancez de vrais tests CPU, RAM, stockage, vibration, audio et capteurs.",
      it = "Esegui test reali di CPU, RAM, archivio, vibrazione, audio e sensori.",
      pt = "Execute testes reais de CPU, RAM, disco, vibração, áudio e sensores.",
      ru = "Запустите реальные тесты ЦП, ОЗУ, диска, вибрации, звука и датчиков.",
      ar = "اختبر المعالج والذاكرة والتخزين والاهتزاز والصوت والمستشعرات.",
      hi = "CPU, RAM, स्टोरेज, वाइब्रेशन, ऑडियो और सेंसर जांचें।",
      ja = "CPU・RAM・ストレージ・振動・音声・センサーを実測します。",
      ko = "CPU, RAM, 저장소, 진동, 오디오 및 센서를 테스트합니다.",
      zh = "运行真实 CPU、内存、存储、振动、音频与传感器测试。",
      id = "Uji CPU, RAM, penyimpanan, getar, audio, dan sensor secara langsung.",
    )

  fun runAllTests(lang: AppLanguage) =
    pick(lang, "Run Full Benchmark Suite", "Tüm Test Paketini Başlat", "Ejecutar todas las pruebas", "Alle Tests starten", "Lancer tous les tests", "Avvia tutti i test", "Executar todos os testes", "Запустить все тесты", "تشغيل جميع الاختبارات", "सभी टेस्ट चलाएँ", "すべてのテストを実行", "전체 벤치마크 실행", "运行完整测试", "Jalankan Semua Tes")

  fun cpuTestTitle(lang: AppLanguage) = pick(lang, "CPU Prime Compute", "CPU Asal Sayı Testi", "Cálculo CPU", "CPU-Leistung", "Calcul CPU", "Calcolo CPU", "Cálculo de CPU", "Тест ЦП", "اختبار المعالج", "CPU गणना", "CPU素数演算", "CPU 연산 테스트", "CPU 质数计算", "Uji CPU")
  fun memoryTestTitle(lang: AppLanguage) = pick(lang, "Memory Bandwidth", "RAM Bant Genişliği", "Ancho de banda RAM", "RAM-Bandbreite", "Bande passante RAM", "Banda RAM", "Largura de banda RAM", "Пропускная ОЗУ", "سرعة الذاكرة", "मेमोरी बैंडविड्थ", "メモリ帯域", "메모리 대역폭", "内存带宽", "Bandwidth RAM")
  fun storageTestTitle(lang: AppLanguage) = pick(lang, "Storage Sequential I/O", "Depolama Okuma/Yazma", "E/S de almacenamiento", "Speicher-I/O", "E/S Stockage", "I/O Archiviazione", "E/S de Armazenamento", "Скорость накопителя", "سرعة التخزين", "स्टोरेज I/O", "ストレージI/O", "저장소 I/O", "存储读写速度", "Uji Penyimpanan")

  fun runCpuBtn(lang: AppLanguage) = pick(lang, "Run CPU", "CPU Testi", "Probar CPU", "CPU-Test", "Test CPU", "Test CPU", "Testar CPU", "Тест ЦП", "فحص CPU", "CPU", "CPU", "CPU", "测 CPU", "Tes CPU")
  fun runMemoryBtn(lang: AppLanguage) = pick(lang, "Run RAM", "RAM Testi", "Probar RAM", "RAM-Test", "Test RAM", "Test RAM", "Testar RAM", "Тест ОЗУ", "فحص RAM", "RAM", "RAM", "RAM", "测内存", "Tes RAM")
  fun runStorageBtn(lang: AppLanguage) = pick(lang, "Run Disk", "Disk Testi", "Probar disco", "Disk-Test", "Test disque", "Test disco", "Testar disco", "Тест диска", "فحص التخزين", "डिस्क", "ディスク", "디스크", "测存储", "Tes Disk")
  fun notTestedYet(lang: AppLanguage) = pick(lang, "Not tested yet", "Henüz test edilmedi", "Aún no probado", "Noch nicht getestet", "Pas encore testé", "Non ancora testato", "Ainda não testado", "Ещё не тестировалось", "لم يتم الاختبار بعد", "अभी तक परीक्षण नहीं", "未計測", "테스트 전", "尚未测试", "Belum diuji")

  fun hwChecksTitle(lang: AppLanguage) = pick(lang, "Hardware & Sensor Checks", "Donanım & Sensör Testleri", "Pruebas de hardware", "Hardware- & Sensortests", "Tests matériel & capteurs", "Test hardware e sensori", "Testes de hardware", "Тесты оборудования", "فحص العتاد والمستشعرات", "हार्डवेयर जांच", "ハードウェア検査", "하드웨어 및 센서 점검", "硬件与传感器检测", "Cek Perangkat Keras")
  fun testVibrationBtn(lang: AppLanguage) = pick(lang, "Test Vibration", "Titreşim Testi", "Vibración", "Vibration", "Vibration", "Vibrazione", "Vibração", "Вибрация", "اختبار الاهتزاز", "वाइब्रेशन", "バイブ確認", "진동 테스트", "测试振动", "Tes Getar")
  fun testAudioBtn(lang: AppLanguage) = pick(lang, "440 Hz Tone", "440 Hz Ses", "Tono 440 Hz", "440 Hz Ton", "Ton 440 Hz", "Tono 440 Hz", "Tom 440 Hz", "Тон 440 Гц", "نغمة 440Hz", "440 Hz ध्वनि", "440 Hz音", "440 Hz 톤", "440 Hz 音频", "Nada 440 Hz")
  fun toggleSensorsBtn(lang: AppLanguage, active: Boolean) =
    if (active) {
      pick(lang, "Stop Live Sensors", "Sensörleri Durdur", "Detener sensores", "Sensoren stoppen", "Arrêter capteurs", "Ferma sensori", "Parar sensores", "Стоп датчики", "إيقاف المستشعرات", "सेंसर रोकें", "センサー停止", "센서 중지", "停止传感器", "Hentikan Sensor")
    } else {
      pick(lang, "Start Live Sensors", "Canlı Sensörleri Başlat", "Iniciar sensores", "Sensoren starten", "Démarrer capteurs", "Avvia sensori", "Iniciar sensores", "Старт датчики", "تشغيل المستشعرات", "सेंसर शुरू करें", "センサー開始", "센서 시작", "启动实时传感器", "Mulai Sensor")
    }

  fun marketTitle(lang: AppLanguage) =
    pick(
      lang,
      en = "Global Phone Catalog & Prices",
      tr = "Küresel Telefon Kataloğu & Fiyatlar",
      es = "Catálogo mundial y precios",
      de = "Globaler Smartphone-Katalog",
      fr = "Catalogue mondial & prix",
      it = "Catalogo globale e prezzi",
      pt = "Catálogo global e preços",
      ru = "Мировой каталог и цены",
      ar = "دليل الهواتف والأسعار العالمية",
      hi = "वैश्विक फ़ोन और कीमतें",
      ja = "世界のスマホ価格・販売カタログ",
      ko = "글로벌 스마트폰 가격 및 판매량",
      zh = "全球手机价格与销量目录",
      id = "Katalog HP & Harga Global",
    )

  fun worldTitle(lang: AppLanguage) =
    pick(
      lang,
      en = "All Countries, Languages & Currencies",
      tr = "Tüm Ülkeler, Diller ve Para Birimleri",
      es = "Todos los países, idiomas y monedas",
      de = "Alle Länder, Sprachen & Währungen",
      fr = "Tous les pays, langues et devises",
      it = "Tutti i paesi, lingue e valute",
      pt = "Todos os países, idiomas e moedas",
      ru = "Все страны, языки и валюты",
      ar = "جميع الدول واللغات والعملات",
      hi = "सभी देश, भाषाएँ और मुद्राएँ",
      ja = "すべての国・言語・通貨",
      ko = "모든 국가, 언어 및 통화",
      zh = "全球国家、语言与货币大全",
      id = "Semua Negara, Bahasa & Mata Uang",
    )

  fun worldTabCountries(lang: AppLanguage, count: Int) =
    "${pick(lang, "Countries", "Ülkeler", "Países", "Länder", "Pays", "Paesi", "Países", "Страны", "الدول", "देश", "国", "국가", "国家", "Negara")} ($count)"

  fun worldTabLanguages(lang: AppLanguage, count: Int) =
    "${pick(lang, "Languages", "Diller", "Idiomas", "Sprachen", "Langues", "Lingue", "Idiomas", "Языки", "اللغات", "भाषाएँ", "言語", "언어", "语言", "Bahasa")} ($count)"

  fun worldTabCurrencies(lang: AppLanguage, count: Int) =
    "${pick(lang, "Currencies", "Para Birimleri", "Monedas", "Währungen", "Devises", "Valute", "Moedas", "Валюты", "العملات", "मुद्राएँ", "通貨", "통화", "货币", "Mata Uang")} ($count)"

  fun badgeSold(lang: AppLanguage) =
    pick(lang, "SOLD", "SATIŞTA", "EN VENTA", "VERKAUFT", "VENDU", "IN VENDITA", "À VENDA", "В ПРОДАЖЕ", "متاح", "उपलब्ध", "販売中", "판매중", "在售", "DIJUAL")

  fun badgeDiscontinued(lang: AppLanguage) =
    pick(lang, "DISCONTINUED", "ÜRETİMİ DURDU", "DESCONTINUADO", "EINGESTELLT", "ARRÊTÉ", "FUORI PROD.", "DESCONT.", "СНЯТ", "متوقف", "बंद", "生産終了", "단종", "已停产", "DIHENTIKAN")

  fun compareBtn(lang: AppLanguage) =
    pick(lang, "Compare with This Phone", "Bu Telefonla Karşılaştır", "Comparar con este teléfono", "Mit diesem Gerät vergleichen", "Comparer avec ce téléphone", "Confronta con questo telefono", "Comparar com este celular", "Сравнить с этим устройством", "قارن مع هذا الهاتف", "इस फ़ोन से तुलना करें", "この端末と比較", "이 기기와 비교", "与本机对比", "Bandingkan dengan HP Ini")

  fun metricPrice(lang: AppLanguage) = pick(lang, "Current Price (2026)", "Güncel Fiyat (2026)", "Precio actual", "Aktueller Preis", "Prix actuel", "Prezzo attuale", "Preço atual", "Текущая цена", "السعر الحالي", "वर्तमान कीमत", "現在価格", "현재 가격", "当前价格", "Harga Saat Ini")
  fun metricLaunch(lang: AppLanguage) = pick(lang, "Launch Price", "Çıkış Fiyatı", "Lanzamiento", "Startpreis", "Prix de lancement", "Prezzo lancio", "Lançamento", "На старте", "سعر الإطلاق", "लॉन्च कीमत", "発売時価格", "출시가", "发售价", "Harga Rilis")
  fun metricSales(lang: AppLanguage) = pick(lang, "Sales & Units Sold", "Satış Adedi ve Durum", "Ventas y unidades", "Verkäufe", "Ventes", "Vendite", "Vendas", "Продажи", "المبيعات", "बिक्री", "販売台数", "판매량", "销量与供货", "Penjualan")

  fun myPhoneTitle(lang: AppLanguage) =
    pick(lang, "This Is the Phone You're Using", "Kullandığınız Telefon", "El teléfono que estás usando", "Dein aktuelles Smartphone", "Le téléphone que vous utilisez", "Il telefono che stai usando", "O celular que você está usando", "Ваш текущий телефон", "الهاتف الذي تستخدمه الآن", "आप जो फ़ोन उपयोग कर रहे हैं", "現在使用中のスマートフォン", "현재 사용 중인 스마트폰", "您正在使用的手机", "HP yang Sedang Anda Gunakan")

  fun myPhoneCardHeading(lang: AppLanguage) =
    pick(lang, "Live Device Identity Card", "Canlı Cihaz Kimlik Kartı", "Tarjeta de identidad del dispositivo", "Geräte-Steckbrief", "Fiche d'identité de l'appareil", "Scheda dispositivo live", "Ficha do aparelho", "Паспорт устройства", "بطاقة تعريف الجهاز", "लाइव डिवाइस कार्ड", "デバイス詳細カード", "실시간 기기 프로필", "设备实时名片", "Kartu Identitas Perangkat")

  fun myPhoneMarketMatchTitle(lang: AppLanguage) =
    pick(lang, "Market Value, Release Year & Sales", "Piyasa Değeri, Çıkış Yılı ve Satış", "Valor de mercado, año y ventas", "Marktwert, Jahr & Verkäufe", "Prix marché, année & ventes", "Valore, anno e vendite", "Preço de mercado, ano e vendas", "Цена, год выпуска и продажи", "السعر وسنة الإصدار والمبيعات", "बाज़ार मूल्य, वर्ष और बिक्री", "市場価格・発売年・販売数", "출시 연도, 가격 및 판매량", "市场价格、发布年份与销量", "Harga Pasar, Tahun Rilis & Penjualan")

  fun shareMyPhoneBtn(lang: AppLanguage) =
    pick(lang, "Share My Phone Card", "Telefon Kartımı Paylaş", "Compartir ficha del móvil", "Geräte-Info teilen", "Partager ma fiche", "Condividi telefono", "Compartilhar ficha", "Поделиться паспортом", "مشاركة بطاقة هاتفي", "फ़ोन कार्ड साझा करें", "端末情報を共有", "내 폰 정보 공유", "分享本机名片", "Bagikan Kartu HP")

  fun copyMyPhoneBtn(lang: AppLanguage) =
    pick(lang, "Copy Full Summary", "Özeti Kopyala", "Copiar resumen", "Zusammenfassung kopieren", "Copier le résumé", "Copia riepilogo", "Copiar resumo", "Копировать сводку", "نسخ الملخص", "सारांश कॉपी करें", "概要をコピー", "요약 복사", "复制完整摘要", "Salin Ringkasan")

  fun copiedFeedback(lang: AppLanguage) =
    pick(lang, "Phone summary copied to clipboard!", "Telefon özeti panoya kopyalandı!", "¡Resumen copiado al portapapeles!", "In die Zwischenablage kopiert!", "Copié dans le presse-papiers !", "Copiato negli appunti!", "Copiado para a área de transferência!", "Скопировано в буфер!", "تم النسخ إلى الحافظة!", "क्लिपबोर्ड पर कॉपी किया गया!", "クリップボードにコピーしました", "클립보드에 복사되었습니다!", "已复制到剪贴板！", "Ringkasan disalin!")

  fun translateFeatureName(lang: AppLanguage, raw: String, englishName: String): String {
    if (lang != AppLanguage.TR) return englishName
    return when (raw) {
      "android.hardware.camera" -> "Arka / Ana Kamera"
      "android.hardware.camera.front" -> "Ön Kamera"
      "android.hardware.camera.autofocus" -> "Kamera Otomatik Odaklama"
      "android.hardware.camera.flash" -> "Kamera Flaşı"
      "android.hardware.touchscreen" -> "Dokunmatik Ekran"
      "android.hardware.touchscreen.multitouch" -> "Çoklu Dokunmatik (Multitouch)"
      "android.hardware.microphone" -> "Mikrofon"
      "android.hardware.usb.host" -> "USB Host (OTG)"
      "android.hardware.usb.accessory" -> "USB Aksesuar"
      "android.hardware.wifi" -> "Wi-Fi"
      "android.hardware.wifi.direct" -> "Wi-Fi Direct"
      "android.hardware.bluetooth" -> "Bluetooth"
      "android.hardware.telephony" -> "Hücresel Şebeke"
      "android.hardware.location.gps" -> "GPS Konum"
      "android.hardware.location.network" -> "Ağ Konumu"
      "android.hardware.nfc" -> "NFC (Temassız)"
      "android.hardware.sensor.accelerometer" -> "İvmeölçer"
      "android.hardware.sensor.gyroscope" -> "Jiroskop"
      "android.hardware.sensor.compass" -> "Pusula"
      "android.hardware.sensor.light" -> "Ortam Işık Sensörü"
      "android.hardware.sensor.proximity" -> "Yakınlık Sensörü"
      "android.hardware.sensor.barometer" -> "Barometre"
      "android.hardware.audio.low_latency" -> "Düşük Gecikmeli Ses"
      "android.software.live_wallpaper" -> "Canlı Duvar Kağıtları"
      else -> englishName
    }
  }
}
