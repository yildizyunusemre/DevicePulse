package com.example.data

import android.os.Build
import com.example.model.AppLanguage
import com.example.model.WorldCountry
import com.example.model.WorldCurrency
import com.example.model.WorldLanguage
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

object WorldDirectory {

  // Grounded approximate USD exchange rates (per 1 USD) for major global currencies (Dec 2026)
  private val usdRates: Map<String, Double> =
    mapOf(
      "USD" to 1.0,
      "TRY" to 51.41,
      "EUR" to 0.93,
      "GBP" to 0.84,
      "JPY" to 162.50,
      "CNY" to 7.18,
      "KRW" to 1439.74,
      "INR" to 98.81,
      "BRL" to 6.08,
      "AED" to 3.67,
      "SAR" to 3.75,
      "AZN" to 1.70,
      "CAD" to 1.445,
      "AUD" to 1.535,
      "CHF" to 0.865,
      "RUB" to 83.15,
      "MXN" to 19.95,
      "PLN" to 4.145,
      "SEK" to 10.63,
      "NOK" to 11.10,
      "DKK" to 6.94,
      "IDR" to 18410.0,
      "SGD" to 1.35,
      "HKD" to 7.78,
      "TWD" to 32.50,
      "THB" to 34.80,
      "MYR" to 4.48,
      "PHP" to 58.60,
      "VND" to 25400.0,
      "PKR" to 278.50,
      "BDT" to 119.50,
      "EGP" to 50.80,
      "ZAR" to 18.20,
      "NGN" to 1580.0,
      "QAR" to 3.64,
      "KWD" to 0.308,
      "BHD" to 0.376,
      "OMR" to 0.385,
      "JOD" to 0.709,
      "ILS" to 3.65,
      "CZK" to 23.40,
      "HUF" to 388.0,
      "RON" to 4.63,
      "BGN" to 1.82,
      "UAH" to 41.70,
      "KZT" to 522.0,
      "UZS" to 12900.0,
      "GEL" to 2.78,
      "NZD" to 1.72,
      "ARS" to 1020.0,
      "CLP" to 985.0,
      "COP" to 4380.0,
      "PEN" to 3.74,
    )

  fun getAllCountries(uiLocale: Locale): List<WorldCountry> {
    val languageByCountry = HashMap<String, Locale>()
    Locale.getAvailableLocales().forEach { loc ->
      if (loc.country.isNotEmpty() && loc.language.isNotEmpty() && !languageByCountry.containsKey(loc.country)) {
        languageByCountry[loc.country] = loc
      }
    }

    return Locale.getISOCountries()
      .map { isoCode ->
        val localeForCountry = Locale("", isoCode)
        val displayName = localeForCountry.getDisplayCountry(uiLocale).ifBlank { isoCode }
        val currency =
          try {
            Currency.getInstance(localeForCountry)
          } catch (_: Exception) {
            null
          }
        val langLocale = languageByCountry[isoCode]
        val langCode = langLocale?.language ?: ""
        val langName =
          if (langCode.isNotEmpty()) {
            Locale(langCode).getDisplayLanguage(uiLocale).ifBlank { langCode.uppercase(Locale.US) }
          } else {
            "—"
          }
        WorldCountry(
          code = isoCode,
          name = displayName,
          currencyCode = currency?.currencyCode ?: "USD",
          currencySymbol = currency?.getSymbol(uiLocale) ?: "$",
          primaryLanguageCode = langCode,
          primaryLanguageName = langName,
          flagText = flagEmojiForCountry(isoCode),
        )
      }
      .sortedBy { it.name.lowercase(uiLocale) }
  }

  fun getAllLanguages(uiLocale: Locale): List<WorldLanguage> {
    val supportedCodes = AppLanguage.values().map { it.code }.toSet()
    return Locale.getISOLanguages()
      .distinct()
      .map { code ->
        val langLocale = Locale(code)
        val display = langLocale.getDisplayLanguage(uiLocale).ifBlank { code.uppercase(Locale.US) }
        val native = langLocale.getDisplayLanguage(langLocale).ifBlank { display }
        WorldLanguage(
          code = code,
          displayName = display,
          nativeName = native,
          appUiSupported = code in supportedCodes,
        )
      }
      .sortedWith(
        compareByDescending<WorldLanguage> { it.appUiSupported }.thenBy { it.displayName.lowercase(uiLocale) }
      )
  }

  fun getAllCurrencies(uiLocale: Locale): List<WorldCurrency> {
    val currencySet = LinkedHashSet<Currency>()
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
      try {
        currencySet.addAll(Currency.getAvailableCurrencies())
      } catch (_: Exception) {
      }
    }
    if (currencySet.isEmpty()) {
      Locale.getAvailableLocales().forEach { loc ->
        if (loc.country.isNotEmpty()) {
          try {
            currencySet.add(Currency.getInstance(loc))
          } catch (_: Exception) {
          }
        }
      }
      usdRates.keys.forEach { code ->
        try {
          currencySet.add(Currency.getInstance(code))
        } catch (_: Exception) {
        }
      }
    }

    return currencySet
      .map { curr ->
        val code = curr.currencyCode
        val display =
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            curr.getDisplayName(uiLocale)
          } else {
            code
          }
        WorldCurrency(
          code = code,
          displayName = display.ifBlank { code },
          symbol = curr.getSymbol(uiLocale).ifBlank { code },
          unitsPerUsd = usdRates[code],
        )
      }
      .sortedWith(
        compareByDescending<WorldCurrency> { it.unitsPerUsd != null }.thenBy { it.code }
      )
  }

  fun getRatePerUsd(currencyCode: String): Double? = usdRates[currencyCode.uppercase(Locale.US)]

  fun convert(amount: Double, fromCode: String, toCode: String): Double? {
    val fromRate = usdRates[fromCode.uppercase(Locale.US)] ?: return null
    val toRate = usdRates[toCode.uppercase(Locale.US)] ?: return null
    if (fromRate <= 0.0) return null
    val usd = amount / fromRate
    return usd * toRate
  }

  fun formatUsdRangeInCurrency(
    lowUsd: Double,
    highUsd: Double,
    currencyCode: String,
    uiLocale: Locale,
  ): String {
    val code = currencyCode.uppercase(Locale.US)
    val rate = usdRates[code] ?: return "$${lowUsd.toInt()} – $${highUsd.toInt()} USD (no FX rate for $code)"
    val lowVal = lowUsd * rate
    val highVal = highUsd * rate
    return if (kotlin.math.abs(lowVal - highVal) < 1.0) {
      formatMoney(lowVal, code, uiLocale)
    } else {
      "${formatMoney(lowVal, code, uiLocale)} – ${formatMoney(highVal, code, uiLocale)}"
    }
  }

  fun formatMoney(amount: Double, currencyCode: String, uiLocale: Locale): String {
    return try {
      val curr = Currency.getInstance(currencyCode.uppercase(Locale.US))
      val nf = NumberFormat.getCurrencyInstance(uiLocale)
      nf.currency = curr
      nf.maximumFractionDigits = if (amount >= 100.0) 0 else 2
      nf.format(amount)
    } catch (_: Exception) {
      String.format(Locale.US, "%.2f %s", amount, currencyCode.uppercase(Locale.US))
    }
  }

  fun flagEmojiForCountry(countryCode: String): String {
    if (countryCode.length != 2) return countryCode
    val c0 = countryCode[0].uppercaseChar()
    val c1 = countryCode[1].uppercaseChar()
    if (c0 !in 'A'..'Z' || c1 !in 'A'..'Z') return countryCode
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
      val first = 0x1F1E6 + (c0 - 'A')
      val second = 0x1F1E6 + (c1 - 'A')
      String(Character.toChars(first)) + String(Character.toChars(second))
    } else {
      "[$c0$c1]"
    }
  }
}
