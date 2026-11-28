package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object WhatsAppLauncher {

    fun normalizePhoneNumber(rawPhone: String): String {
        val digitsOnly = rawPhone.filter { it.isDigit() }
        if (digitsOnly.isEmpty()) return ""
        return when {
            digitsOnly.startsWith("0") -> "62" + digitsOnly.drop(1)
            else -> digitsOnly
        }
    }

    fun openWhatsApp(
        context: Context,
        message: String,
        phoneNumber: String = "",
    ): Boolean {
        val cleanPhone = normalizePhoneNumber(phoneNumber)
        val encodedMessage = Uri.encode(message.trim())

        val appUriString = buildString {
            append("whatsapp://send?text=")
            append(encodedMessage)
            if (cleanPhone.isNotEmpty()) {
                append("&phone=")
                append(cleanPhone)
            }
        }
        val appUri = Uri.parse(appUriString)

        // 1. Try native WhatsApp / WhatsApp Business deep link
        for (pkg in listOf("com.whatsapp", "com.whatsapp.w4b", null)) {
            val intent = Intent(Intent.ACTION_VIEW, appUri).apply {
                if (pkg != null) setPackage(pkg)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (tryStartActivity(context, intent)) {
                return true
            }
        }

        // 2. Try ACTION_SEND directly to WhatsApp if no phone target was specified
        if (cleanPhone.isEmpty()) {
            for (pkg in listOf("com.whatsapp", "com.whatsapp.w4b")) {
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, message.trim())
                    setPackage(pkg)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                if (tryStartActivity(context, sendIntent)) {
                    return true
                }
            }
        }

        // 3. Universal wa.me link fallback (works in browser or WhatsApp handler)
        val waMeUrl = if (cleanPhone.isNotEmpty()) {
            "https://wa.me/$cleanPhone?text=$encodedMessage"
        } else {
            "https://wa.me/?text=$encodedMessage"
        }
        val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(waMeUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (tryStartActivity(context, webIntent)) {
            return true
        }

        Toast.makeText(
            context,
            "Tidak dapat membuka WhatsApp di perangkat ini.",
            Toast.LENGTH_SHORT,
        ).show()
        return false
    }

    private fun tryStartActivity(context: Context, intent: Intent): Boolean {
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: Exception) {
            false
        }
    }
}
