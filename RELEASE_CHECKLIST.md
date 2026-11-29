# RentMate — Release Readiness Checklist

**App**: RentMate (`com.krish.rentmate`)  
**Version**: `1.0` (Version Code `1`)  

---

## Pre-Release Verification Checklist

- [x] **Git & Secret Hygiene**: `.gitignore` configured to ignore `google-services.json`, `local.properties`, `.jks`, and `.keystore` files.
- [x] **Package & Application ID**: Confirmed `com.krish.rentmate`.
- [x] **SDK Targets**: `minSdk = 24` (Android 7.0+), `targetSdk = 37`.
- [x] **Resource Linking & ProGuard**: ProGuard keep rules configured in `app/proguard-rules.pro`. All XML resources linked cleanly.
- [x] **Automated Unit Tests**: 9 unit tests passing (`app:testDebugUnitTest`).
- [x] **User Data Privacy**: Full account & data deletion workflow implemented in `ProfileFragment`.
- [x] **No Mock Data in Production**: All production screens retrieve data from Cloud Firestore with local fallback.

---

## Guide to Generate Signed Android App Bundle (.aab)

To build a signed release bundle for Google Play Console submission:

### Step 1: Create Keystore
Open PowerShell / Command Prompt and run keytool to create a keystore file (`rentmate-release-key.jks`):

```bash
keytool -genkey -v -keystore C:\Users\krish\rentmate-release-key.jks -alias rentmate_key -keyalg RSA -keysize 2048 -validity 10000
```
*(Store this JKS file in a safe location outside your Git repository!)*

### Step 2: Configure Gradle Signed Release
In `app/build.gradle.kts` (or inside Android Studio GUI: **Build -> Generate Signed Bundle / APK**):
1. Select **Android App Bundle (.aab)**.
2. Choose `rentmate-release-key.jks`, enter your keystore password, key alias (`rentmate_key`), and key password.
3. Select Build Type: `release`.
4. Click **Create**.

### Step 3: Test Release Bundle
1. Install bundle tool or deploy bundle to a physical Android device.
2. Test login, property discovery, real-time messaging, and expense tracking on a physical device.
