# 🫙 Boocha - Dein Kombucha-Begleiter

Boocha ist eine Android-App (entwickelt in Kotlin & Jetpack Compose), die dir dabei hilft, deine Kombucha-Fermentationen und Scoby Hotels strukturiert zu tracken. Egal ob Erstfermentation (F1) oder Zweitfermentation (F2), Boocha behält den Überblick.

## 🌟 Features
- **Rezept-Kalkulator**: Berechnet automatisch die benötigte Menge an Wasser, Starterflüssigkeit, Zucker und Tee basierend auf deinem Zielvolumen.
- **Ansätze tracken (F1 & F2)**: Hinterlege Startdatum, Phase und die genauen Zutatenmengen.
- **Scoby Hotel Management**: Verwalte deine Scoby Hotels, stelle Fütterungs- und Reinigungsintervalle ein und verpasse dank Übersicht nie wieder eine Pflege.
- **Nachträgliches Onboarding**: Du hast schon laufende Ansätze? Kein Problem, trage sie beim ersten App-Start (oder auch später) bequem nach.
- **Echter Edit-Mode**: Du kannst Fehler in deinen Einträgen jederzeit über ein praktisches Stift-Icon (✏️) korrigieren. Die Formulare sind dann mit deinen alten Daten vorausgefüllt.
- **Lokale Datenbank (Room)**: Alle Daten bleiben sicher und lokal auf deinem Smartphone. Nichts wird in die Cloud gesendet.
- **Backup (Export & Import)**: Speichere deine Datenbank-Backups auf Google Drive oder lokal, und stelle sie auf einem neuen Gerät wieder her.

## 🛠️ Technologie-Stack
- **Sprache**: Kotlin
- **UI Toolkit**: Jetpack Compose
- **Architektur**: MVVM (Model-View-ViewModel)
- **Datenbank**: Room (SQLite)
- **Asynchrone Programmierung**: Coroutines & Flows
- **Iconografie**: Lucide Icons

## 🚀 Installation
Du kannst die neueste Version von Boocha einfach als APK herunterladen und auf deinem Android-Handy installieren:
1. Gehe in den Tab **Releases** rechts auf dieser Seite.
2. Lade die neueste `app-debug.apk` herunter.
3. Öffne die Datei auf deinem Smartphone (eventuell musst du "Apps aus unbekannten Quellen zulassen" aktivieren).

## 💡 Mitwirken & Bauen
Falls du den Code selbst kompilieren möchtest:
1. Clone dieses Repository.
2. Öffne das Projekt in Android Studio.
3. Lass Gradle synchronisieren.
4. Drücke auf "Run" oder baue die APK über `Build > Build Bundle(s) / APK(s) > Build APK(s)`.

*Happy Brewing!* 🫖✨
