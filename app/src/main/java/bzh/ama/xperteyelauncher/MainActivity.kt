package bzh.ama.xperteyelauncher

import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.BufferedReader
import java.io.InputStreamReader

class MainActivity : AppCompatActivity() {

    companion object {
        private const val REQUEST_CODE_WRITE_SETTINGS = 1001
        private const val XPERTEYE_PACKAGE = "bzh.ama.xperteye.vk"
        private const val XPERTEYE_ACTIVITY = "bzh.ama.xperteye.SplashScreenActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Check if we have permission to write settings
        if (Settings.System.canWrite(this)) {
            executeRotationCommandsAndLaunch()
        } else {
            // Request permission
            val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS)
            intent.data = Uri.parse("package:$packageName")
            startActivityForResult(intent, REQUEST_CODE_WRITE_SETTINGS)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_CODE_WRITE_SETTINGS) {
            if (Settings.System.canWrite(this)) {
                executeRotationCommandsAndLaunch()
            } else {
                Toast.makeText(
                    this,
                    "Permission denied. Cannot modify settings.",
                    Toast.LENGTH_LONG
                ).show()
                finish()
            }
        }
    }

    private fun executeRotationCommandsAndLaunch() {
        try {
            // Execute rotation commands
            // Note: These commands may require root or WRITE_SECURE_SETTINGS permission
            executeShellCommand("settings put system user_rotation 3")
            executeShellCommand("settings put system accelerometer_rotation 0")

            Toast.makeText(this, "Rotation settings applied", Toast.LENGTH_SHORT).show()

            // Small delay to ensure settings are applied
            Thread.sleep(500)

            // Launch XpertEye app
            launchXpertEyeApp()

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Error: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
            e.printStackTrace()
        } finally {
            // Close this launcher app
            finish()
        }
    }

    private fun executeShellCommand(command: String): String {
        val process = Runtime.getRuntime().exec(command)
        val reader = BufferedReader(InputStreamReader(process.inputStream))
        val errorReader = BufferedReader(InputStreamReader(process.errorStream))

        val output = StringBuilder()
        var line: String?

        while (reader.readLine().also { line = it } != null) {
            output.append(line).append("\n")
        }

        // Read errors
        val errors = StringBuilder()
        while (errorReader.readLine().also { line = it } != null) {
            errors.append(line).append("\n")
        }

        process.waitFor()

        if (errors.isNotEmpty()) {
            throw RuntimeException("Command error: $errors")
        }

        return output.toString()
    }

    private fun launchXpertEyeApp() {
        try {
            val intent = Intent()
            intent.component = ComponentName(XPERTEYE_PACKAGE, "$XPERTEYE_PACKAGE.$XPERTEYE_ACTIVITY")
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
        } catch (e: Exception) {
            // If specific activity fails, try launching the app's main activity
            Toast.makeText(
                this,
                "Launching XpertEye app (fallback)...",
                Toast.LENGTH_SHORT
            ).show()

            val intent = packageManager.getLaunchIntentForPackage(XPERTEYE_PACKAGE)
            if (intent != null) {
                startActivity(intent)
            } else {
                Toast.makeText(
                    this,
                    "XpertEye app not found",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}
