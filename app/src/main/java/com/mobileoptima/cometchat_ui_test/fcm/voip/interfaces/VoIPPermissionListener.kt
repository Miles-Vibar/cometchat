package com.mobileoptima.cometchat_ui_test.fcm.voip.interfaces

import com.mobileoptima.cometchat_ui_test.fcm.voip.model.CometChatVoIPError

interface VoIPPermissionListener {
    fun onPermissionsGranted()

    fun onPermissionsDenied(error: CometChatVoIPError?)
}
