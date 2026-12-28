package com.installeryz.app.di

import org.koin.dsl.module

/** Application-level DI module combining all module definitions. */
val AppDIModule = module {
    include(CoreDIModule)
    // Feature and installer DI modules are included here as they are implemented
}
