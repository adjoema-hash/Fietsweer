# Fietsweer 1.7.1

Native Android-app (Android 8 of nieuwer), inclusief startschermwidget. Geen account, advertenties of API-sleutel vereist. Weersgegevens: Open-Meteo (https://open-meteo.com/).

## Gebruik
1. Installeer Fietsweer.apk op je Android-toestel en open de app.
2. Geef locatietoegang (ongeveer is voldoende). Het weer wordt op basis van je locatie opgehaald. Locatiecoördinaten worden voor het weerverzoek afgerond op twee decimalen; de app bewaart de laatste voorspelling lokaal.
3. Tik in de app op **Widget toevoegen**, of houd het startscherm ingedrukt, kies Widgets en selecteer Fietsweer.
4. Via de instellingen pas je de wind- en regengrens, het minimumaantal zonuren en je minimale ritduur (1–8 uur, standaard 3) aan. Geef desgewenst achtergrondlocatie (Altijd toestaan) als de widget ook bij gesloten app je locatie moet volgen. Anders gebruikt hij de laatste bekende locatie.
5. De widget wordt ongeveer ieder uur vernieuwd, afhankelijk van Androids batterijbeheer en netwerk. Tik op ↻ voor een nieuwe voorspelling. Tik op de widget voor zeven dagdetails.

## Score
- Slecht (donkergrijze lucht): meer dan 2 mm neerslag of 6+ Bft.
- Matig (grijsblauwe lucht): 0,1–2 mm neerslag of wind boven de ingestelde grens tot en met 5 Bft, tenzij slecht.
- Goed (lichtblauwe lucht): minder dan 0,1 mm neerslag én wind binnen de ingestelde grens (standaard maximaal 3 Bft).
- Top (stralend blauwe lucht): goed én minstens 2 uur zon.
- Beste dag: hoogste categorie. Bij gelijkwaardige topdagen eerst meer zonuren, daarna minder wind en minder regen. Bij andere gelijke categorieën eerst minder regen, minder wind en dan meer zon. Bij volledig gelijke score de eerste dag.
- De windkracht wordt berekend uit de hoogste gewone verwachte windsnelheid tijdens daglicht volgens de Beaufort-schaal (KNMI). Windvlagen staan apart in de details.
- De windstreek geeft de herkomst van de wind. De pijl geeft de richting waarin hij waait.
- De app berekent de temperatuurrange, neerslag, zonuren en wind over de voorspelde uren met daglicht. De widget toont alle zeven dagen in de rij, plus een of meer detailregels afhankelijk van de hoogte. De app bevat alle zeven detailregels.
- Voorspellingen zijn geen garantie; controleer bijzonderheden zoals onweer en windstoten voordat je vertrekt.

## Droge fietsvensters
- Onder elke dag staat het verwachte droge fietsvenster. Een kleine tijdstrook toont de hele daglichturen: alle droge uren blauw, uren met verwachte neerslag grijs. Het aanbevolen venster staat erboven in tekst.
- Alleen hele, opeenvolgende uren bij daglicht met 0 mm neerslag en zonder regen-, sneeuw- of onweercode tellen mee. Open-Meteo geeft neerslag per voorafgaand uur; daarom gebruiken we de neerslagwaarde op het eindtijdstip van elk uur.
- De app kiest het langste droge venster binnen je windgrens dat minstens je gewenste ritduur haalt. Bij even lange vensters wint meer zon, daarna minder wind en daarna het vroegste tijdstip. Als geen venster aan beide voorkeuren voldoet, toont hij de langste droge periode en vermeldt of die te kort of te winderig is. Verstreken uren en al begonnen uren worden niet meegenomen.
- De windkracht bij het venster is de hoogste verwachte gewone windkracht binnen het venster. Een droge periode kan nog steeds koud, glad of winderig zijn. Het is een verwachting, geen garantie.
- De grote widget toont de droge uren in de dagregels voor zover er ruimte is. De kleuren en selectie van de beste **hele fietsdag** blijven ongewijzigd.

## Bouwen
Gebruik JDK 17+ en Android SDK 35 met Android Build Tools 35 of compatibel:
```bash
export ANDROID_JAR="$ANDROID_HOME/platforms/android-35/android.jar"
export BUILD_TOOLS="$ANDROID_HOME/build-tools/35.0.0"
./build.sh
```
Als javac niet aanwezig is, kan ECJ met ECJ_JAR worden gebruikt.
De APK staat in build/Fietsweer.apk. Voor een update over een eerder geïnstalleerde versie is dezelfde ondertekeningssleutel vereist; de sleutel is niet opgenomen in deze broncodebundel.

## Verificatie
26 scoretests in tests/ScoringTest.java en 21 fietsvenstertests in tests/RideWindowTest.java, live Open-Meteo-respons gecontroleerd op 7 dagen en alle benodigde velden; APK gebouwd en ondertekening/alignment geverifieerd. De app is nog niet op een Android-toestel geïnstalleerd of in een emulator visueel getest.

Versie 1.3: nieuw gravel-icoon met racestuur, den en pad; een expliciet widgetvoorbeeld en directe widgetvulling bij plaatsen of openen.

Versie 1.4: Scandinavische luchtkleuren met subtiel verloop, handmatig instelbare maximale windkracht (0–5 Bft) voor goed/top, direct herberekenen na opslaan. Standaard 3 Bft.

Versie 1.5: bij meerdere topdagen wint de zonnigste dag; bij gelijke zonuren de rustigste wind.

Versie 1.6: nieuw app-icoon in de Scandinavische luchtkleuren, met gravelbike, dennenboom, zon en pad. De weerbeoordeling is ongewijzigd.

Versie 1.7: per dag een droog fietsvenster, een tijdstrook, een instelbare minimale ritduur en droge tijden in de widget.

Versie 1.7.1: vereenvoudigde tijdstrook: blauw = droog, grijs = neerslag.
