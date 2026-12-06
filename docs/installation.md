# Installation och arbetssätt

Hur projektet byggs, kopplas till Robocode och hur gruppen arbetar i Git.
Tillbaka till [README](../README.md).

## Bygga och köra laget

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

## Om robotarna inte syns i Robocode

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
