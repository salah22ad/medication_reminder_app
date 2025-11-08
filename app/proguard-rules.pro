# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
-keepclassmembers class fqcn.of.javascript.interface.for.webview {
   public *;
}

# Uncomment this to preserve the line number information for
# debugging stack traces.
-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
-renamesourcefileattribute SourceFile

# Keep Firebase/Firestore classes
-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-keep class com.google.android.gms.auth.** { *; }

# Keep Room database classes
-keep class com.medicationreminder.models.** { *; }
-keep class com.medicationreminder.database.** { *; }

# Keep Parcelable implementations
-keep class * implements android.os.Parcelable {
    public static final android.os.Parcelable$Creator *;
}

# Remove logging in release
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int i(...);
    public static int w(...);
    public static int d(...);
    public static int e(...);
}

# Keep GSON classes
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

# Keep Retrofit classes
-keepattributes Signature
-keepattributes Exceptions
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}

# Keep OkHttp classes
-dontwarn okio.**
-dontwarn okhttp3.**

# Keep AdMob classes
-keep class com.google.android.gms.ads.** { *; }

# Keep JSR 305 annotations
-dontwarn javax.annotation.**

# Keep native methods
-keepclasseswithmembernames class * {
    native <methods>;
}

# Keep RTTI
-keepattributes Signature
-keepattributes InnerClasses
-keepattributes EnclosingMethod

# Keep Parcelable implementations
-keepclassmembers class * implements android.os.Parcelable {
  static final int CREATOR;
}

# Keep Android view classes
-keep class android.view.** { *; }

# Keep Android widget classes
-keep class android.widget.** { *; }

# Keep Material Design classes
-keep class com.google.android.material.** { *; }

# Keep CardView
-keep class androidx.cardview.** { *; }

# Keep ViewBinding
-keep class * implements androidx.viewbinding.ViewBinding { *; }

# Keep DataBinding
-keep class * implements androidx.databinding.DataBindingComponent { *; }

# Keep Kapt generated classes
-keep class **_Provide*Factory* {}
-keep class **_Factory* {}
-keep class **_MembersInjector {}
-keep class **_AssistedInject_Factory {}
-keep class **_AssistedInject_MembersInjector {}
-keep class **_HiltModules* {}
-keep class **_Provides* {}
-keep class **_Provides*Provider {}
-keep class **_Singleton* {}
-keep class **_ComponentSupplier {}
-keep class **_EntryPoint {}
-keep class **_Scope* {}