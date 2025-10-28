# Add project specific ProGuard rules here.

# Keep WebViewActivity - resolved by class name string in TvActivity
# This prevents R8/ProGuard from obfuscating the class name when TvActivity
# uses CLASS_WEBVIEW_ACTIVITY string resource to launch the activity via reflection
-keep class com.whitelabel.player.android.app.WebViewActivity { *; }
