# Fietsweer 1.9.1

Native Android-app (Android 8 of nieuwer), inclusief startschermwidget. Geen account, advertenties of API-sleutel vereist. Weersgegevens: Open-Meteo (https://open-meteo.com/).

## Gebruik
1. Download [Fietsweer-1.9.1.apk](https://github.com/adjoema-hash/Fietsweer/raw/refs/heads/main/downloads/Fietsweer-1.9.1.apk) en installeer dit op je Android-toestel en open de app.
2. Kies bij de eerste installatie in de instelhulp welke weersfactoren jij belangrijk vindt, of kies Later voor de standaardinstellingen. Geef daarna locatietoegang (ongeveer is voldoende). Het weer wordt op basis van je locatie opgehaald. Locatiecoördinaten worden voor het weerverzoek afgerond op twee decimalen; de app bewaart de laatste voorspelling lokaal.
3. Tik op het menu rechtsboven en kies **Widget toevoegen**, of houd het startscherm ingedrukt, kies Widgets en selecteer Fietsweer.
4. Via **Instellingen** bepaal je welke factoren meetellen: wind, neerslag per uur, zon en temperatuur. De drie categorieën worden direct in de instelkaarten getoond. Via **Locatie-instellingen** geef je desgewenst achtergrondlocatie (Altijd toestaan) als de widget ook bij gesloten app je locatie moet volgen.
5. De widget wordt ongeveer ieder uur vernieuwd, afhankelijk van Androids batterijbeheer en netwerk. Tik op ↻ voor een nieuwe voorspelling. Tik op de widget voor zeven dagdetails.

## Persoonlijke score
- Elke hele daglichtperiode van een uur krijgt de laagste beoordeling van de ingeschakelde wind-, regen- en temperatuurcriteria. Dezelfde normen gelden voor de dagkleur en de beste fietstijd. Zon bepaalt of een goede dag ook Top is.
- Standaard goed: tot 3 Bft en 0,1 mm/u. Matig: tussen de goede en slechte grens. Standaard slecht: 6+ Bft of 0,6 mm/u of meer. Temperatuur is optioneel en staat standaard uit. De grenzen zijn instelbaar; 8+ Bft en uitgesloten neerslagtypen blijven altijd uitgesloten.
- Goed: meer dan de helft van de hele daglichturen is goed. Slecht: meer dan de helft is slecht. Anders is de dag matig. Top: goed én minstens het gekozen aantal uren zon tijdens de goede uren (standaard 2). Wanneer zon uitstaat zijn er geen topdagen.
- Beste dag: hoogste categorie, bij topdagen eerst meer zon tijdens goede uren, vervolgens het aandeel goede uren en de ingeschakelde weersfactoren. Bij volledig gelijke score de eerste dag. Als geen dag goed of top is verschijnt de Watopia-knipoog in de app.
- De getoonde windkracht is de hoogste gewone verwachte windsnelheid tijdens daglicht volgens Beaufort. Windvlagen staan apart. De windstreek geeft de herkomst van de wind. De pijl geeft de richting waarin hij waait.
- De dagtotalen voor neerslag, temperatuur en zon blijven zichtbaar, ook bij uitgeschakelde factoren. Neerslag per uur bepaalt de beoordeling, niet het dagtotaal.
- Voorspellingen zijn geen garantie. IJzel, sneeuw en onweercodes zijn uitgesloten, en er worden waarschuwingen getoond voor die codes, 8+ Bft of zware windstoten. Raadpleeg actuele voorwaarden voor vertrek.

De legenda staat uitsluitend onder **Uitleg & gegevensbron** in het menu. **Instelhulp** toont dezelfde kaarten met extra begeleidende uitleg. Bij een upgrade blijven de bestaande goede windgrens, gekozen regenlimiet per uur en zonvoorkeur zo veel mogelijk behouden. De oude dagregengrens is niet rechtstreeks om te rekenen en wordt vervangen door een instelbare slechte uurregengrens van standaard 0,6 mm/u (of hoger als de bestaande goede grens dat vereist).

## Beste fietstijd
- Onder elke dag staat de langste aaneengesloten periode van goede hele daglichturen, zonder vaste minimale ritduur. De strook toont de hele dag: blauw binnen de regengrens, grijs daarbuiten. Bij uitgeschakelde regenvoorkeur toont blauw uitsluitend droog weer.
- Bij 0,0 mm/u tellen alleen uren zonder neerslag of regencode als goed als de regenvoorkeur aanstaat. Bij hogere grenzen mag lichte neerslag. Open-Meteo geeft neerslag per voorafgaand uur; daarom gebruiken we de neerslagwaarde op het eindtijdstip van elk uur.
- Bij gelijke lengte bepalen alleen ingeschakelde factoren de voorkeur. Verstreken en aangebroken uren worden niet meegenomen bij het bepalen van de beste fietstijd. Een geschikt fietsmoment kan ook op een matige of slechte dag bestaan.
- De widget en app gebruiken dezelfde berekening. De grotere widget toont de beste fietstijden voor zover er ruimte is.

## Privacy en weersgegevens

Er zijn geen accounts, advertenties of analytische bibliotheken. De laatst bekende locatie en weersverwachting worden lokaal opgeslagen. Afgeronde coördinaten worden via HTTPS aan Open-Meteo doorgegeven; Android Geocoder kan worden gebruikt om een plaatsnaam te bepalen. Open-Meteo's weerdata vallen onder [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). De openbare API is bedoeld voor niet-commercieel gebruik binnen de gebruikslimieten; raadpleeg [de voorwaarden](https://open-meteo.com/en/pricing) voor commercieel gebruik. De software valt onder de [MIT-licentie](LICENSE).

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
26 oorspronkelijke scoretests, 36 oorspronkelijke tests voor de beste fietstijd en 43 tests voor de persoonlijke uur- en dagscores, schakelaars, geschikte fietstijden en rangschikking. De APK is gebouwd en de ondertekening en uitlijning zijn gecontroleerd. De app is nog niet op een Android-toestel of in een emulator visueel getest.

Versie 1.3: nieuw gravel-icoon met racestuur, den en pad; een expliciet widgetvoorbeeld en directe widgetvulling bij plaatsen of openen.

Versie 1.4: Scandinavische luchtkleuren met subtiel verloop, handmatig instelbare maximale windkracht (0–5 Bft) voor goed/top, direct herberekenen na opslaan. Standaard 3 Bft.

Versie 1.5: bij meerdere topdagen wint de zonnigste dag; bij gelijke zonuren de rustigste wind.

Versie 1.6: nieuw app-icoon in de Scandinavische luchtkleuren, met gravelbike, dennenboom, zon en pad. De weerbeoordeling is ongewijzigd.

Versie 1.7: per dag een droge fietstijd, een tijdstrook, een instelbare minimale ritduur en droge tijden in de widget.

Versie 1.7.1: vereenvoudigde tijdstrook: blauw = droog, grijs = neerslag.

Versie 1.8 (tussenversie): instelbare regengrens per fietsuur en bijbehorende aanduidingen. De dagscore blijft gelijk.

Versie 1.8.1 (tussenversie): rustigere hoofdweergave; instellingen, widget toevoegen, uitleg en gegevensbron staan in het menu rechtsboven.

Versie 1.8.2 (tussenversie): eigen logo, titel Fietsweer en locatie als subtitel in app en widget; een routevlaggetje markeert de beste dag.

Versie 1.8.3 (tussenversie): eerste-installatie-instelhulp in twee stappen, opnieuw beschikbaar via het menu; dagkleurenlegenda verplaatst naar de uitleg.

Versie 1.8.4 (tussenversie): geen vaste minimale ritduur meer; uitsluitend de persoonlijke weergrenzen bepalen de langste passende fietstijd.

Versie 1.9 (tussenversie): persoonlijke weercriteria, directe kleurcategorieën, één regennorm, optionele temperatuur, nieuwe instellingenpagina en instelhulp, verplaatste legenda en locatie-instellingen, Watopia-melding.

Versie 1.9.1: natuurlijkere benaming van de aanbevolen fietstijd in app, widget en uitleg; de berekening en persoonlijke instellingen zijn ongewijzigd ten opzichte van 1.9.

[Release-opmerkingen](downloads/RELEASE-NOTES.md) · [SHA-256-controlegetallen](downloads/SHA256SUMS.txt) · [Broncodearchief](downloads/Fietsweer-1.9.1-broncode.zip)
