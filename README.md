# Robocode – Gruppuppgift (grupp5)

Ett lag med fyra robotar som strider tillsammans i [Robocode](https://robocode.sourceforge.io/).
Varje gruppmedlem har skrivit en egen robot med en egen roll. Robotarna ärver från `TeamRobot`
och samarbetar genom att skicka meddelanden till varandra under striden.

## Laget

| Robot | Skriven av | Roll | Startenergi | Färg |
|---|---|---|---|---|
| `PeterTeamRobot` | Peter | **Ledare** | 200 | Grå och röd |
| `MinnaTeamRobot` | Minna | **Tank** | 100 | Lila och rosa |
| `JonTeamRobot` | Jon | **Jägare** | 100 | Grön och gul |
| `LeoTeamRobot` | Leo | **Livvakt** | 100 | Blå och turkos |

Mer om varje robot, med testresultat: [Peter](docs/peter.md) · [Minna](docs/minna.md) · [Jon](docs/jon.md) · [Leo](docs/leo.md)

## Lagets strategi

Laget anfaller **en motståndare i taget** och skyddar sin ledare.

- **Ledaren (Peter)** står först i laget och får därför 200 i energi. Han spanar, delar allt han ser
  och cirklar runt målet på medelavstånd. Han byter riktning när han ser att målet skjuter,
  och blir han träffad ofta håller han större avstånd.
- **Tanken (Minna)** slåss på nära håll (cirka 200 pixlar) med hårda skott och ramar motståndare hon
  krockar med. När energin börjar ta slut drar hon sig undan och skjuter svagare.
- **Jägaren (Jon)** jagar lagets gemensamma mål på cirka 300 pixlars avstånd, skjuter bara när
  kanonen pekar nästan exakt rätt och byter riktning ofta, och direkt när han ser att målet skjuter,
  så att han är svår att träffa.
- **Livvakten (Leo)** håller sig nära ledaren, snett mellan honom och hotet, och skjuter på den
  motståndare som är närmast ledaren. Blir Leo träffad för ofta, eller dör ledaren,
  slåss han som en vanlig krigare i stället.

### Så samarbetar robotarna

Varje robot skickar två sorters meddelanden till laget med `broadcastMessage` och tar emot dem i
`onMessageReceived`:

| Meddelande | Innehåll | Skickas |
|---|---|---|
| `TeammateInfo` | Robotens namn och position | Varje tur |
| `EnemyInfo` | Motståndarens namn, position, riktning, fart, energi och när den sågs | När en robot ser en motståndare |

Meddelandena används till tre saker:

1. **Gemensamt mål:** Ledaren, Tanken och Jägaren skjuter alla på motståndaren med lägst energi,
   så att laget slår ut en motståndare i taget.
2. **Inga skott på lagkamrater:** en robot siktar aldrig på en lagkamrat (`isTeammate`) och håller
   elden om en lagkamrat står inom 40 pixlar från skottlinjen.
3. **Förutsägelse:** robotarna siktar dit motståndaren kommer att vara när kulan når fram.

Varje robot sparar motståndarna i en `ArrayList<EnemyInfo>`, som den använder när den väljer mål.

## Hur kraven uppfylls

| Krav | Så här |
|---|---|
| Laget fungerar | Alla robotar ärver `TeamRobot` och ligger i paketet `grupp5` |
| Fastnar inte i väggen | `isNearWall()` + `turnTowardCenter()` svänger in mot mitten innan roboten når väggen, och `onHitWall` tar roboten bort från väggen om den ändå träffar den |
| Skjuter aldrig på lagkamrater | `isTeammate` i `onScannedRobot`, och `isTeammateInLineOfFire(...)` innan varje skott |
| Reagerar på händelser | `onScannedRobot`, `onHitByBullet`, `onHitRobot` och `onHitWall` ändrar beteendet, se tabellen nedan |
| Har minne | Se tabellen nedan |
| Egna metoder | Till exempel `choosePower(double distance)` (parameter och returvärde), `chooseTarget()` och `angleTo(x, y)`. `run` och händelsemetoderna är korta och anropar dessa |
| Genomtänkt skottstyrka | `choosePower` beror på avståndet och på robotens egen energi |
| Frivilligt: lagkommunikation | `TeammateInfo` och `EnemyInfo` via `broadcastMessage` / `onMessageReceived` |
| Frivilligt: egen klass och lista | Klassen `EnemyInfo` med fält och getters, och `ArrayList<EnemyInfo>` som används vid målval |

| Robot | Minne (fält) | Vad det påverkar | `onHitRobot` |
|---|---|---|---|
| Peter | `hitsTaken`, listan `enemies` | Efter 3 träffar: håller 400 pixlar i stället för 250. Jämför målets energi med förra gången för att se om det har skjutit | Backar undan |
| Minna | `missedShots`, `ramTurnsLeft` | Efter 5 missar: går närmare (150 pixlar). Efter krock med motståndare: ramar i 20 turer | Ramar motståndare, backar från lagkamrater |
| Jon | `hitsTaken`, `wallsHit`, listan `enemies` | Efter 2 träffar: byter riktning dubbelt så ofta. Varje väggträff ökar avståndet han håller till väggen. Jämför målets energi med förra gången för att se om det har skjutit | Backar undan och skjuter tillbaka på motståndare |
| Leo | `hitsTaken`, `dodgeTurnsLeft` | Efter 4 träffar: slutar vakta. Efter träff: väjer i 8 turer | Byter sida om ledaren, väjer för motståndare |

## Projektstruktur

```
Robocode-Gruppuppgift/
├── .idea/                    IntelliJ-inställningar (Java 17, output-mapp)
├── MinRobot.iml              IntelliJ-modulen (källkod i src, Robocode-biblioteket)
├── README.md
├── docs/                     En beskrivning per robot, med testresultat, och installation.md
└── src/
    └── grupp5/
        ├── EnemyInfo.java          gemensam: information om en motståndare
        ├── TeammateInfo.java       gemensam: en lagkamrats position
        ├── PeterTeamRobot.java     Ledare
        ├── MinnaTeamRobot.java     Tank
        ├── JonTeamRobot.java       Jägare
        └── LeoTeamRobot.java       Livvakt
```

Mappen `out/` skapas när projektet byggs och läggs inte upp på GitHub (den står i `.gitignore`).

## Köra laget

Så här bygger ni projektet, kopplar det till Robocode och skapar laget: [docs/installation.md](docs/installation.md).
