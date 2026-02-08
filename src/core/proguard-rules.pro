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

# Ignore warnings about Java 17 string concatenation optimization.
# StringConcatFactory is a JDK internal class used by the compiler.
-dontwarn java.lang.invoke.StringConcatFactory

# Keep JavaScript interface classes for WebView bridge.
-keepclassmembers class co.juuno.player.android.JuunoBridge {
   public *;
}

# Preserve line number information for debugging stack traces.
# Critical for crash reporting (Crashlytics, Play Console, etc.).
-keepattributes SourceFile,LineNumberTable

# Hide the original source file name for security while keeping line numbers.
-renamesourcefileattribute SourceFile
