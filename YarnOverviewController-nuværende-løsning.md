Denne controller er et godt eksempel på **JavaFX i præsentationslaget (MVC/MVP)**, hvor controlleren binder brugergrænsefladen sammen med domænelaget (`Yarn`) og persistenslaget (`DataManager`).

Jeg fokuserer især på **filtrering**, da det ofte er det mest interessante til eksamen.

# Overordnet ansvar

`YarnOverviewController` styrer:

- Filter\-dropdowns (farve, materiale, producent, pindestørrelse)
- Søgefelt
- Sortering
- Tabellen med garn
- Summeringer (vægt og antal nøgler)
- Tomme visninger ("ingen garn", "ingen resultater")
- Rediger\- og slet\-knapper

Arkitekturmæssigt:

```PlainText
Bruger
   ↓
JavaFX GUI (FXML)
   ↓
YarnOverviewController
   ↓
DataManager
   ↓
Yarn objekter
```

---

# JavaFX\-initialisering

Når vinduet åbnes, kalder JavaFX:

```Java
@Override
public void initialize(URL url, ResourceBundle resourceBundle)
```

Denne metode køres automatisk efter FXML er blevet indlæst.

Her sker tre ting:

```Java
setupColumns();
```

Opsætter tabellens kolonner.

---

```Java
colorFilter.valueProperty().addListener(...)
```

Opsætter listeners på alle filtre.

---

```Java
refresh();
```

Indlæser data første gang.

---

# Filtrering

Controlleren indeholder ét filterobjekt:

```Java
private final YarnFilter filter = new YarnFilter();
```

Dette objekt holder de aktuelle filterværdier.

Eksempel:

```Java
Farve = Rød
Materiale = Uld
Producent = Drops
Nål = 4.0
Søg = "alpaca"
```

---

## Når brugeren vælger en farve

```Java
colorFilter.valueProperty().addListener(
    (observable, oldValue, newValue) -> {
        if (updatingFilterSelections) return;

        filter.setColor(
            newValue == null ? null : newValue.value()
        );

        refreshTable();
    }
);
```

Eksempel:

Brugeren vælger:

```PlainText
Rød
```

Så udføres:

```Java
filter.setColor(YarnColor.RED);
```

Derefter:

```Java
refreshTable();
```

som genopbygger tabellen.

---

# Hvorfor bruges updatingFilterSelections?

Bemærk:

```Java
if (updatingFilterSelections) return;
```

Når programmet selv ændrer comboboxen:

```Java
combo.setValue(...)
```

udløses listeneren også.

Man ønsker ikke:

```PlainText
Program ændrer ComboBox
↓
Listener aktiveres
↓
refreshTable()
↓
listener igen
↓
...
```

Derfor bruges flaget:

```Java
private boolean updatingFilterSelections;
```

som blocker lytterne midlertidigt.

---

# Søgefeltet

```Java
searchField.textProperty().addListener(
    (obs, oldValue, newValue) -> {
        filter.setSearchText(newValue);
        refreshTable();
    }
);
```

Hver gang brugeren skriver:

```PlainText
a
al
alp
alpa
alpac
alpaca
```

opdateres filteret automatisk.

Dette kaldes:

### Live Search

eller

### Reactive UI

---

# Hvor sker selve filtreringen?

Den vigtigste linje er her:

```Java
List<Yarn> visible =
    all.stream()
       .filter(filter::matches)
       .collect(Collectors.toList());
```

---

## Først hentes alt garn

```Java
List<Yarn> all =
    dataManager.getAllYarns();
```

Eksempel:

```PlainText
1. Drops Alpaca
2. Hjertegarn Wool
3. Sandnes Merino
4. Drops Merino
```

---

## Stream API

```Java
all.stream()
```

laver listen om til en stream.

```Java
Stream<Yarn>
```

---

## filter(filter::matches)

Dette svarer til:

```Java
all.stream()
     .filter(yarn -> filter.matches(yarn))
```

For hvert garn spørger Java:

```Java
matcher garnet filtrene?
```

Hvis ja:

```Java
true
```

bevares objektet.

Hvis nej:

```Java
false
```

fjernes det.

---

## Eksempel

Antag:

```Java
filter.setColor(RED);
```

og listen:

```PlainText
Rød
Blå
Rød
Grøn
```

Så kalder Java:

```Java
matches(rød)   -> true
matches(blå)   -> false
matches(rød)   -> true
matches(grøn)  -> false
```

Resultat:

```PlainText
Rød
Rød
```

---

# Hvordan ser matches() typisk ud?

Noget i stil med:

```Java
public boolean matches(Yarn yarn) {

    if(color != null &&
       yarn.getColor() != color)
        return false;

    if(material != null &&
       yarn.getMaterial() != material)
        return false;

    if(manufacturer != null &&
       !manufacturer.equals(
           yarn.getManufacturer()))
        return false;

    return true;
}
```

Altså:

```PlainText
Farve filter
AND
Materiale filter
AND
Producent filter
AND
Søgetekst
```

Alle betingelser skal være opfyldt.

---

# Hvordan opbygges filtrene?

Se metoden:

```Java
refreshFilterOptions()
```

---

## Producenter

```Java
List<String> manufacturers =
    yarns.stream()
         .map(Yarn::getManufacturer)
         .filter(value -> value != null && !value.isBlank())
         .distinct()
         .sorted(String.CASE_INSENSITIVE_ORDER)
         .collect(Collectors.toList());
```

Eksempel:

Før:

```PlainText
Drops
Drops
Hjertegarn
Sandnes
Drops
```

---

### distinct()

Fjerner dubletter.

Resultat:

```PlainText
Drops
Hjertegarn
Sandnes
```

---

### sorted()

Sorterer alfabetisk.

```PlainText
Drops
Hjertegarn
Sandnes
```

---

# FilterChoice

I ComboBoxen gemmes ikke bare tekst.

I stedet bruges:

```Java
FilterChoice<T>
```

---

Definition:

```Java
private record FilterChoice<T>(
    String label,
    T value
)
```

Eksempel:

```Java
new FilterChoice<>("Rød", YarnColor.RED)
```

Viser:

```PlainText
Rød
```

men indeholder:

```Java
YarnColor.RED
```

---

# "Alle"

Denne metode:

```Java
filterChoices(...)
```

tilføjer altid:

```Java
new FilterChoice<>("Alle", null)
```

som første valg.

Resultat:

```PlainText
Alle
Rød
Blå
Grøn
Sort
```

---

Når brugeren vælger:

```PlainText
Alle
```

så bliver værdien:

```Java
null
```

som betyder:

```PlainText
intet filter aktivt
```

---

# Sortering

Når der klikkes på kolonneoverskriften:

```Java
@FXML
private void onSortHeaderClicked(MouseEvent event)
```

---

Kolonne\-id:

```Java
String id =
    ((Node) event.getSource()).getId();
```

Eksempel:

```PlainText
COLOR
```

---

Omsættes til enum:

```Java
SortOption.SortField field =
    SortOption.SortField.valueOf(id);
```

Resultat:

```Java
SortField.COLOR
```

---

Derefter:

```Java
sort =
    new SortOption(field, ascending);
```

---

I `refreshTable()`:

```Java
visible.sort(sort.comparator());
```

Comparatoren bestemmer rækkefølgen.

Eksempel:

```Java
Comparator.comparing(
    Yarn::getWeight
);
```

---

# JavaFX TableView

Alle kolonner arbejder faktisk direkte med hele Yarn\-objektet:

```Java
colorColumn.setCellValueFactory(
    cell ->
        new SimpleObjectProperty<>(
            cell.getValue()
        )
);
```

Her gemmes hele:

```Java
Yarn
```

i cellen.

---

Derefter bestemmes visningen af:

```Java
setCellFactory(...)
```

Eksempel:

```Java
weightColumn.setCellFactory(...)
```

som laver

```PlainText
350 g
```

---

Mens:

```Java
colorColumn
```

viser

```PlainText
[ikon] Rød
```

---

# Metodereference

Denne notation:

```Java
filter::matches
```

er en metodereference.

Svarende til:

```Java
yarn -> filter.matches(yarn)
```

---

Andre eksempler i koden:

```Java
Yarn::getManufacturer
```

svarer til:

```Java
y -> y.getManufacturer()
```

---

```Java
NumberText::plainExact
```

svarer til:

```Java
x -> NumberText.plainExact(x)
```

---

# Generic metoder

Denne:

```Java
private static <T>
List<FilterChoice<T>> filterChoices(...)
```

kan bruges til alle typer.

For eksempel:

```Java
FilterChoice<YarnColor>
```

eller

```Java
FilterChoice<Material>
```

eller

```Java
FilterChoice<Double>
```

Samme metode genbruges til alle filtre.

---

# refreshTable() er controllerens kernemetode

Denne metode udfører:

### 1\. Hent data

```Java
getAllYarns()
```

### 2\. Filtrer

```Java
filter.matches(...)
```

### 3\. Sorter

```Java
visible.sort(...)
```

### 4\. Opdater tabel

```Java
yarnTable.setItems(...)
```

### 5\. Opdater tom\-tilstande

```Java
noYarnState
noMatchState
```

### 6\. Beregn summer

```Java
sum()
```

### 7\. Opdater labels

```Java
Samlet vægt
Antal nøgler
Viser X af Y
```

---

# Til eksamen: Forklaring af filtrering

Hvis du skal forklare filtreringsmekanismen kort:

> Controlleren bruger et `YarnFilter`\-objekt til at gemme brugerens valgte kriterier. Når et filter eller søgefelt ændres, opdateres filterobjektet, hvorefter `refreshTable()` kaldes. Her hentes alle garnobjekter fra `DataManager`, og Java Stream API anvendes til at filtrere listen med `filter(filter::matches)`. Metoden `matches()` afgør for hvert `Yarn`\-objekt, om det opfylder de valgte kriterier. De matchende objekter sorteres derefter og vises i JavaFX `TableView`. Dette giver en dynamisk og reaktiv brugeroplevelse, hvor tabellen opdateres automatisk når brugeren ændrer filtre eller søgetekst.

