package id.minion.di.module

import id.minion.i18n.Localizer
import org.koin.dsl.module

/**
 * Koin module providing the [Localizer] used to resolve response messages by request locale.
 */
val localizationModule = module {
    single { Localizer() }
}
