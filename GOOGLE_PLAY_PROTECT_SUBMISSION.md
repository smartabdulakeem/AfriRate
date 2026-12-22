# AfriRate — Google Play Protect Whitelist Submission Dossier

Use this dossier if you ever want to whitelist the standalone sideload APK via the official Google Play Protect Appeal Portal:
https://support.google.com/googleplay/android-developer/contact/protectappeals

## Application Metadata
- **Developer / Studio Name:** SmartStudio Apps
- **Application Name:** AfriRate
- **Package Name:** `com.afrirate.app`
- **Version:** `1.0.2` (`versionCode = 3`)
- **Min / Target SDK:** API 26 (Android 8.0+) / API 35
- **APK File Size:** 1.36 MB (`1,424,225` bytes)
- **APK Signature Schemes:** v2 (Gradle native RSA 2048-bit, PKCS12 keystore)
- **APK SHA-256 Hash:** `35B5E51B920E55CDC947EF8817AB434B11B65D947CBD3BEC4E4867A531DA77F4`
- **Signing Certificate SHA-256:** `3782a57d9b105f6bdfb0af3f0efd77bd009b00308970b584e9de299ee7247eb2`

## Permissions Requested
- `android.permission.INTERNET` (strictly read-only HTTPS GET requests to `open.er-api.com` and backup jsDelivr CDN for daily exchange rates)
- `android.permission.ACCESS_NETWORK_STATE`

*(Zero storage, camera, microphone, SMS, contacts, location, or accessibility permissions.)*

## VirusTotal Check (Recommended Before Appeal)
1. Upload `afrirate.apk` to https://www.virustotal.com
2. Confirm **0 detections** across all engines.
3. Attach the clean VirusTotal report link alongside the SHA-256 hash above when submitting.

## Ready-to-Paste Appeal Justification
> AfriRate (com.afrirate.app) is a clean, lightweight (1.43 MB) currency converter built in Kotlin and Jetpack Compose for Ghana, Nigeria, neighboring African nations, and major global currencies. It compares official mid-market bank rates against user-entered agent rates. The app requests only INTERNET and ACCESS_NETWORK_STATE to fetch public read-only exchange rates over HTTPS (strictly enforcing system CAs and disabling cleartext traffic), stores preferences locally with backups disabled, contains zero ads, zero trackers, zero user accounts, and is R8-minified and signed under APK Signature Schemes v2 & v3.
