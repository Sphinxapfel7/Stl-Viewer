# STL Viewer (Android)

Offline-STL-Viewer: WebView + three.js, keine Internet-Berechtigung.

Funktionen: STL öffnen (Dateiauswahl, "Öffnen mit", Teilen), Touch-Steuerung,
Körper/Gitter/Überhang-Ansicht, Z-Schnitt, Maße, Volumen, Oberfläche, PLA-Gewicht.

## APK bauen

**Android Studio:** Ordner öffnen, dann Build > Build APK(s).
Ergebnis: `app/build/outputs/apk/debug/app-debug.apk`

**GitHub Actions (ohne lokale Installation):** Ordner als Repository hochladen.
Der Workflow `.github/workflows/build-apk.yml` baut die APK; sie liegt danach als
Artefakt "STL-Viewer-APK" in der Workflow-Ausführung.

**Kommandozeile** (JDK 17 + Android SDK, Gradle 8.9): `gradle assembleDebug`

## Installieren

APK aufs Handy kopieren, öffnen und "Installation aus dieser Quelle" erlauben.

## Web-Teil ändern

Die App liegt fertig gebündelt in `app/src/main/assets/` (index.html, app.js, style.css).
