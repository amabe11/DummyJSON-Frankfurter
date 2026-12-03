package com.upb.exploradormercado.data.remote

/** Una sola instancia de Retrofit por cada baseUrl. Las dos deben terminar en "/". */
object RetrofitClient {

    private const val URL_DUMMYJSON = "https://dummyjson.com/"
    private const val URL_FRANKFURTER = "https://api.frankfurter.dev/v2/"

    val productosApi: DummyJsonService by lazy {
        FabricaRetrofit.crear(URL_DUMMYJSON).create(DummyJsonService::class.java)
    }

    val cambioApi: FrankfurterService by lazy {
        FabricaRetrofit.crear(URL_FRANKFURTER).create(FrankfurterService::class.java)
    }
}
