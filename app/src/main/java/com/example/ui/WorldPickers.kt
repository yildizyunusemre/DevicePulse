package com.example.ui

import android.app.AlertDialog
import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.example.model.AppLanguage
import com.example.model.WorldCurrency
import java.util.Locale

object WorldPickers {

  fun showLanguagePicker(
    context: Context,
    current: AppLanguage,
    palette: LunaPalette,
    typefaces: LunaTypefaces,
    onSelected: (AppLanguage) -> Unit,
    onExploreAllIso: () -> Unit,
  ) {
    val container = LinearLayout(context).apply {
      orientation = LinearLayout.VERTICAL
      setBackgroundColor(palette.surfaceLow)
      setPadding(context.dpPx(16f).toInt(), context.dpPx(12f).toInt(), context.dpPx(16f).toInt(), context.dpPx(8f).toInt())
    }

    val scroll = ScrollView(context).apply {
      layoutParams = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        context.dpPx(340f).toInt(),
      )
    }

    val listLayout = LinearLayout(context).apply {
      orientation = LinearLayout.VERTICAL
    }
    scroll.addView(listLayout)
    container.addView(scroll)

    val dialog = AlertDialog.Builder(context)
      .setTitle(
        if (current == AppLanguage.TR) "Uygulama Dili (14 Tam Çeviri)" else "App Language (14 Full Translations)"
      )
      .setView(container)
      .setNeutralButton(
        if (current == AppLanguage.TR) "Tüm Diller (184+)" else "All ISO Languages (184+)"
      ) { _, _ -> onExploreAllIso() }
      .setNegativeButton(
        if (current == AppLanguage.TR) "Kapat" else "Close",
        null,
      )
      .create()

    AppLanguage.values().forEach { lang ->
      val active = lang == current
      val btn = Button(context).apply {
        text = "${lang.badge}  •  ${lang.displayName}"
        textSize = 14f
        isAllCaps = false
        gravity = Gravity.LEFT or Gravity.CENTER_VERTICAL
        typeface = if (active) typefaces.display else typefaces.body
        setTextColor(if (active) palette.onPrimary else palette.textPrimary)
        background =
          roundedDrawable(
            context,
            if (active) palette.primary else palette.surfaceContainer,
            10f,
            if (active) null else palette.outline,
            1f,
          )
        minHeight = context.dpPx(48f).toInt()
        setPadding(context.dpPx(14f).toInt(), 0, context.dpPx(14f).toInt(), 0)
        val lp = LinearLayout.LayoutParams(
          LinearLayout.LayoutParams.MATCH_PARENT,
          LinearLayout.LayoutParams.WRAP_CONTENT,
        )
        lp.bottomMargin = context.dpPx(6f).toInt()
        layoutParams = lp
        setOnClickListener {
          dialog.dismiss()
          onSelected(lang)
        }
      }
      listLayout.addView(btn)
    }

    dialog.show()
  }

  fun showCurrencyPicker(
    context: Context,
    currencies: List<WorldCurrency>,
    currentCode: String,
    lang: AppLanguage,
    palette: LunaPalette,
    typefaces: LunaTypefaces,
    onSelected: (WorldCurrency) -> Unit,
  ) {
    val container = LinearLayout(context).apply {
      orientation = LinearLayout.VERTICAL
      setBackgroundColor(palette.surfaceLow)
      setPadding(context.dpPx(14f).toInt(), context.dpPx(10f).toInt(), context.dpPx(14f).toInt(), context.dpPx(8f).toInt())
    }

    val etSearch = EditText(context).apply {
      hint =
        if (lang == AppLanguage.TR) {
          "Para birimi ara (TRY, USD, EUR, AZN, JPY...)"
        } else {
          "Search currency (USD, TRY, EUR, GBP, JPY...)"
        }
      textSize = 14f
      typeface = typefaces.body
      setTextColor(palette.textPrimary)
      setHintTextColor(palette.textSecondary)
      background = roundedDrawable(context, palette.surfaceContainer, 10f, palette.outline, 1f)
      minHeight = context.dpPx(48f).toInt()
      setPadding(context.dpPx(12f).toInt(), 0, context.dpPx(12f).toInt(), 0)
      isSingleLine = true
      val lp = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT,
      )
      lp.bottomMargin = context.dpPx(8f).toInt()
      layoutParams = lp
    }
    container.addView(etSearch)

    val scroll = ScrollView(context).apply {
      layoutParams = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        context.dpPx(320f).toInt(),
      )
    }
    val listLayout = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
    scroll.addView(listLayout)
    container.addView(scroll)

    val dialog = AlertDialog.Builder(context)
      .setTitle(
        if (lang == AppLanguage.TR) {
          "Para Birimi Seç (${currencies.size})"
        } else {
          "Select Currency (${currencies.size})"
        }
      )
      .setView(container)
      .setNegativeButton(if (lang == AppLanguage.TR) "Kapat" else "Close", null)
      .create()

    fun renderRows(query: String) {
      listLayout.removeAllViews()
      val q = query.trim().lowercase(Locale.US)
      val filtered =
        currencies.filter { c ->
          q.isEmpty() ||
            c.code.lowercase(Locale.US).contains(q) ||
            c.displayName.lowercase(Locale.US).contains(q) ||
            c.symbol.lowercase(Locale.US).contains(q)
        }.take(90)

      filtered.forEach { curr ->
        val active = curr.code.equals(currentCode, ignoreCase = true)
        val rateText =
          curr.unitsPerUsd?.let { String.format(Locale.US, " • 1 USD ≈ %.2f", it) } ?: ""
        val btn = Button(context).apply {
          text = "${curr.code} (${curr.symbol}) — ${curr.displayName}$rateText"
          textSize = 13f
          isAllCaps = false
          gravity = Gravity.LEFT or Gravity.CENTER_VERTICAL
          typeface = if (active) typefaces.display else typefaces.body
          setTextColor(if (active) palette.onMint else palette.textPrimary)
          background =
            roundedDrawable(
              context,
              if (active) palette.restMint else palette.surfaceContainer,
              10f,
              if (active) null else palette.outline,
              1f,
            )
          minHeight = context.dpPx(48f).toInt()
          setPadding(context.dpPx(12f).toInt(), context.dpPx(6f).toInt(), context.dpPx(12f).toInt(), context.dpPx(6f).toInt())
          val lp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
          )
          lp.bottomMargin = context.dpPx(6f).toInt()
          layoutParams = lp
          setOnClickListener {
            dialog.dismiss()
            onSelected(curr)
          }
        }
        listLayout.addView(btn)
      }
    }

    etSearch.addTextChangedListener(
      object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
          renderRows(s?.toString() ?: "")
        }
        override fun afterTextChanged(s: Editable?) {}
      }
    )

    renderRows("")
    dialog.show()
  }
}
