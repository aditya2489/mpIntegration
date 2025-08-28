package com.sample.capturear.userinterface

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.clevertap.android.sdk.CleverTapAPI
import com.mparticle.MPEvent
import com.mparticle.MParticle
import com.mparticle.identity.IdentityApiRequest
import com.sample.capturear.R
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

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
        cleverTapDefaultInstance =
            CleverTapAPI.getDefaultInstance(applicationContext)
        cleverTapDefaultInstance = (this.application as MApplication).getCTInstance()
        cleverTapDefaultInstance!!.enableDeviceNetworkInfoReporting(true)
        getAllViewsInitialised()
        mainScope.launch {
            delay(2000)
            passMPIDAnonymous()
        }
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
}