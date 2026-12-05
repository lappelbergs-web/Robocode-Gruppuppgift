# MinnaTeamRobot – Tank

**Ägare:** Minna  **Fil:** `src/grupp5/MinnaTeamRobot.java`  **Färg:** lila, rosa och vit

## Roll
Lagets Tank. Slåss på nära håll med hårda skott och ramar motståndare som den krockar med.
Har radar och delar allt den ser med laget.

## Så fungerar den
- **Radar:** snurrar hela tiden för att se alla fiender.
- **Målval:** fienden med lägst energi (samma mål som Peter och Jon).
- **Sikte:** räknar ut var målet kommer att vara när kulan når fram och siktar dit.
- **Skottstyrka:** full styrka (3) ända ut till 300 pixlar, sedan svagare. När energin är under 30 skjuter den högst 1,5, och under 15 högst 0,5, för att spara energi.
- **Rörelse:** cirklar runt målet och försöker hålla cirka **200 pixlar** avstånd. Är den för långt bort svänger den in, är den för nära svänger den ut. Byter riktning slumpmässigt (8 % chans varje tur).
- **Låg energi:** under 30 i energi drar den sig undan till 300 pixlar för att överleva längre.
- **Minne:** räknar missade skott (`missedShots`, via `onBulletMissed`). Efter 5 missar går den närmare, till 150 pixlar, för att träffa bättre.
- **Ramning:** krockar den med en motståndare (`onHitRobot`) kör den rakt mot målet i 20 turer. Krockar den med en lagkamrat backar den undan.
- **Väggar:** `isNearWall()` känner av när den är närmare än 60 pixlar från en vägg, och `turnTowardCenter()` svänger in mot mitten. `onHitWall` byter riktning och avbryter en ramning.

## Samarbete med laget
- Skickar sin position (`TeammateInfo`) varje tur och fiendernas positioner (`EnemyInfo`) när den ser dem.
- Skjuter aldrig när en lagkamrat står inom 40 pixlar från skottlinjen.

## Kända svagheter och förbättringsidéer
- Roboten riskerar att förbruka mycket energi vid närstrid.
- Rörelsemönstret kan göras mer oförutsägbart.
- Vid låg energi behöver roboten prioritera överlevnad.
- Ytterligare tester behövs för att hitta en bra balans mellan offensiv och defensiv.

## Ändringar och tester
| Ändring | Vad vi trodde skulle hända | Vad som hände |
|---|---|---|
| Anpassat avstånd vid energi under 30| Ökad chans att överleva längre.| Behöver testas separat.|
| Minskad skottstyrka vid energi under 30| Lägre energiförbrukning.| Skottstyrkan begränsas till 1,5.|
| Ökat riktningsbyte från 5% till 8%| Mer oförutsägbara rörelser.| Sannolikheten för riktingsbyte ökade.|
| Minskad skottstyrka vid energi under 15| Spara energi och prioritera överlevnad.| Skottstyrkan begränsas till 0,5.|
| Test mot SpinBot| Roboten skulle prestera bra i strid.| Vann 6 av 10 rundor och fick 1179 poäng (60%).|
| Utvärdering av samtliga ändringar| Bättre balans mellan offensiv och defensiv.| Vann totalt mot SpinBot. Fler tester behövs.|
| Test mot Walls| Roboten skulle kunna följa och träffa en rörlig motståndare.| Vann 9 av 10 rundor och fick 1611 poäng.|
| Test mot Tracker| Roboten skulle kunna hantera en förföljande motståndare.| Vann 10 av 10 rundor och fick 1805 poäng.|
| Test mot Crazy| Roboten skulle kunna hantera oförutsägbara rörelser.| Vann 10 av 10 rundor och fick 1556 poäng.|
| Lagtest med Group5Team| Robotarna skulle samarbeta och besegra motståndarna.| Laget vann 10 av 10 rundor och fick 12653 poäng (68% av totalpoängen).|