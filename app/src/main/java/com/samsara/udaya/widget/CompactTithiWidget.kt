package com.samsara.udaya.widget

import androidx.appcompat.app.AppCompatDelegate
import com.samsara.udaya.domain.model.AppLanguage

internal class CompactTithiWidgetReceiver : UdayaBaseWidgetReceiver(WidgetKind.COMPACT_2X2)

internal fun resolveWidgetLanguage(stored: AppLanguage): AppLanguage {
    val appLocales = AppCompatDelegate.getApplicationLocales()
    val tag = appLocales[0]?.language
    return if (!tag.isNullOrBlank()) AppLanguage.fromTag(tag) else stored
}
