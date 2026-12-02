package com.solhelper.app.vision

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

/** OCR helper only. It deliberately does not guess exact suits or hidden cards. */
object CardTextReader {
    data class Candidate(val text:String,val confidence:Float,val needsReview:Boolean=true)
    fun read(bitmap:Bitmap,onResult:(List<Candidate>)->Unit) {
        val recognizer=TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        recognizer.process(InputImage.fromBitmap(bitmap,0)).addOnSuccessListener { result ->
            val candidates=result.textBlocks.flatMap { block -> block.lines.map { line -> Candidate(line.text,line.confidence ?: 0f) } }
            onResult(candidates)
        }.addOnFailureListener { onResult(emptyList()) }.addOnCompleteListener { recognizer.close() }
    }
}
