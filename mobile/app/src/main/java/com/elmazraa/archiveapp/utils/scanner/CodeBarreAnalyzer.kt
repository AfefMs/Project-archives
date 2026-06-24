package com.elmazraa.archiveapp.utils.scanner

import android.annotation.SuppressLint
import android.util.Log
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage

class CodeBarreAnalyzer(
    private val onCodeBarreDetected: (String) -> Unit
) : ImageAnalysis.Analyzer {

    private val TAG = "CodeBarreAnalyzer"

    private val scanner = BarcodeScanning.getClient(
        BarcodeScannerOptions.Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_CODE_128  // Format EL MAZRAA uniquement
            )
            .build()
    )

    /**
     * 🎯 Vérifie si le code respecte le format EL MAZRAA
     * Format attendu : ARC-{date}-{id}-{counter}
     * Exemple valide : ARC-05-04-2026-0019-03
     */
    private fun isValidElMazraaCode(code: String): Boolean {
        // Doit commencer par ARC-
        if (!code.startsWith("ARC-")) return false

        // Doit contenir uniquement caractères valides : lettres, chiffres, tirets
        if (!code.matches(Regex("^ARC-[0-9-]+$"))) return false

        // Longueur minimale (ex: ARC-XX-XX-XXXX-XXXX-XX = 22 chars)
        if (code.length < 15) return false

        return true
    }

    @SuppressLint("UnsafeOptInUsageError")
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image

        if (mediaImage == null) {
            imageProxy.close()
            return
        }

        val image = InputImage.fromMediaImage(
            mediaImage,
            imageProxy.imageInfo.rotationDegrees
        )

        scanner.process(image)
            .addOnSuccessListener { codesBarres ->
                if (codesBarres.isNotEmpty()) {
                    Log.d(TAG, "📊 ${codesBarres.size} code(s) détecté(s)")

                    // 🎯 Filtrer SEULEMENT les codes EL MAZRAA VALIDES
                    val codeValide = codesBarres
                        .mapNotNull { it.rawValue }
                        .firstOrNull { isValidElMazraaCode(it) }

                    if (codeValide != null) {
                        Log.d(TAG, "✅ Code EL MAZRAA valide: $codeValide")
                        onCodeBarreDetected(codeValide)
                    } else {
                        // Tous les codes détectés sont corrompus, on ignore
                        codesBarres.forEach { barcode ->
                            Log.d(TAG, "   ⚠️ Code rejeté (corrompu): '${barcode.rawValue}'")
                        }
                    }
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "❌ Erreur ML Kit: ${e.message}")
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    }
}