package pe.inicteluni.appalta2.network

import pe.inicteluni.appalta2.BuildConfig

object GeoMapConfig {

    val API_BASE_URL: String
        get() = BuildConfig.API_BASE_URL

    val TITILER_BASE_URL: String
        get() = BuildConfig.TITILER_BASE_URL
}