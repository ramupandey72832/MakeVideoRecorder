 # MyApp (minimal Android project)

 This repository is a minimal Android app scaffold using Gradle. It was updated for modern Android Gradle Plugin (AGP) and Gradle compatibility so you can build and install the debug APK locally.

 **Quick summary of changes made**
 - **AGP updated** to `8.4.1` in the root `build.gradle` to support newer Gradle features.
 - **Gradle wrapper** generated (using local Gradle `9.2.1`) — files added: `gradlew`, `gradlew.bat`, `gradle/wrapper/`.
 - **`app/build.gradle`**: added `namespace = "com.example.myapp"` and modernized property assignments (`compileSdk = 33`, etc.).
 - **`gradle.properties`**: enabled AndroidX and Jetifier (`android.useAndroidX=true`, `android.enableJetifier=true`).
 - **`AndroidManifest.xml`**: removed the `package` attribute (now set via `namespace`) and set `android:exported="true"` for the main activity.
 - **Added** `build.bat` — a Windows helper that runs the wrapper (defaults to `assembleDebug`).

 Prerequisites
 - JDK 11+ (Java 17 recommended on this machine)
 - Android SDK installed and `ANDROID_SDK_ROOT` or `ANDROID_HOME` set
 - USB debugging enabled on device (if installing to a phone)
Setup
 Where the APK is produced
 - APK output: `app/build/outputs/apk/debug/app-debug.apk`
1. From PowerShell, change to the workspace root:
 Useful commands
 - Build debug APK with wrapper (recommended):

 ```powershell
 cd "C:\Users\root\Desktop\android setup\MyApp"
 .\gradlew.bat assembleDebug
 ```

 - Install debug APK on connected device:

 ```powershell
 .\gradlew.bat installDebug
 ```

 - Clean project:

 ```powershell
 .\gradlew.bat clean
 ```

 - Generate or update wrapper (if needed on another machine with Gradle):

 ```powershell
 gradle wrapper --gradle-version 9.2.1
 ```

 - Quick Windows helper (created in repo):

 ```powershell
 .\build.bat            # defaults to assembleDebug
 .\build.bat installDebug
 ```

 - ADB device management and troubleshooting:

 ```powershell
 # list devices
 adb devices -l

 # uninstall previous app (resolves signature mismatch errors)
 adb uninstall com.example.myapp

 # launch installed app
 adb shell am start -n com.example.myapp/.MainActivity
 ```

 Notes about compatibility and troubleshooting
 - The project was modernized to work with newer Gradle/AGP. Newer Gradle versions are stricter about Groovy DSL assignment syntax — `prop = value` is now used in `app/build.gradle`.
 - If you see INSTALL_FAILED_UPDATE_INCOMPATIBLE when installing, uninstall the existing package from the device (see `adb uninstall` above).
 - If you need the project to use an older AGP/Gradle (for CI or team parity), consider reverting `build.gradle` and creating the wrapper on a machine with the desired Gradle version.
 - Ensure Android SDK Platform 33 is installed (the build will attempt to install missing platform packages automatically if SDK tools are present and licenses are accepted).
```powershell
 Where to look in the repo
 - Root Gradle files: [build.gradle](build.gradle), [settings.gradle](settings.gradle)
 - App module: [app/build.gradle](app/build.gradle)
 - Manifest: [app/src/main/AndroidManifest.xml](app/src/main/AndroidManifest.xml)
 - Launcher activity: [app/src/main/java/com/example/myapp/MainActivity.java](app/src/main/java/com/example/myapp/MainActivity.java)
 - Build helper: [build.bat](build.bat)
cd "C:\Users\root\Desktop\android setup"
 If you'd like, I can:
 - Commit the wrapper and helper to Git for you.
 - Add a GitHub Actions workflow that builds the APK on push.
 - Revert AGP to a specific older version for compatibility with other machines.
```
 Enjoy — tell me which of the above you'd like next.

2. (Optional) Generate the Gradle wrapper if you have Gradle installed:

```powershell
gradle wrapper --gradle-version 7.5
```

3. Build with wrapper (preferred):

```powershell
.\MyApp\gradlew.bat assembleDebug
```

If you do not have Gradle installed, install it or run the wrapper generation step on a machine that has Gradle.
