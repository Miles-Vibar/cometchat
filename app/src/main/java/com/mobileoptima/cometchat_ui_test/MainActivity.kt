package com.mobileoptima.cometchat_ui_test

import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.mobileoptima.cometchat_ui_test.fcm.voip.CometChatVoIP
import com.google.gson.Gson
import com.mobileoptima.cometchat_ui_test.core.CometChatManager
import com.mobileoptima.cometchat_ui_test.fcm.fcm.FCMMessageDTO
import com.mobileoptima.cometchat_ui_test.fcm.utils.AppConstants
import com.mobileoptima.cometchat_ui_test.fcm.utils.AppUtils
import com.mobileoptima.cometchat_ui_test.fcm.utils.MyApplication
import com.mobileoptima.cometchat_ui_test.fcm.voip.interfaces.VoIPPermissionListener
import com.mobileoptima.cometchat_ui_test.fcm.voip.model.CometChatVoIPError
import com.mobileoptima.cometchat_ui_test.fcm.voip.utils.CometChatVoIPConstant

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
//        setContentView(R.layout.activity_main)
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
//            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
//            insets
//        }
        CometChatManager(this)
//    }
        AppUtils.requestNotificationPermission(this)
        configureVoIP()
        handleDeepLinking() // open chats based on NOTIFICATION_TYPE/NOTIFICATION_PAYLOAD
    }

    private fun configureVoIP() {
        CometChatVoIP.init(this, applicationInfo.loadLabel(packageManager).toString())
        launchVoIP()
    }

    private fun launchVoIP() {
        if (!CometChatVoIP.hasReadPhoneStatePermission(this)) {
            CometChatVoIP.requestReadPhoneStatePermission(this, CometChatVoIPConstant.PermissionCode.READ_PHONE_STATE)
            return
        }
        if (!CometChatVoIP.hasManageOwnCallsPermission(this)) {
            CometChatVoIP.requestManageOwnCallsPermission(this, CometChatVoIPConstant.PermissionCode.MANAGE_OWN_CALLS)
            return
        }
        if (!CometChatVoIP.hasAnswerPhoneCallsPermission(this)) {
            CometChatVoIP.requestAnswerPhoneCallsPermission(this, CometChatVoIPConstant.PermissionCode.ANSWER_PHONE_CALLS)
            return
        }
        CometChatVoIP.hasEnabledPhoneAccountForVoIP(this, object : VoIPPermissionListener {
            override fun onPermissionsGranted() { /* ready for call pushes */ }
            override fun onPermissionsDenied(error: CometChatVoIPError?) {
                CometChatVoIP.alertDialogForVoIP(this@MainActivity)
            }
        })
    }

    override fun onRequestPermissionsResult(reqCode: Int, permissions: Array<String>, results: IntArray) {
        super.onRequestPermissionsResult(reqCode, permissions, results)
        when (reqCode) {
            AppUtils.PushNotificationPermissionCode -> if (granted(results)) {
                CometChatVoIP.requestPhoneStatePermissions(this, CometChatVoIPConstant.PermissionCode.READ_PHONE_STATE)
            }
            CometChatVoIPConstant.PermissionCode.READ_PHONE_STATE -> if (granted(results)) {
                if (CometChatVoIP.hasManageOwnCallsPermission(this)) {
                    CometChatVoIP.requestAnswerPhoneCallsPermissions(this, CometChatVoIPConstant.PermissionCode.ANSWER_PHONE_CALLS)
                } else {
                    CometChatVoIP.requestManageOwnCallsPermissions(this, CometChatVoIPConstant.PermissionCode.MANAGE_OWN_CALLS)
                }
            }
            CometChatVoIPConstant.PermissionCode.MANAGE_OWN_CALLS -> if (granted(results)) {
                CometChatVoIP.requestAnswerPhoneCallsPermissions(this, CometChatVoIPConstant.PermissionCode.ANSWER_PHONE_CALLS)
            }
            CometChatVoIPConstant.PermissionCode.ANSWER_PHONE_CALLS -> if (granted(results)) {
                launchVoIP()
            }
        }
    }

    private fun granted(results: IntArray) =
        results.isNotEmpty() && results[0] == PackageManager.PERMISSION_GRANTED

    // Deep link from notification payload to Chats
    private fun handleDeepLinking() {
        val type = intent.getStringExtra(AppConstants.FCMConstants.NOTIFICATION_TYPE)
        val payload = intent.getStringExtra(AppConstants.FCMConstants.NOTIFICATION_PAYLOAD) ?: return
        if (type == AppConstants.FCMConstants.NOTIFICATION_TYPE_MESSAGE) {
            val fcmMessageDTO = Gson().fromJson(payload, FCMMessageDTO::class.java)
            // Set currentOpenChatId to suppress notifications for the open chat
            MyApplication.currentOpenChatId = if (fcmMessageDTO.receiverType == "user") {
                fcmMessageDTO.sender
            } else fcmMessageDTO.receiver
        }
    }
}