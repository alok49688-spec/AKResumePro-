# AKResumePro

A free, offline-first Android resume builder.

## Features
- Professional light interface with navy-blue section headings.
- Structured resume form and live preview.
- PDF export through Android's document picker.
- No account, login, database, cloud storage, paid API, or AI dependency.
- GitHub Actions workflow to build a debug APK.

## Build
Open this repository in Android Studio, or run the GitHub Actions workflow named **Build AKResumePro APK**.

The workflow installs Gradle and Android SDK dependencies, then uploads the APK as a downloadable workflow artifact.

## Privacy
Resume details are held in app memory while the app is open. The app does not save resume data to a database or send it to a server. The user chooses where to save the exported PDF.


## Build troubleshooting
The Actions workflow uses the Android SDK preinstalled on GitHub-hosted Ubuntu runners and installs API 35/build-tools 35.0.0 before compiling.
