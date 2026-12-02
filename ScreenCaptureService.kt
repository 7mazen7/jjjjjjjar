package com.solhelper.app.capture

import android.app.*
import android.content.Intent
import android.graphics.Bitmap
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.*
import com.solhelper.app.vision.CardTextReader
import androidx.core.app.NotificationCompat

class ScreenCaptureService: Service() {
    private var projection:MediaProjection?=null; private var display:VirtualDisplay?=null; private var reader:ImageReader?=null
    override fun onBind(intent:Intent?)=null
    override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int {
        createChannel(); startForeground(41, NotificationCompat.Builder(this,"capture").setSmallIcon(com.solhelper.app.R.drawable.ic_solhelper).setContentTitle("SolHelper").setContentText("التقاط الشاشة بموافقتك").build())
        val code=intent?.getIntExtra("resultCode",0) ?: 0; val data=androidx.core.content.IntentCompat.getParcelableExtra(intent, "data", Intent::class.java)
        if(data!=null){ val mgr=getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager; projection=mgr.getMediaProjection(code,data); val dm=resources.displayMetrics; reader=ImageReader.newInstance(dm.widthPixels,dm.heightPixels,android.graphics.PixelFormat.RGBA_8888,2); display=projection?.createVirtualDisplay("SolHelperCapture",dm.widthPixels,dm.heightPixels,dm.densityDpi,DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,reader?.surface,null,null); reader?.setOnImageAvailableListener({ src -> val img=src.acquireLatestImage() ?: return@setOnImageAvailableListener; try { val plane=img.planes[0]; val bmp=Bitmap.createBitmap(plane.rowStride/plane.pixelStride,img.height,Bitmap.Config.ARGB_8888); bmp.copyPixelsFromBuffer(plane.buffer); val cropped=Bitmap.createBitmap(bmp,0,0,dm.widthPixels,dm.heightPixels); CardTextReader.read(cropped) { candidates -> sendBroadcast(Intent("com.solhelper.app.OCR_RESULT").setPackage(packageName).putExtra("text",candidates.joinToString(" | "){it.text})) } } finally { img.close() } },Handler(Looper.getMainLooper())) }
        return START_NOT_STICKY
    }
    fun captureOnce(callback:(Bitmap?)->Unit){ val img=reader?.acquireLatestImage(); if(img==null){callback(null);return}; val p=img.planes[0]; val buf=p.buffer; val px=p.pixelStride; val row=p.rowStride; val bmp=Bitmap.createBitmap(row/px,img.height,Bitmap.Config.ARGB_8888); bmp.copyPixelsFromBuffer(buf); img.close(); callback(Bitmap.createBitmap(bmp,0,0,resources.displayMetrics.widthPixels,resources.displayMetrics.heightPixels)) }
    private fun createChannel(){ if(Build.VERSION.SDK_INT>=26){val nm=getSystemService(NOTIFICATION_SERVICE) as NotificationManager; nm.createNotificationChannel(NotificationChannel("capture","Screen capture",NotificationManager.IMPORTANCE_LOW))} }
    override fun onDestroy(){display?.release();reader?.close();projection?.stop();super.onDestroy()}
}
