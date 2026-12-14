# AwesomeGarn

EN JavaFX-desktop applikation til at holde styr på sin personlige garnbeholdning.
Projektet er udviklet som 1. semesters gruppeprojekt på VIA University College (Softwareteknologi).

Programmet er til én bruger og gemmer alt lokalt, så der er ingen server eller internetforbindelse involveret.

## Funktioner

- **Overblik over beholdningen:** se alle registrerede garn i en tabel.
- **Opret, redigér og slet garn:** slet kræver bekræftelse, og fejl vises i en dialog.
- **Sortering:** klik på en kolonneoverskrift for at sortere (dansk alfabetisk sortering, og tomme værdier havner altid til sidst).
- **Filtrering og søgning:** filtrér på farve, materiale, producent og pindetykkelse, og kombinér med fri søgetekst.
- **Statistik:** samlet antal garntyper, nøgler og vægt samt fordeling på materialer i et diagram.

### Hvad et garn indeholder

| Type | Felter |
|------|--------|
| Obligatorisk | farve, primært materiale, vægt (gram), antal nøgler |
| Valgfrit | fibersammensætning, producent, farvepartinummer, anbefalet pindetykkelse, vaskeanvisning |

- **Farver:** rød, gul, grøn, blå, orange, lilla
- **Materialer:** uld, polyester, akryl, bomuld
- **Vaskeanvisning:** håndvask, 20, 30, 40, 50, 60 eller 90 °C

## Teknologi

- Java (kræver mindst Java 16, da koden bruger `record` og `switch`-udtryk)
- JavaFX (`javafx.controls` og `javafx.fxml`)
- FXML til layout og CSS til styling
- Lagring via Java-serialisering til filen `data.bin`

## Projektstruktur

```
.
├── src/awesomegarn/
│   ├── RunApplication.java        # Startpunkt (JavaFX Application)
│   ├── domain/                    # Forretningslogik og modeller
│   │   ├── Yarn.java              # Garnpost med validering (uforanderlig)
│   │   ├── Material.java, YarnColor.java, WashingInstruction.java
│   │   ├── YarnValidationException.java
│   │   └── statistics/            # InventoryStatistics, PerMaterialStatistics
│   ├── persistence/               # Datalag
│   │   ├── DataManager.java       # Interface (eneste indgang til data)
│   │   ├── FileDataManager.java   # Implementering der gemmer i data.bin
│   │   ├── DataContainer.java
│   │   └── DataStorageException.java
│   └── presentation/              # JavaFX-controllere
│       ├── core/                  # ViewManager, ControllerFactory m.m.
│       ├── shell/                 # MainViewController
│       ├── yarnmanagement/        # Oversigt, tilføj/redigér, sortering og filtre
│       ├── statistics/            # StatisticsController
│       └── dialogs/               # Bekræft-slet og fejldialog
└── resources/
    ├── fxml/                      # Visninger (MainView, YarnOverview, YarnForm, Statistics, dialoger)
    ├── css/style.css
    └── icons/                     # Ikoner til garnfarver, vaskeanvisninger m.m.
```

Arkitekturen er lagdelt i **presentation → domain → persistence**.
Controllerne kender kun `DataManager`-interfacet og ikke den konkrete filimplementering.

## Kom i gang

### Forudsætninger

- JDK 16 eller nyere
- [JavaFX SDK](https://gluonhq.com/products/javafx/) (samme hovedversion som dit JDK)

### Kør i en IDE (fx IntelliJ IDEA)

1. Åbn projektmappen, og markér `src` som *Sources Root* og `resources` som *Resources Root*.
2. Tilføj JavaFX SDK'ets `lib`-mappe som bibliotek.
3. Tilføj VM-optionerne:
   ```
   --module-path /sti/til/javafx-sdk/lib --add-modules javafx.controls,javafx.fxml
   ```
4. Kør hovedklassen `awesomegarn.RunApplication`.


## Data

Beholdningen gemmes i `data.bin` i den mappe, programmet køres fra.
Filen oprettes automatisk ved første start, og hver ændring gemmes med det samme.
Filen er binær (serialiseret), så den kan ikke redigeres i hånden.
Der medføler et testdatasæt `testdata.bin` som er lokaliseret i samme mappe. 
Ændre filnavnet i `FileDataManager.java` for at benytte dette. 

## Gruppe 4
Ida Dixen Skaarup Wölm <br>
Kristian Damgaard Laugesen <br>
Elias Povlsen <br>
Victor Augusto Yangali Quintanilla <br>
Sofie Vejvad Lorenzen

