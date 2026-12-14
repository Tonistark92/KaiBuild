package tech.techouse.kaibuild.core.presentation.utils

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.net.toUri

fun openLink(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, url.toUri())

    try {
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "No browser application found", Toast.LENGTH_SHORT).show()
    }
}

fun sendEmail(context: Context, to: String) {
    val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = "mailto:".toUri()
        putExtra(Intent.EXTRA_EMAIL, arrayOf(to))
    }

    try {
        context.startActivity(Intent.createChooser(intent, "Choose an Email Client"))
    } catch (e: Exception) {
        Toast.makeText(context, "No email application found", Toast.LENGTH_SHORT).show()
    }
}
