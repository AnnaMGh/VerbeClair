package com.vamvisions.verbeclair.core.data.di

import org.koin.core.module.Module

/** Binds [PlatformPaths], the resource file opener and the form speaker of the current platform. */
expect val platformModule: Module
