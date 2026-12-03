# GeckoView is reflection-heavy at the engine boundary; its consumer rules cover most
# of this, but we keep the public surface intact for release builds.
-keep class org.mozilla.geckoview.** { *; }
-keep class org.mozilla.gecko.** { *; }
-dontwarn org.mozilla.**

# Keep line numbers useful in crash reports without retaining the full source map.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
