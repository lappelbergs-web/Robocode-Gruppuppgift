# PeterTeamRobot – Ledare

**Ägare:** Peter  **Fil:** `src/grupp5/PeterTeamRobot.java`  **Färg:** grå, röd och orange

## Roll
Lagets ledare. Står först i laget och startar därför med **200 i energi**, dubbelt så mycket som en vanlig robot.
Spanar med radarn och delar allt den ser med resten av laget.

## Så fungerar den
- **Radar:** snurrar hela tiden för att se alla fiender. När bara en motståndare finns kvar (`isLastEnemyLeft()`) låser den radarn på den (`lockRadarOn`), så att han får ny information varje tur.
- **Målval:** fienden med lägst energi (samma regel som Minna och Jon, så att laget skjuter på samma mål).
- **Sikte:** räknar ut var målet kommer att vara när kulan når fram och siktar dit. Skjuter bara när kanonen pekar inom robotens bredd på det avståndet (`isGunAimed`), cirka 20 grader på 50 pixlar men bara 3 grader på 400 pixlar, och bara om målet setts de senaste 10 turerna.
- **Skottstyrka:** 3 på nära håll och svagare längre bort (`400 / avstånd`). Sparar energi när den har lite kvar.
- **Rörelse:** cirklar runt målet i sidled, vilket är svårast att träffa, och byter riktning slumpmässigt (5 % chans varje tur).
- **Väjning:** `hasEnemyFired()` jämför motståndarens energi med förra gången. Har den sjunkit med 0,1–3 har motståndaren troligen skjutit, och då byter han riktning direkt.
- **Minne:** räknar hur många gånger den blivit träffad (`hitsTaken`). Efter 3 träffar håller den 400 pixlars avstånd i stället för 250.
- **Väggar:** `isNearWall()` känner av när den är närmare än 60 pixlar från en vägg, och `turnTowardCenter()` svänger in mot mitten. `onHitWall` byter riktning om den ändå träffar väggen.

## Samarbete med laget
- Skickar sin position (`TeammateInfo`) varje tur och fiendernas positioner (`EnemyInfo`) när den ser dem.
- Skjuter aldrig när en lagkamrat står inom 40 pixlar från skottlinjen.
- Leo (Livvakten) håller sig nära Peter och skyddar honom.

## Kända svagheter och förbättringsidéer
- Siktet antar att målet kör rakt fram med samma fart. Robotar som svänger mycket eller kör fram och tillbaka missas ofta.
- Skottlinjen kontrolleras bara fram till målet. En kula som missar kan träffa en lagkamrat som står bakom målet.
- `hasEnemyFired()` kan tro att motståndaren har skjutit när dess energi sjunker av andra skäl, till exempel när den själv blir träffad.
- Ledaren är lagets viktigaste robot, men får inget extra skydd förrän efter 3 träffar.

## Ändringar och tester
| Ändring | Vad vi trodde skulle hända | Vad som hände |
|---|---|---|
| Kanonen får vara högst robotens bredd fel i stället för 10 grader | Färre missar på långt håll, mindre slösad energi | *(Fyll i efter testkörning.)* |
| Skjuter inte på information som är äldre än 10 turer | Färre skott mot platser där målet inte längre är | *(Fyll i efter testkörning.)* |
| Byter riktning när målet skjuter (`hasEnemyFired`) | Blir träffad mindre ofta | *(Fyll i efter testkörning.)* |
| Radarlås när bara en motståndare är kvar | Bättre träffsäkerhet i slutet av rundan | *(Fyll i efter testkörning.)* |
