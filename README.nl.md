# Fietsweer 1.9.3

Native Android-app (Android 8 of nieuwer), inclusief startschermwidget. Geen account, advertenties of API-sleutel vereist. Weersgegevens: Open-Meteo (https://open-meteo.com/).

## Gebruik
1. Download [Fietsweer-1.9.3.apk](https://github.com/adjoema-hash/Fietsweer/raw/refs/heads/main/downloads/Fietsweer-1.9.3.apk), installeer dit op je Android-toestel en open de app.
2. Kies bij de eerste installatie of je ook langere periodes binnen een eigen regengrens wilt zien, of kies Later. Geef daarna locatietoegang (ongeveer is voldoende). Het weer wordt op basis van je locatie opgehaald. Locatiecoördinaten worden voor het weerverzoek afgerond op twee decimalen; de app bewaart de laatste voorspelling lokaal.
3. Tik op het menu rechtsboven en kies **Widget toevoegen**, of houd het startscherm ingedrukt, kies Widgets en selecteer Fietsweer.
4. Via **Instellingen** kun je desgewenst een extra periode binnen jouw regengrens per uur tonen. Via **Locatie-instellingen** geef je desgewenst achtergrondlocatie (Altijd toestaan) als de widget ook bij gesloten app je locatie moet volgen.
5. De widget wordt ongeveer ieder uur vernieuwd, afhankelijk van Androids batterijbeheer en netwerk. Tik op ↻ voor een nieuwe voorspelling. Tik op de widget voor zeven dagdetails.

## Droge fietsuren
- De dagkleuren beoordelen alle volledige daglichturen. Slecht: minder dan een kwart droog. Matig: minimaal een kwart, maar niet volledig droog. Goed: alle hele daglichturen droog. Top: volledig droog én voorspelde zon. Zonder volledige daglichturen is de beoordeling matig.
- Alle goede en topdagen met nog droge uren krijgen een vlaggetje; meerdere tegelijk is mogelijk. De samenvatting rangschikt dagen eerst op het aantal nog resterende droge uren, vervolgens de langste aaneengesloten droge periode en tot slot zon tijdens resterende droge uren. Bij gelijkstand wint de eerste dag. De Watopia-knipoog verschijnt als geen droog uur overblijft.
- Onder iedere dag staan de langste droge periode en het totale aantal resterende droge uren. Eén strook: blauw = droog, grijs = neerslag, vervaagd = verstreken of aangebroken. Een droog uur betekent 0 mm neerslag en geen regencode, sneeuw, ijzel of onweercode.
- Windkracht, windrichting, temperatuur en zon blijven zichtbaar. Ze filteren geen droge uren weg; waarschuwingen voor onweer, ijzel, sneeuw en zware wind blijven zichtbaar. Droog weer is geen garantie dat fietsen veilig is. Controleer het weer voor vertrek.
- De getoonde windkracht is de hoogste gewone verwachte windsnelheid tijdens daglicht volgens Beaufort. Windvlagen staan apart. De windstreek geeft de herkomst van de wind. De pijl geeft de richting waarin hij waait.
- Optioneel verschijnt een extra langere periode met regen binnen jouw ingestelde regengrens. Dit staat standaard uit, verandert nooit dagkleur, vlaggen of droge uren, en geeft geen extra tijdstrook. De oude persoonlijke voorkeuren blijven opgeslagen; wind- en temperatuurgrenzen en de oude zonurendrempel worden niet meer gebruikt voor de beoordeling.
- Open-Meteo geeft neerslag per voorafgaand uur; daarom gebruiken we de neerslagwaarde op het eindtijdstip van elk uur. De dagtotalen voor neerslag, temperatuur en zon blijven zichtbaar. Verstreken en aangebroken uren worden niet meegenomen bij het bepalen van resterende droge kansen. Er is geen vaste minimumritduur.
- De widget en app gebruiken dezelfde berekening. De grotere widget toont de droge fietstijden voor zover er ruimte is.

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
105 bestaande tests voor de vorige score- en uurregels plus 23 tests voor de nieuwe droge-urenlogica, meerdere vlaggen, regenalternatief en rangschikking (128 controles totaal). De APK is gebouwd en de ondertekening en uitlijning zijn gecontroleerd. De app is nog niet op een Android-toestel of in een emulator visueel getest.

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

Versie 1.9.2 (privé-test): aparte stroken voor droog en passend fietsweer, uniforme titel Beste fietstijd, regentotaal en maximale regen per uur, redenen bij afwijzing en vlaggetje alleen bij een resterende passende fietstijd. Persoonlijke instellingen blijven ongewijzigd.

Versie 1.9.3: droge uren leidend, één tijdstrook, meerdere fietsdagen, zon als bonus, optionele regentolerantie zonder invloed op de dagkleur.

[Release-opmerkingen](downloads/RELEASE-NOTES.md) · [SHA-256-controlegetallen](downloads/SHA256SUMS.txt) · [Broncodearchief](downloads/Fietsweer-1.9.3-broncode.zip)
