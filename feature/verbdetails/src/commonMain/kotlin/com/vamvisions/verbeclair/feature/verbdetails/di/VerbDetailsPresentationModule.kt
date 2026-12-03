package com.vamvisions.verbeclair.feature.verbdetails.di

import com.vamvisions.verbeclair.feature.verbdetails.presentation.VerbDetailsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** The ViewModel takes the verb's slug as its parameter: `parametersOf(slug)`. */
val verbDetailsPresentationModule =
    module {
        viewModel { (slug: String) -> VerbDetailsViewModel(slug, get(), get(), get()) }
    }
