# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Keep all classes in the core library
-keep class co.juuno.player.android.** { *; }

# Keep AutoStartService explicitly - resolved by class name string in BootReceiver
# This prevents R8/ProGuard from obfuscating the class name when BootReceiver
# uses AUTO_START_SERVICE_CLASS_NAME to start the service via reflection
-keep class co.juuno.player.android.AutoStartService { *; }

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile
