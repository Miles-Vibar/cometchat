package com.mobileoptima.cometchat_ui_test.core

import android.content.Context
import android.content.Intent
import android.util.Log
import com.cometchat.chat.core.AppSettings
import com.cometchat.chat.core.CometChat
import com.cometchat.chat.exceptions.CometChatException
import com.cometchat.chat.models.User
import com.cometchat.chatuikit.shared.cometchatuikit.CometChatUIKit
import com.cometchat.chatuikit.shared.cometchatuikit.UIKitSettings
import com.mobileoptima.calldialer.core.security.SecurityHelper
import com.mobileoptima.calldialer.core.security.Seed
import com.mobileoptima.cometchat_ui_test.BuildConfig
import com.mobileoptima.cometchat_ui_test.ConversationActivity
import com.mobileoptima.cometchat_ui_test.MainActivity
import com.mobileoptima.cometchat_ui_test.MessageActivity

class CometChatManager(val main: MainActivity) {
    private val authKey = SecurityHelper(Seed.secretKey).decrypt(Seed.authKey)
    private val appSettings = UIKitSettings.UIKitSettingsBuilder()
        .subscribePresenceForAllUsers()
        .setAppId(BuildConfig.COMETCHAT_APP_ID)
        .setRegion(BuildConfig.COMETCHAT_REGION)
        .setAuthKey(authKey)
        .subscribePresenceForAllUsers()
        .setAutoEstablishSocketConnection(true)
        .build()

    init {
        CometChatUIKit.init(
            main,
            appSettings,
            object : CometChat.CallbackListener<String>() {
                override fun onSuccess(p0: String?) {
                    Log.d("CometChat", "Initialization completed successfully: $p0")
                    loginUser()
                }

                override fun onError(p0: CometChatException?) {
                    Log.e("CometChat", "Initialization failed with exception: $p0")
                }
            }
        )
    }

    private fun loginUser() {
        val login = "cometchat-uid-1"
        val chatUser = "cometchat-uid-2"
        CometChatUIKit.login(login, object : CometChat.CallbackListener<User>() {
            override fun onSuccess(user: User) {

                // ✅ Option 1: Launch One-to-One or Group Chat Screen
//                 val intent = Intent(main, MessageActivity::class.java)
//                 intent.putExtra("uid", chatUser)
//                 main.startActivity(intent)

                // ✅ Option 2: Launch Conversation List + Message View (Split-Screen Style)
                 main.startActivity(Intent(main, ConversationActivity::class.java))

                // ✅ Option 3: Launch Tab-Based Chat Experience (Chats, Calls, Users, Groups)
                // main.startActivity(Intent(main, TabbedActivity::class.java))
            }

            override fun onError(e: CometChatException) {
                // Handle login failure (e.g. show error message or retry)
                Log.e("Login", "Login failed: ${e.message}")
            }
        })
    }
}