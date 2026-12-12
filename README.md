# CAD Viewer (Android)

Offline-Viewer für 3D-Modelle: WebView + three.js (+ OpenCascade als WebAssembly für CAD-Formate).
Keine Internet-Berechtigung.

Formate: STL, 3MF, STEP/STP, IGES/IGS, BREP. (Inventor .ipt/.iam: in Inventor als STEP speichern.) Öffnen per Dateiauswahl, "Öffnen mit" oder Teilen.
Funktionen: Touch-Steuerung, Körper/Gitter/Überhang, Z-Schnitt, Maße, Volumen, Oberfläche, PLA-Gewicht.

## Neue Version veröffentlichen

1. `versionCode` (hochzählen) und `versionName` in `app/build.gradle` anpassen, committen.
2. Tag setzen und pushen: `git tag v2.6 && git push origin v2.6`
   (oder auf GitHub: Releases > Draft a new release > neuen Tag `v2.6` anlegen).
3. Der Workflow baut die APK und hängt sie an das Release. Download: Reiter "Releases".

Ohne Tag landet die APK nur als Artefakt in der Workflow-Ausführung (Reiter "Actions").

## Änderungen

- **2.5** "Öffnen" zeigt alle Apps (Galerie, Fotos, Editoren) statt nur Editoren
- **2.4** "Öffnen"-Knopf nach dem Screenshot (Bearbeitungsprogramm)
- **2.3** Bild speichern (Kamera-Knopf, Ablage unter Bilder/CAD Viewer), jetzt ab Android 10
- **2.2** Bauteil drehen (X/Y/Z in Schritten) und "Auf Fläche legen"
- **2.1** Umbenennung in CAD Viewer, 3MF, fester Signaturschlüssel (Updates ohne Deinstallieren)
- **2.0** STEP/IGES/BREP-Unterstützung, Release-Workflow
- **1.0** STL-Viewer
