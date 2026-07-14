# Passlock Play Store Checklist

## Release build

- Create a release keystore named `passlock-release.jks`.
- Create a local `keystore.properties` file from `keystore.properties.example`.
- Build the release Android App Bundle with `./gradlew bundleRelease`.
- Upload `app/build/outputs/bundle/release/app-release.aab` to Play Console.

## Play Console

- Enroll in Play App Signing.
- Complete developer identity verification.
- Complete Data Safety, Content Rating, Target Audience, Ads, App Access, and Privacy Policy sections.
- If using a new personal developer account, run closed testing with at least 12 opted-in testers for 14 continuous days before applying for production access.

## Store listing

- App name: Passlock
- Short description
- Full description
- App icon
- Feature graphic
- Phone screenshots
- Contact email
- Hosted privacy policy URL

## Data Safety notes

- Declare that vault data is stored locally on the user's device.
- Do not claim cloud sync, analytics, ads, or third-party sharing unless those features are added later.
- Keep the hosted privacy policy, Play Console Data Safety form, and in-app privacy text consistent.
