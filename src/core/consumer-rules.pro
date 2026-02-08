# Consumer ProGuard rules for core library
# These rules are automatically applied to apps that depend on this library

# Keep all public classes and methods in the core library
-keep public class co.juuno.player.android.** { public *; }

# Keep AutoStartService - may be referenced by string name from app modules
-keep class co.juuno.player.android.AutoStartService { *; }

# Ignore warnings about Java 17 features
-dontwarn java.lang.invoke.StringConcatFactory
