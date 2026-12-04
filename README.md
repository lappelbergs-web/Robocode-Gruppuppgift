# Robocode – Gruppuppgift (grupp5)

Ett lag med fyra robotar som strider tillsammans i [Robocode](https://robocode.sourceforge.io/).
Varje gruppmedlem har en egen robot med en egen roll. Robotarna samarbetar genom att skicka
meddelanden till varandra under striden.

## Laget

| Robot | Ägare | Roll | Radar | Startenergi | Färg |
|---|---|---|---|---|---|
| `PeterTeamRobot` | Peter | **Ledare** | Ja | 200 | Grå/röd |
| `MinnaTeamRobot` | Minna | **Tank** | Ja | 100 | Lila/rosa |
| `JonTeamRobot` | Jon | **Prickskytt** | Ja | 100 | Grön |
| `LeoTeamRobot` | Leo | **Livvakt** | Ja | 100 | Blå |

- **Ledare (Peter):** står först i laget och får därför 200 i energi. Spanar och cirklar runt målet på medelavstånd.
- **Tank (Minna):** slåss på nära håll (cirka 200 pixlar) med hårda skott och ramar motståndare den krockar med. Drar sig undan och skjuter svagare när energin börjar ta slut.
- **Prickskytt (Jon):** håller sig långt bort (cirka 400 pixlar), skjuter snabba kulor bara när kanonen pekar exakt rätt och byter riktning ofta så att den är svår att träffa.
- **Livvakt (Leo):** håller sig nära ledaren, snett mellan honom och hotet (så att han inte står i ledarens skottlinje), och skjuter på den fiende som är närmast ledaren. Blir en vanlig krigare om ledaren dör.

Mer om varje robot: [Peter](docs/peter.md) · [Minna](docs/minna.md) · [Jon](docs/jon.md) · [Leo](docs/leo.md)

## Så samarbetar robotarna

Alla robotar ärver från `TeamRobot` och skickar två sorters meddelanden till laget:

| Meddelande | Innehåll | Skickas |
|---|---|---|
| `TeammateInfo` | Robotens namn och position | Varje tur |
| `EnemyInfo` | Fiendens namn, position, riktning, fart, energi och när den sågs | När en robot ser en fiende |

Det används till tre saker:

1. **Gemensamt mål ("focus fire"):** Ledaren, Tanken och Prickskytten skjuter alla på fienden med lägst energi, så att laget slår ut en motståndare i taget.
2. **Inga skott på lagkamrater ("friendly fire"):** en robot siktar aldrig på en lagkamrat (`isTeammate`) och håller elden om en lagkamrat står inom 40 pixlar från skottlinjen.
3. **Förutsägelse:** robotarna siktar dit fienden kommer att vara när kulan når fram, inte dit den är nu.

Varje robot sparar också motståndarna i en `ArrayList<EnemyInfo>`, som används när den väljer mål.

> **Viktigt:** De två meddelandeklasserna är gemensamma för alla robotar. Ändras något i dem måste
> det göras på `main` och sedan tas in i allas grenar, annars slutar robotarna förstå varandra.

## Projektstruktur

```
Robocode-Gruppuppgift/
├── .idea/                    IntelliJ-inställningar (delas så att projektet går att öppna direkt)
├── MinRobot.iml              IntelliJ-modulen
├── README.md
├── docs/                     En kort beskrivning per robot
└── src/
    └── grupp5/               Alla robotar och meddelandeklasser ligger här
        ├── TeammateInfo.java       (gemensam)
        ├── EnemyInfo.java          (gemensam)
        ├── PeterTeamRobot.java     (peter-branch)
        ├── MinnaTeamRobot.java     (minna-branch)
        ├── JonTeamRobot.java       (jon-branch)
        └── LeoTeamRobot.java       (leo-branch)
```

Mappen `out/` skapas när projektet byggs och ska **inte** läggas upp på GitHub (den står i `.gitignore`).

## Kom igång

### 1. Installera
- **Robocode 1.12.0:** kör `robocode-1.12.0-setup.jar` och installera till `C:\robocode`.
- **JDK 25** (Java Development Kit). IntelliJ kan ladda ner den åt dig om den saknas.
  Robocode körs med den Java-version som är installerad på datorn (kontrollera med `java -version`).

### 2. Öppna projektet i IntelliJ
1. Klona repot: `git clone https://github.com/lappelbergs-web/Robocode-Gruppuppgift.git`
2. **File → Open** och välj mappen `Robocode-Gruppuppgift`.
3. **File → Project Structure:**
   - **Project → SDK:** 25. **Language level:** 17.
   - **Project → Compiler output:** `<projektmappen>\out` (slutar på `\out`, inget efter).
   - **Modules → MinRobot → Sources:** `src` ska vara markerad som **Sources** (blå).
   - **Modules → MinRobot → Paths:** **Inherit project compile output path**.
   - **Modules → MinRobot → Dependencies:** `C:\robocode\libs` (lägg till med **+ → JARs or Directories** om den saknas eller är röd).
4. **File → Settings → Build, Execution, Deployment → Compiler → Java Compiler:**
   **Project bytecode version:** 17. Då går robotarna att köra med Java 17 eller nyare.
5. **Build → Rebuild Project.** Nu skapas `out/production/MinRobot/grupp5/` med sex `.class`-filer.

### 3. Koppla Robocode till projektet
I Robocode: **Options → Preferences → Development Options → Add** och välj
`<projektmappen>\out\production\MinRobot`.

Sökvägen ska sluta på `\out\production\MinRobot`, inte på `\out` och inte på `\grupp5`.
Ha bara **en** sökväg i listan.

### 4. Skapa laget
I Robocode: **Robot → Team → Create Team** och lägg till robotarna i den här ordningen
(den första blir ledare och får 200 i energi). Ge laget ett namn utan mellanslag,
till exempel `Group5Team`:

1. `grupp5.PeterTeamRobot`
2. `grupp5.MinnaTeamRobot`
3. `grupp5.JonTeamRobot`
4. `grupp5.LeoTeamRobot`

### 5. Strid
**Battle → New**, välj **laget** (en rad, till exempel `grupp5.Group5Team`) och några motståndare,
till exempel `sampleteam.MyFirstTeam`. Välj inte paketet `grupp5` eller robotarna var för sig:
då är de inte ett lag och skjuter på varandra.
Klicka på en robots namn i listan till höger under striden för att öppna dess konsol.

### Felsökning: robotarna syns inte i Robocode
Starta Robocode från en terminal (`cd C:\robocode` och `.\robocode.bat`) och läs felraderna.

| Felmeddelande | Orsak | Lösning |
|---|---|---|
| `class file version 71.0 ... up to 69.0` | Klasserna är byggda för en nyare Java än den som kör Robocode | Sätt bytecode version 17 (steg 2.4) och bygg om |
| `production.MinRobot.grupp5...` i robotens namn | Sökvägen i Robocode pekar en nivå för högt | Ändra till `...\out\production\MinRobot` (steg 3) |
| Ingen `out`-mapp efter Rebuild | `src` är inte markerad som källkod | Högerklicka på `src` → **Mark Directory as → Sources Root** |

Efter ändringar: stäng Robocode, ta bort `C:\robocode\robots\robot.database` och starta igen.

## Arbetssätt i Git

| Gren | Innehåll |
|---|---|
| `testrobots-branch` | **Arbetsgren.** Hela laget: alla fyra robotar, gemensamma klasser och dokumentation |
| `main` | Slutversionen för inlämning. Fylls på från `testrobots-branch` med en pull request |

1. Alla arbetar på `testrobots-branch`.
2. Hämta alltid senaste versionen innan du ändrar något: `git pull`.
3. Ändra bara i din egen robot och din egen fil i `docs/`. Ändringar i de gemensamma
   klasserna (`EnemyInfo`, `TeammateInfo`) bestäms tillsammans.
4. Bygg och testa laget innan du pushar.
5. När laget är klart: en **pull request** från `testrobots-branch` till `main`.
