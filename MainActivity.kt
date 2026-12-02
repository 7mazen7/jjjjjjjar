package com.solhelper.app

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.BroadcastReceiver
import android.content.IntentFilter
import android.os.Build
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.solhelper.app.capture.ScreenCaptureService

class MainActivity:AppCompatActivity(){
    private val requestCapture=701
    private val ocrReceiver=object:BroadcastReceiver(){ override fun onReceive(context:Context?,intent:Intent?){ val text=intent?.getStringExtra("text").orEmpty(); if(text.isNotBlank()) status.text="نصوص OCR المرشحة (تحتاج مراجعة): $text" } }
    private lateinit var status:TextView
    override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState)
        val filter=IntentFilter("com.solhelper.app.OCR_RESULT"); registerOcrReceiver(filter)
        val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(24,36,24,24);gravity=Gravity.CENTER_HORIZONTAL}
        root.addView(TextView(this).apply{text="SolHelper";textSize=30f;setTextColor(0xff103d2d);gravity=Gravity.CENTER})
        root.addView(TextView(this).apply{text="مساعد Solitaire يعمل محلياً دون API Key";textSize=16f;gravity=Gravity.CENTER;setPadding(0,12,0,24)})
        status=TextView(this).apply{text="الحالة: لم يبدأ التقاط الشاشة.";textSize=15f;setPadding(0,12,0,20)};root.addView(status)
        root.addView(Button(this).apply{text="السماح بالتقاط الشاشة";setOnClickListener{val mgr=getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager;startActivityForResult(mgr.createScreenCaptureIntent(),requestCapture)}})
        root.addView(Button(this).apply{text="إعداد خدمة Accessibility";setOnClickListener{startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))}})
        root.addView(Button(this).apply{text="إيقاف الالتقاط";setOnClickListener{stopService(Intent(this@MainActivity,ScreenCaptureService::class.java));status.text="الحالة: تم إيقاف الالتقاط."}})
        root.addView(TextView(this).apply{text="تنبيه: OCR الحالي يقرأ النصوص المرشحة فقط. لا يعتبر ذلك تعرفاً موثوقاً على الرمز أو حالة اللعبة. لا توجد نقرات تلقائية حتى يتم التحقق من اللوحة والحركة.";textSize=13f;setPadding(0,24,0,0)})
        setContentView(root)
    }
    @Suppress("DEPRECATION") private fun registerOcrReceiver(filter:IntentFilter){ if(Build.VERSION.SDK_INT>=33) registerReceiver(ocrReceiver,filter,Context.RECEIVER_NOT_EXPORTED) else registerReceiver(ocrReceiver,filter) }
    override fun onDestroy(){ unregisterReceiver(ocrReceiver); super.onDestroy() }
    @Deprecated("Deprecated in Android API but still supported") override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?){super.onActivityResult(requestCode,resultCode,data);if(requestCode==requestCapture && resultCode==Activity.RESULT_OK && data!=null){val i=Intent(this,ScreenCaptureService::class.java).putExtra("resultCode",resultCode).putExtra("data",data);ContextCompat.startForegroundService(this,i);status.text="الحالة: تمت الموافقة وبدأت خدمة التقاط الشاشة."}}
}
