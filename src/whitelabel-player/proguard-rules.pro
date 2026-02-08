# Add project specific ProGuard rules here.

# Keep WebViewActivity - resolved by CLASS_WEBVIEW_ACTIVITY string resource via reflection
-keep class com.whitelabel.player.android.app.WebViewActivity { *; }

# Keep MainActivity - resolved by CLASS_MAIN_ACTIVITY string resource via reflection
-keep class com.whitelabel.player.android.app.MainActivity { *; }
