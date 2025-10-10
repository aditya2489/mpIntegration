package com.sample.capturear.userinterface

import android.annotation.SuppressLint
import android.app.Application
import com.clevertap.android.sdk.ActivityLifecycleCallback
import com.clevertap.android.sdk.CleverTapAPI
import com.mparticle.MParticle
import com.mparticle.MParticleOptions

class MApplication : Application() {

    private var cleverTapDefaultInstance: CleverTapAPI? = null

    @SuppressLint("MParticleInitialization")
    override fun onCreate() {

        ActivityLifecycleCallback.register(this)
        val options = MParticleOptions.builder(this)
            .credentials("us1-334c8c9d5a8f7946856026ebd850c0cf", "H8k3U-mULqVm9shd1YxPZC-vzKZ50U3icEo6R48eJA2lNPzBafzWsIbewRIYJrC6")
            .environment(MParticle.Environment.Development)
            .logLevel(MParticle.LogLevel.VERBOSE)
            .build()
        MParticle.start(options)

        /*MParticleHelper.getInstance().init(
            context = this,
            apiKey = "us1-334c8c9d5a8f7946856026ebd850c0cf",
            apiSecret = "H8k3U-mULqVm9shd1YxPZC-vzKZ50U3icEo6R48eJA2lNPzBafzWsIbewRIYJrC6"
        )*/
        //setCTInstance()
        super.onCreate()
    }

    fun setCTInstance() {
        this.cleverTapDefaultInstance = CleverTapAPI.getDefaultInstance(this)
    }
    fun getCTInstance(): CleverTapAPI {
        return cleverTapDefaultInstance!!
    }
}