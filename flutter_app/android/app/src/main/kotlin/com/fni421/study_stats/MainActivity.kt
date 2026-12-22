package com.fni421.studystats

import android.app.Activity
import android.content.Intent
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel

// Owned by Abdul-Qahhar. Connection to the Android app (Phase II brief, section 4.7).
// Keep the package line that your project already has, and replace everything below it.
class MainActivity : FlutterActivity() {

    private val channelName = "com.fni421.studystats/intent"

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)

        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, channelName)
            .setMethodCallHandler { call, result ->
                when (call.method) {
                    "getTasksJson" -> result.success(intent?.getStringExtra("tasks_json"))
                    "finishWithResult" -> {
                        val updates = call.arguments as? String ?: "[]"
                        setResult(Activity.RESULT_OK, Intent().putExtra("updates_json", updates))
                        finish()
                        result.success(null)
                    }
                    else -> result.notImplemented()
                }
            }
    }
}
