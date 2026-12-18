package com.vamvisions.verbeclair.feature.verbtest.di

import com.vamvisions.verbeclair.feature.verbtest.presentation.VerbTestViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val verbTestPresentationModule =
    module {
        viewModelOf(::VerbTestViewModel)
    }
