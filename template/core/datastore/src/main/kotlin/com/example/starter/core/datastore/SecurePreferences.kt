package com.example.starter.core.datastore

import javax.inject.Qualifier

/** The encrypted `secure_prefs` DataStore behind [SecureStore]. Read and write it through [SecureStore]. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SecurePreferences
