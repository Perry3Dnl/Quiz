# Oudjaarsquiz

Nederlandstalige, offline Android-app. Spiegel het scherm via de ingebouwde functie van je telefoon naar de tv. Deelnemers schrijven op papier.

## Spelen
Start een quiz. Alle categorieën worden gemengd; tien vragen per ronde, vervolgens dezelfde tien vragen in dezelfde volgorde. Toon elk antwoord handmatig. Geen herhaling binnen dezelfde sessie. Bij minder dan tien ongebruikte vragen stopt de quiz. Volledig afsluiten (ook uit recente apps) en opnieuw openen start een nieuwe sessie. Schermrotatie behoudt de sessie; Android kan bij procesbeëindiging de sessie resetten.

## Vragen wijzigen
Bewerk app/src/main/assets/questions.json. De categorieën mogen verschillende aantallen vragen bevatten. Gebruik unieke vraagteksten en niet-lege antwoorden. Deze versie bevat 629 vragen in 15 categorieën; de broncontrole van de vragenbank is nog niet afgerond. Bouw daarna opnieuw.

## APK
Open GitHub Actions > Android APK > geslaagde run > Artifacts. Download en pak het ZIP-bestand uit. Installeer app-debug.apk op Android 6 of hoger. Sta installatie uit deze bron indien nodig tijdelijk toe. De APK is een debugbuild; een volgende runner kan een andere debughandtekening hebben, waardoor verwijderen en opnieuw installeren nodig is. Geen appstore, accounts of backend. Verhoog versionCode en versionName bij nieuwe versies. Lokaal met JDK 17, Android SDK 35 en Gradle 8.9: gradle testDebugUnitTest lintDebug assembleDebug.
