// Copyright 2026 Google LLC
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//     http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

package io.flutter.plugins.firebase.ai

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel

class FirebaseAIPlugin : FlutterPlugin, MethodChannel.MethodCallHandler {
  private lateinit var channel: MethodChannel
  private lateinit var context: Context

  override fun onAttachedToEngine(binding: FlutterPlugin.FlutterPluginBinding) {
    context = binding.applicationContext
    channel = MethodChannel(binding.binaryMessenger, "plugins.flutter.io/firebase_ai")
    channel.setMethodCallHandler(this)
  }

  override fun onDetachedFromEngine(binding: FlutterPlugin.FlutterPluginBinding) {
    channel.setMethodCallHandler(null)
  }

  override fun onMethodCall(call: MethodCall, result: MethodChannel.Result) {
    when (call.method) {
      "getPlatformHeaders" -> {
        val appName = call.argument<String>("appName")
        val headers =
            mapOf(
                "X-Android-Package" to context.packageName,
                "X-Android-Cert" to (getAndroidCert(appName) ?: ""))
        result.success(headers)
      }
      else -> result.notImplemented()
    }
  }

  private fun getAndroidCert(appName: String?): String? {
    return try {
      val app =
          if (appName != null) {
            FirebaseApp.getInstance(appName)
          } else {
            FirebaseApp.getInstance()
          }
      app.options.androidCert
    } catch (e: IllegalStateException) {
      Log.w(TAG, "FirebaseApp is not initialized when resolving X-Android-Cert.", e)
      null
    }
  }

  companion object {
    private const val TAG = "FirebaseAIPlugin"
  }
}
