# Awesome Garn

Awesome Garn er en JavaFX-applikation til at registrere og holde overblik over en garnbeholdning.
Applikationen understøtter oprettelse, redigering og sletning af garnposter samt filtrering,
fritekstsøgning, sortering og statistik.

## Funktioner

- Registrér farve, primært materiale, samlet vægt og antal nøgler.
- Tilføj valgfrie oplysninger om fiberkomposition, producent, indfarvningsnummer, pindetykkelse og vask.
- Redigér og slet poster med bekræftelse.
- Filtrér på farve, materiale, producent og pindetykkelse.
- Søg på tværs af postens oplysninger.
- Sortér oversigten og se summer for de viste poster.
- Se samlet vægt, antal nøgler og materialefordeling i statistikvisningen.
- Gem beholdningen lokalt i `data/yarn.bin`.

## Krav

- JDK med support til JavaFX25 eller nyere.
- JavaFX-modulerne `javafx.controls` og `javafx.fxml`, enten fra en JavaFX-SDK eller en JDK-distribution
  med JavaFX.
- IntelliJ IDEA (projektet indeholder `SEM-agarn.iml`).

## Åbn og kør i IntelliJ

1. Åbn projektmappen i IntelliJ IDEA.
2. Vælg et JDK med inkluderet JavaFX som Project SDK. Brug JavaFX-SDK eller en JDK-distribution, der inkluderer JavaFX.
3. Kontrollér, at `src` er Sources Root, og at `resources` er Resources Root.
4. Opret en Application-run configuration med `awesomegarn.Main` som Main class og projektmappen som
   Working directory.
5. Hvis JavaFX ikke er inkluderet i runtime, angiv JavaFX SDK'ens `lib`-mappe og moduler som VM-options:

   ```text
   --module-path "C:\path\to\javafx-sdk\lib" --add-modules javafx.controls,javafx.fxml
   ```

Ved første opstart oprettes beholdningen, når en ændring gemmes. Filen gemmes relativt til
arbejdsmappen i `data/yarn.bin`.

## Projektstruktur

- `src/awesomegarn/domain`: garnposter, enums og statistikdata.
- `src/awesomegarn/persistence`: `DataManager` og filbaseret persistence.
- `src/awesomegarn/presentation/core`: navigation, controllerfabrik, validering og forretningslogik.
- `src/awesomegarn/presentation/controllers`: JavaFX-controllere.
- `resources/fxml`: applikationens vinduer, sider og dialoger.
- `resources/css` og `resources/images`: styling og grafik.

## Lagring og fejl

Garnbeholdningen serialiseres lokalt til `data/yarn.bin`. Lagerfejl vises i applikationens dialog.
Sørg for, at programmet har skriveadgang til projektets arbejdsmappe.
