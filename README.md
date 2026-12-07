# STL Viewer (Android)

Offline-Viewer für 3D-Modelle: WebView + three.js (+ OpenCascade als WebAssembly für CAD-Formate).
Keine Internet-Berechtigung.

Formate: STL, STEP/STP, IGES/IGS, BREP. Öffnen per Dateiauswahl, "Öffnen mit" oder Teilen.
Funktionen: Touch-Steuerung, Körper/Gitter/Überhang, Z-Schnitt, Maße, Volumen, Oberfläche, PLA-Gewicht.

## Neue Version veröffentlichen

1. `versionCode` (hochzählen) und `versionName` in `app/build.gradle` anpassen, committen.
2. Tag setzen und pushen: `git tag v2.1 && git push origin v2.1`
   (oder auf GitHub: Releases > Draft a new release > neuen Tag `v2.1` anlegen).
3. Der Workflow baut die APK und hängt sie an das Release. Download: Reiter "Releases".

Ohne Tag landet die APK nur als Artefakt in der Workflow-Ausführung (Reiter "Actions").

## Änderungen

- **2.0** STEP/IGES/BREP-Unterstützung, Release-Workflow
- **1.0** STL-Viewer
