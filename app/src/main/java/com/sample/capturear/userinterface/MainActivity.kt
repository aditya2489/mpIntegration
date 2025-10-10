package com.sample.capturear.userinterface

import android.annotation.SuppressLint
import android.app.NotificationManager
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.clevertap.android.sdk.CleverTapAPI
import com.clevertap.android.sdk.PushPermissionResponseListener
import com.clevertap.android.sdk.inapp.CTLocalInApp
import com.mparticle.MPEvent
import com.mparticle.MParticle
import com.mparticle.identity.IdentityApiRequest
import com.sample.capturear.R
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() ,PushPermissionResponseListener{

    var idt : EditText? = null
    var email : EditText? = null
    var eventname : EditText? = null
    var login : Button? = null
    var update : Button? = null
    var logout : Button? = null
    var pushEvent : Button? = null
    var cleverTapDefaultInstance: CleverTapAPI? = null
    private val mainScope = MainScope()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        CleverTapAPI.setDebugLevel(CleverTapAPI.LogLevel.VERBOSE)
        cleverTapDefaultInstance = CleverTapAPI.getDefaultInstance(applicationContext)
        cleverTapDefaultInstance = (this.application as MApplication).getCTInstance()
        cleverTapDefaultInstance!!.enableDeviceNetworkInfoReporting(true)
        cleverTapDefaultInstance!!.registerPushPermissionNotificationResponseListener(this)

        getAllViewsInitialised()
        mainScope.launch {
            delay(4000)
            passMPIDAnonymous()
        }
        startHandler()
    }

    private fun passMPIDAnonymous() {
        try{
            Log.d("mPID at Launch ", getCurrentMPId())
            cleverTapLogin(getCurrentMPId())
        }
        catch (e : Exception){
            Log.e("Exception ---- ",e.localizedMessage!!)
        }
    }

    private fun getCurrentMPId() : String
    {
        return ""+MParticle.getInstance()?.Identity()?.currentUser!!.id
    }
    private fun getAllViewsInitialised() {
        idt = findViewById(R.id.editTextText)
        email = findViewById(R.id.editTextText3)
        eventname = findViewById(R.id.editTextText4)
        login = findViewById(R.id.button)
        update = findViewById(R.id.button2)
        logout = findViewById(R.id.button4)
        pushEvent = findViewById(R.id.button3)

        login!!.setOnClickListener {
            mParticleLogin()
        }

        logout!!.setOnClickListener {
            MParticle.getInstance()!!.Identity().logout().addSuccessListener {
                Log.d("After MPLogout -----", getCurrentMPId())
                cleverTapLogin(getCurrentMPId())
            }
        }

        pushEvent!!.setOnClickListener {
            val customAttributes: MutableMap<String, String> = HashMap()
            customAttributes["type"] = "MPTesting"
            val event = MPEvent.Builder(eventname!!.text.toString(), MParticle.EventType.Navigation)
                .customAttributes(customAttributes)
                .build()
            MParticle.getInstance()?.logEvent(event)
        }
    }

    private fun mParticleLogin(){
        try{
            val identityRequest = IdentityApiRequest.withEmptyUser()
                .email(email!!.text.toString())
                .customerId(idt!!.text.toString())
                .build()
            MParticle.getInstance()!!.Identity().login(identityRequest).addSuccessListener {
                Log.d("After MPLogin -----", getCurrentMPId())
                cleverTapLogin(getCurrentMPId())
            }
        }
        catch (e : Exception){
            Log.e("Exception ---- ",e.localizedMessage!!)
        }
    }

    private fun cleverTapLogin(id:String){
        try{
            val profileUpdate = HashMap<String, Any>()
            profileUpdate["Identity"] = ""+id
            cleverTapDefaultInstance!!.onUserLogin(profileUpdate)
            Log.d("After onUserLogin -----" , getCurrentMPId());
        }
        catch (e : Exception){
            Log.e("Exception ---- ",e.localizedMessage!!)
        }
    }

    private fun logAnEvent() {
        MParticle.getInstance()?.logScreen("MainS")
        val customAttributes: MutableMap<String, String> = HashMap()
        customAttributes["type"] = "CTTesting"
        val event = MPEvent.Builder("TestCTEvent1", MParticle.EventType.Navigation)
            .customAttributes(customAttributes)
            .build()
        MParticle.getInstance()?.logEvent(event)
    }

    override fun onPushPermissionResponse(accepted: Boolean) {

        if (accepted) {
            setupPushNotifications()
        }
    }

    private fun setupPushNotifications() {
        try {
            if (cleverTapDefaultInstance != null) {
                CleverTapAPI.createNotificationChannelGroup(
                    applicationContext,
                    "1234",
                    "CleverTapPush"
                )
                CleverTapAPI.createNotificationChannel(
                    applicationContext,
                    "ch111",
                    "CT-Push",
                    "Test-Notifications",
                    NotificationManager.IMPORTANCE_MAX,
                    "1234",
                    true
                )
            }
        } catch (e: Exception) {
            Toast.makeText(this, R.string.channel_not_created, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        cleverTapDefaultInstance?.unregisterPushPermissionNotificationResponseListener(this)

    }

    @OptIn(DelicateCoroutinesApi::class)
    private fun startHandler() {
        GlobalScope.launch(Dispatchers.Main) {
            delay(200)
            checkAndRequestPushPermission()
        }
    }
    @SuppressLint("RestrictedApi")
    private fun checkAndRequestPushPermission() {

        if (null != cleverTapDefaultInstance) {
            if (cleverTapDefaultInstance!!.isPushPermissionGranted) {
                setupPushNotifications()
            } else {
                val builder = CTLocalInApp.builder()
                    .setInAppType(CTLocalInApp.InAppType.ALERT)
                    .setTitleText("Get Notified")
                    .setMessageText("Enable Notification permission")
                    .followDeviceOrientation(true)
                    .setPositiveBtnText("Allow")
                    .setNegativeBtnText("Cancel")
                    .setFallbackToSettings(true)
                    .build()
                cleverTapDefaultInstance!!.promptPushPrimer(builder)
            }
        }

    }
}