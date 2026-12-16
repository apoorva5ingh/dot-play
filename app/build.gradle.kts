import java.util.Properties
plugins { alias(libs.plugins.android); alias(libs.plugins.kotlin); alias(libs.plugins.compose); alias(libs.plugins.hilt); alias(libs.plugins.ksp) }
val local = Properties().apply { rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) } }
android {
 namespace = "com.dotmusic.android"
 compileSdk = 35
 defaultConfig { applicationId = "com.dotmusic.android"; minSdk = 26; targetSdk = 35; versionCode = 1; versionName = "0.2.0"; buildConfigField("String", "YT_KEY", "\"${local.getProperty("YOUTUBE_API_KEY", "")}\"") }
 buildFeatures { compose = true; buildConfig = true }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget = "17" }
 buildTypes { release { isMinifyEnabled = false; proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro") } }
}
dependencies {
 implementation(platform(libs.compose.bom)); implementation(libs.material); implementation(libs.activity); implementation(libs.lifecycle)
 implementation(libs.room.runtime); implementation(libs.room.ktx); ksp(libs.room.compiler)
 implementation(libs.hilt.android); ksp(libs.hilt.compiler)
 implementation(libs.retrofit); implementation(libs.gson); implementation(libs.okhttp); implementation(libs.coil)
}
