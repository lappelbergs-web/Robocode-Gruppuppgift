# JonTeamRobot – Jägare

**Ägare:** Jon  **Fil:** `src/grupp5/JonTeamRobot.java`  **Färg:** grön och gul

## Roll
Lagets Jägare. Jagar lagets gemensamma mål (fienden med lägst energi), cirklar runt det på medelavstånd och byter riktning ofta så att den är svår att träffa. Skjuter bara när kanonen pekar nästan exakt rätt.
Har radar och delar allt den ser med laget.

## Så fungerar den
- **Radar:** snurrar hela tiden för att se alla fiender.
- **Målval:** fienden med lägst energi (samma mål som Peter och Minna). Information som är äldre än 30 turer används inte.
- **Sikte:** räknar ut var målet kommer att vara när kulan når fram. Skjuter **bara när kanonen pekar exakt rätt**, inom 3 grader. Det är ett strängare krav än hos de andra robotarna.
- **Skottstyrka** (`choosePower`): 3 när målet är närmare än 150 pixlar, 2 upp till 400 pixlar och 1 längre bort, eftersom svagare kulor går snabbare. Under 15 i egen energi skjuter den bara styrka 1, och aldrig mer än en tiondel av sin energi.
- **Rörelse:** cirklar runt målet på cirka **300 pixlar** avstånd och byter riktning slumpmässigt (10 % chans varje tur, dubbelt så ofta som de andra).
- **Undvika skott:** `hasEnemyFired()` jämför fiendens energi med förra gången vi såg den. Minskar den med 0.1–3 har den skjutit, och då byter vi riktning direkt.
- **Minne:** räknar hur många gånger den blivit träffad (`hitsTaken`). Efter 2 träffar byter den riktning ännu oftare (20 % chans varje tur). Listan `enemies` kommer ihåg alla fiender och används när målet väljs.
- **Krockar:** `onHitRobot` backar undan. Är det en fiende vänder den också kanonen mot den och skjuter (`fireAtRammer`). Är det en lagkamrat skjuter den aldrig.
- **Väggar:** `isNearWall()` känner av när den är närmare än 60 pixlar från en vägg, och `turnTowardCenter()` svänger in mot mitten. `onHitWall` räknar upp `wallsHit` och anropar `turnTowardCenter()` så att den lämnar väggen direkt. Minnet `wallsHit` gör att marginalen mot väggen växer med 10 pixlar för varje väggträff (max 4 gånger).

## Samarbete med laget
- Skickar sin position (`TeammateInfo`) varje tur och fiendernas positioner (`EnemyInfo`) när den ser dem.
- Skjuter aldrig på lagkamrater: `isTeammate` används både när fiender registreras och innan skott, och den skjuter inte heller om en lagkamrat står inom 40 pixlar från skottlinjen.

## Kända svagheter och förbättringsidéer
- Siktet antar att fienden kör rakt fram. Fiender som svänger mycket kan den missa.
- Slumpmässig riktningsändring kan ibland få den att köra in mot en annan robot.

## Ändringar och tester
| Ändring | Vad vi trodde skulle hända | Vad som hände |
|---|---|---|
| Lade till `hasEnemyFired()` | Färre träffar eftersom vi byter riktning när fienden skjuter | *(Fyll i efter testkörning.)* |
| Avstånd 400 → 300 | Fler träffar på målet eftersom kulorna hinner fram snabbare | *(Fyll i efter testkörning.)* |
| | | |
