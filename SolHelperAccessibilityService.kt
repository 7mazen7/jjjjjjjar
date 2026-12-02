package com.solhelper.app.accessibility

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Build
import android.view.accessibility.AccessibilityEvent

class SolHelperAccessibilityService:AccessibilityService(){
    override fun onAccessibilityEvent(event:AccessibilityEvent?) {}
    override fun onInterrupt() {}
    /** Called only from the explicit user-approved action in the app. */
    fun tap(x:Float,y:Float,done:(Boolean)->Unit){ val path=Path().apply{moveTo(x,y)}; val gesture=GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(path,0,80)).build(); dispatchGesture(gesture,object:GestureResultCallback(){override fun onCompleted(g:GestureDescription?)=done(true);override fun onCancelled(g:GestureDescription?)=done(false)},null) }
}
