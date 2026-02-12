package com.mobileoptima.cometchat_ui_test.fcm.ui.activity

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationManagerCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.mobileoptima.cometchat_ui_test.R
import com.mobileoptima.cometchat_ui_test.core.CometChatManager
import com.mobileoptima.cometchat_ui_test.fcm.utils.AppConstants

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_splash)
        CometChatManager(this)
        handleDeepLinking()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun handleDeepLinking() {
        NotificationManagerCompat.from(this)
            .cancel(AppConstants.FCMConstants.NOTIFICATION_GROUP_SUMMARY_ID)

        val notificationType = intent.getStringExtra(AppConstants.FCMConstants.NOTIFICATION_TYPE)
        val notificationPayload = intent.getStringExtra(AppConstants.FCMConstants.NOTIFICATION_PAYLOAD)

        startActivity(
            Intent(this, HomeActivity::class.java).apply {
                putExtra(AppConstants.FCMConstants.NOTIFICATION_TYPE, notificationType)
                putExtra(AppConstants.FCMConstants.NOTIFICATION_PAYLOAD, notificationPayload)
            }
        )
        finish()
    }
}