package com.vamvisions.verbeclair.feature.verbdetails.di

import com.vamvisions.verbeclair.feature.verbdetails.presentation.VerbDetailsViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** One ViewModel for the screen; it is told the verb's slug with `VerbDetailsAction.OnOpenVerb`. */
val verbDetailsPresentationModule =
    module {
        viewModelOf(::VerbDetailsViewModel)
    }
