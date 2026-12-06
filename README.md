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
  och cirklar runt målet på medelavstånd. Blir han träffad ofta håller han större avstånd.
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
| Peter | `hitsTaken` | Efter 3 träffar: håller 400 pixlar i stället för 250 | Backar undan |
| Minna | `missedShots`, `ramTurnsLeft` | Efter 5 missar: går närmare (150 pixlar). Efter krock med motståndare: ramar i 20 turer | Ramar motståndare, backar från lagkamrater |
| Jon | `hitsTaken`, `wallsHit`, listan `enemies` | Efter 2 träffar: byter riktning dubbelt så ofta. Varje väggträff ökar avståndet han håller till väggen. Jämför målets energi med förra gången för att se om det har skjutit | Backar undan och skjuter tillbaka på motståndare |
| Leo | `hitsTaken`, `dodgeTurnsLeft` | Efter 4 träffar: slutar vakta. Efter träff: väjer i 8 turer | Byter sida om ledaren, väjer för motståndare |

## Projektstruktur

```
Robocode-Gruppuppgift/
├── .idea/                    IntelliJ-inställningar (Java 17, output-mapp)
├── MinRobot.iml              IntelliJ-modulen (källkod i src, Robocode-biblioteket)
├── README.md
├── docs/                     En beskrivning per robot, med testresultat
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

## Kom igång

### 1. Installera
- **Robocode 1.12.0:** kör `robocode-1.12.0-setup.jar` och installera till `C:\robocode`.
- **JDK 25** (Java Development Kit). IntelliJ kan ladda ner den åt dig.

### 2. Öppna och bygg i IntelliJ
1. Klona repot: `git clone https://github.com/lappelbergs-web/Robocode-Gruppuppgift.git`
2. **File → Open** och välj mappen `Robocode-Gruppuppgift`.
3. Projektets inställningar följer med i repot. Om IntelliJ säger att SDK saknas:
   **File → Project Structure → Project → SDK** och välj din JDK 25.
4. **Build → Rebuild Project.** Nu ska `out\production\MinRobot\grupp5\` innehålla sex `.class`-filer.

Robotarna byggs för Java 17, så de går att köra i Robocode med Java 17 eller nyare.

### 3. Koppla Robocode till projektet
I Robocode: **Options → Preferences → Development Options → Add** och välj
`<projektmappen>\out\production\MinRobot`.

Sökvägen ska sluta på `\out\production\MinRobot`, inte på `\out` och inte på `\grupp5`.
Ha bara **en** sökväg i listan.

### 4. Skapa laget
I Robocode: **Robot → Team → Create Team** och lägg till robotarna i den här ordningen.
Den första blir ledare och får 200 i energi.

1. `grupp5.PeterTeamRobot`
2. `grupp5.MinnaTeamRobot`
3. `grupp5.JonTeamRobot`
4. `grupp5.LeoTeamRobot`

Ge laget ett namn utan mellanslag, till exempel `Group5Team`.

### 5. Strid
**Battle → New**, välj **laget** (en rad, till exempel `grupp5.Group5Team`) och några motståndare,
till exempel `sampleteam.MyFirstTeam`. Välj inte paketet `grupp5` eller robotarna var för sig:
då är de inte ett lag och skjuter på varandra.

Klicka på en robots namn i listan till höger under striden för att öppna dess konsol.

## Felsökning

Starta Robocode från en terminal (`cd C:\robocode` och `.\robocode.bat`) och läs felraderna.

| Problem | Orsak | Lösning |
|---|---|---|
| `class file version ... only recognizes class file versions up to ...` | Klasserna är byggda för en nyare Java än den som kör Robocode | **Settings → Build, Execution, Deployment → Compiler → Java Compiler → Project bytecode version:** 17, och bygg om |
| `production.MinRobot.grupp5...` i robotens namn | Sökvägen i Robocode pekar en nivå för högt | Ändra till `...\out\production\MinRobot` |
| `package robocode does not exist` | Robocode-biblioteket hittas inte | **Project Structure → Modules → Dependencies → + → JARs or Directories** och välj `C:\robocode\libs` |
| Ingen `out`-mapp efter Rebuild | `src` är inte markerad som källkod | Högerklicka på `src` → **Mark Directory as → Sources Root** |
| Robotarna skjuter på varandra | De startades var för sig, inte som lag | Skapa laget (steg 4) och välj laget i striden |

Efter ändringar: stäng Robocode, ta bort `C:\robocode\robots\robot.database` och starta igen.

## Arbetssätt i Git

`main` innehåller alltid en fungerande version av hela laget.

1. Hämta senaste versionen: `git checkout main` och `git pull`.
2. Skapa en ny gren för det du ska ändra eller testa, till exempel `git checkout -b leo-test-dodge`.
3. Ändra bara i din egen robot och din egen fil i `docs/`. Ändringar i de gemensamma
   klasserna (`EnemyInfo`, `TeammateInfo`) bestäms tillsammans, annars kan robotarna sluta
   förstå varandras meddelanden.
4. Bygg och testa hela laget innan du pushar: `git push origin <grenens namn>`.
5. Skapa en **pull request** till `main` på GitHub.
