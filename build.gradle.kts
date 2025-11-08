plugins {
    id("com.android.application") version "8.2.0" apply false
    id("org.jetbrains.kotlin.android") version "1.9.0" apply false
    id("com.google.gms.google-services") version "4.4.0" apply false
    id("com.google.firebase.firebase-auth-ktx") version "22.3.0" apply false
    id("com.google.firebase.firebase-firestore-ktx") version "24.10.0" apply false
    id("com.google.firebase.firebase-analytics-ktx") version "21.6.0" apply false
    id("com.google.firebase.firebase-crashlytics-ktx") version "18.6.0" apply false
    id("com.google.firebase.firebase-messaging-ktx") version "23.4.0" apply false
}

allprojects {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
        maven("https://maven.aliyun.com/repository/public/")
        maven("https://oss.sonatype.org/content/repositories/snapshots")
    }
}

tasks.register("clean", Delete::class) {
    delete(rootProject.buildDir)
}