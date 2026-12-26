# KaroLeser

Ein werbefreier, einfach zu bedienender QR-Code-Scanner für Android.

## Funktionen

- Startet direkt mit der Kamera und erkennt QR-Codes automatisch, auch ohne Internet
- Zeigt den vollständigen Inhalt an und bei Links, zu welcher Seite sie wirklich führen, bevor etwas geöffnet wird
- Inhalte öffnen, kopieren oder teilen
- Liest QR-Codes auch aus gespeicherten Bildern, ohne Zugriff auf die übrige Galerie
- Erstellt einfache QR-Codes aus Text oder Links und teilt sie als Bild
- Taschenlampe, Zoom per Fingergeste
- Keine Werbung, kein Tracking, keine Internetberechtigung

## Installation

Die aktuelle APK gibt es unter [Releases](https://github.com/TGBox/KaroLeser/releases). Datei auf dem Handy öffnen und die Installation aus dieser Quelle erlauben.

## Übersicht & Konfiguration

- **Application-ID / Package:** `io.github.tgbox.karoleser`
- **Architektur:** `navigation_mvvm` (MVVM + `StateFlow`)
- **Min SDK:** API 26 | **Target / Compile SDK:** API 36
- **Dependency Injection:** `hilt`
- **Lokale Datenbank (Room):** Deaktiviert
- **Networking (Retrofit + Serialization):** Deaktiviert
- **Kamera & Erkennung:** CameraX und ZXing-C++, Erstellung mit ZXing (läuft vollständig auf dem Gerät)
- **Tests:** Unit- & Compose UI-Tests
- **Autor:** Daniel Rösch (daniel.roesch91@gmail.com)

## Projektstruktur

```text
KaroLeser/
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/io/github/tgbox/karoleser/
│       │   │   ├── MainActivity.kt
│       │   │   ├── creator/ (QR-Codes erzeugen)
│       │   │   ├── scanner/ (QR-Erkennung und Einordnung der Inhalte)
│       │   │   └── ui/ (scanner/, creator/, navigation/, theme/)
│       │   └── res/
│       ├── test/ (Unit-Tests)
│       └── androidTest/ (Erkennungs- und Oberflächentests)
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/gradle-wrapper.properties
├── build.gradle.kts
└── settings.gradle.kts
```

## Erste Schritte

1. **Android Studio öffnen:** Öffne das Projektverzeichnis in Android Studio. Android Studio führt automatisch den Gradle Sync durch und lädt fehlende SDKs/Abhängigkeiten.
2. **Gradle Wrapper erzeugen (optional für CLI-Builds):**

   ```bash
   gradle wrapper --gradle-version 8.14.9
   ```

3. **Wichtige Gradle-Befehle:**

   ```bash
   # Debug-APK bauen
   ./gradlew assembleDebug

   # Unit-Tests ausführen
   ./gradlew testDebugUnitTest

   # Android Lint prüfen
   ./gradlew lintDebug

   # Auf verbundenem Gerät oder Emulator installieren
   ./gradlew installDebug
   ```

   *(Ohne erzeugten Wrapper kann direkt `gradle <task>` verwendet werden, sofern Gradle im `PATH` liegt.)*

## Release veröffentlichen

1. `versionName` und `versionCode` in `app/build.gradle.kts` erhöhen und nach `main` mergen.
2. Auf GitHub unter **Actions > Release** den Workflow mit **Run workflow** auf `main` starten.

Der Workflow testet die App, baut eine signierte APK und legt Tag und Release an. Er braucht die Repository-Secrets `KEYSTORE_BASE64` und `KEYSTORE_PASSWORD`. Der Signierschlüssel selbst gehört nie ins Repository. Geht er verloren, lassen sich installierte Apps nicht mehr aktualisieren, deshalb unbedingt sichern.
