package com.pulsevault.data.export

import android.content.Context
import com.pulsevault.data.db.HeartRateLog
import com.pulsevault.data.db.StepLog
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
import java.security.SecureRandom

class DataExporter(private val context: Context) {
    fun exportEncrypted(heartRateLogs: List<HeartRateLog>, stepLogs: List<StepLog>, passphrase: String): File {
        val root = JSONObject()
        val hrArray = JSONArray()
        heartRateLogs.forEach {
            val obj = JSONObject()
            obj.put("bpm", it.bpm)
            obj.put("timestamp", it.timestamp)
            hrArray.put(obj)
        }
        root.put("heart_rate", hrArray)

        val stepArray = JSONArray()
        stepLogs.forEach {
            val obj = JSONObject()
            obj.put("steps", it.steps)
            obj.put("timestamp", it.timestamp)
            stepArray.put(obj)
        }
        root.put("step_logs", stepArray)

        // Securely derive key using PBKDF2
        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)
        val spec = PBEKeySpec(passphrase.toCharArray(), salt, 10000, 256)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val secret = factory.generateSecret(spec)
        val key = SecretKeySpec(secret.encoded, "AES")

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val iv = ByteArray(12)
        SecureRandom().nextBytes(iv)
        val gcmSpec = GCMParameterSpec(128, iv)
        cipher.init(Cipher.ENCRYPT_MODE, key, gcmSpec)
        val encryptedData = cipher.doFinal(root.toString().toByteArray())
        
        val finalData = salt + iv + encryptedData

        val file = File(context.cacheDir, "pulsevault_export.enc")
        file.writeBytes(finalData)
        return file
    }
}
