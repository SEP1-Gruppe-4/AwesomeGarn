Ja. Man kan erstatte **Streams** med almindelige `for`\-løkker og erstatte den generiske `FilterChoice<T>` med fire konkrete klasser:

- `ColorChoice`
- `MaterialChoice`
- `ManufacturerChoice`
- `NeedleChoice`

JavaFX\-klasser som `ComboBox`, `TableView` og `TableColumn` er selv generiske. Derfor bør man ikke fjerne *alle* `<>`, da alternativet er raw types og dårlig typesikkerhed. Løsningen nedenfor undgår derimod:

- Egne generiske metoder som `private static <T> ...`
- En generisk `FilterChoice<T>`
- Streams
- `Function<T, String>`
- Metodereferencer som `filter::matches`
- `Collectors.toList()`
- `mapToDouble()` og `mapToInt()`

# 1\. Erstat de generiske ComboBox\-typer

Den oprindelige kode:

```Java
@FXML private ComboBox<FilterChoice<YarnColor>> colorFilter;
@FXML private ComboBox<FilterChoice<Material>> materialFilter;
@FXML private ComboBox<FilterChoice<String>> manufacturerFilter;
@FXML private ComboBox<FilterChoice<Double>> needleFilter;
```

kan erstattes med:

```Java
@FXML private ComboBox<ColorChoice> colorFilter;
@FXML private ComboBox<MaterialChoice> materialFilter;
@FXML private ComboBox<ManufacturerChoice> manufacturerFilter;
@FXML private ComboBox<NeedleChoice> needleFilter;
```

Her får hver ComboBox sin egen konkrete type.

Det giver mere kode, men koden bliver ofte lettere at forstå for begyndere.

---

# 2\. Erstat `FilterChoice<T>` med konkrete klasser

Den oprindelige record:

```Java
private record FilterChoice<T>(String label, T value) {
    @Override
    public String toString() {
        return label;
    }
}
```

erstattes med fire konkrete klasser.

## Farvevalg

```Java
private static class ColorChoice {
    private final String label;
    private final YarnColor value;

    public ColorChoice(String label, YarnColor value) {
        this.label = label;
        this.value = value;
    }

    public YarnColor getValue() {
        return value;
    }

    @Override
    public String toString() {
        return label;
    }
}
```

## Materialevalg

```Java
private static class MaterialChoice {
    private final String label;
    private final Material value;

    public MaterialChoice(String label, Material value) {
        this.label = label;
        this.value = value;
    }

    public Material getValue() {
        return value;
    }

    @Override
    public String toString() {
        return label;
    }
}
```

## Producentvalg

```Java
private static class ManufacturerChoice {
    private final String label;
    private final String value;

    public ManufacturerChoice(String label, String value) {
        this.label = label;
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return label;
    }
}
```

## Pindestørrelsesvalg

```Java
private static class NeedleChoice {
    private final String label;
    private final Double value;

    public NeedleChoice(String label, Double value) {
        this.label = label;
        this.value = value;
    }

    public Double getValue() {
        return value;
    }

    @Override
    public String toString() {
        return label;
    }
}
```

`toString()` er vigtig, fordi JavaFX bruger den til at bestemme, hvad der skal vises i ComboBoxen.

Eksempel:

```Java
ColorChoice choice = new ColorChoice("Rød", YarnColor.RED);
```

ComboBoxen viser:

```PlainText
Rød
```

Programmet arbejder med:

```Java
YarnColor.RED
```

---

# 3\. Erstat listenerne

De oprindelige listeners bruger:

```Java
newValue.value()
```

Da de nye klasser ikke er records, bruger vi almindelige getter\-metoder.

```Java
@Override
public void initialize(URL url, ResourceBundle resourceBundle) {
    setupColumns();

    colorFilter.valueProperty().addListener(
        (observable, oldValue, newValue) -> {
            if (updatingFilterSelections) {
                return;
            }

            if (newValue == null) {
                filter.setColor(null);
            } else {
                filter.setColor(newValue.getValue());
            }

            refreshTable();
        }
    );

    materialFilter.valueProperty().addListener(
        (observable, oldValue, newValue) -> {
            if (updatingFilterSelections) {
                return;
            }

            if (newValue == null) {
                filter.setMaterial(null);
            } else {
                filter.setMaterial(newValue.getValue());
            }

            refreshTable();
        }
    );

    manufacturerFilter.valueProperty().addListener(
        (observable, oldValue, newValue) -> {
            if (updatingFilterSelections) {
                return;
            }

            if (newValue == null) {
                filter.setManufacturer(null);
            } else {
                filter.setManufacturer(newValue.getValue());
            }

            refreshTable();
        }
    );

    needleFilter.valueProperty().addListener(
        (observable, oldValue, newValue) -> {
            if (updatingFilterSelections) {
                return;
            }

            if (newValue == null) {
                filter.setNeedleThickness(null);
            } else {
                filter.setNeedleThickness(newValue.getValue());
            }

            refreshTable();
        }
    );

    searchField.textProperty().addListener(
        (observable, oldValue, newValue) -> {
            filter.setSearchText(newValue);
            refreshTable();
        }
    );

    refresh();
}
```

Lambdaerne er stadig med, men det er ikke Streams. De er JavaFX\-listeners.

Hvis man også ønsker at undgå lambdaudtryk, kan den første listener skrives sådan:

```Java
colorFilter.valueProperty().addListener(
    new javafx.beans.value.ChangeListener<ColorChoice>() {
        @Override
        public void changed(
                javafx.beans.value.ObservableValue<? extends ColorChoice> observable,
                ColorChoice oldValue,
                ColorChoice newValue) {

            if (updatingFilterSelections) {
                return;
            }

            if (newValue == null) {
                filter.setColor(null);
            } else {
                filter.setColor(newValue.getValue());
            }

            refreshTable();
        }
    }
);
```

Det er dog mere omfattende og normalt ikke nødvendigt.

---

# 4\. Erstat `refreshFilterOptions()`

Den oprindelige metode bruger Streams til at:

- udtrække producenter
- fjerne `null` og tomme tekster
- fjerne dubletter
- sortere producenter
- udtrække pindestørrelser
- fjerne dubletter
- sortere pindestørrelser

Her er samme funktionalitet med almindelige løkker.

```Java
private void refreshFilterOptions() {
    List<Yarn> yarns = dataManager.getAllYarns();

    List<String> manufacturers = createManufacturerList(yarns);
    List<Double> needles = createNeedleList(yarns);

    List<ColorChoice> colors = createColorChoices();
    List<MaterialChoice> materials = createMaterialChoices();
    List<ManufacturerChoice> manufacturerChoices =
            createManufacturerChoices(manufacturers);
    List<NeedleChoice> needleChoices =
            createNeedleChoices(needles);

    updatingFilterSelections = true;

    try {
        YarnColor selectedColor = setColorChoices(
                colorFilter,
                colors,
                filter.getColor()
        );

        Material selectedMaterial = setMaterialChoices(
                materialFilter,
                materials,
                filter.getMaterial()
        );

        String selectedManufacturer = setManufacturerChoices(
                manufacturerFilter,
                manufacturerChoices,
                filter.getManufacturer()
        );

        Double selectedNeedle = setNeedleChoices(
                needleFilter,
                needleChoices,
                filter.getNeedleThickness()
        );

        filter.setColor(selectedColor);
        filter.setMaterial(selectedMaterial);
        filter.setManufacturer(selectedManufacturer);
        filter.setNeedleThickness(selectedNeedle);

    } finally {
        updatingFilterSelections = false;
    }
}
```

---

# 5\. Opret producentlisten uden Streams

Den oprindelige Stream\-kode er:

```Java
List<String> manufacturers = yarns.stream()
        .map(Yarn::getManufacturer)
        .filter(value -> value != null && !value.isBlank())
        .distinct()
        .sorted(String.CASE_INSENSITIVE_ORDER)
        .collect(Collectors.toList());
```

Den kan erstattes med:

```Java
private List<String> createManufacturerList(List<Yarn> yarns) {
    List<String> manufacturers = new ArrayList<>();

    for (Yarn yarn : yarns) {
        String manufacturer = yarn.getManufacturer();

        if (manufacturer == null) {
            continue;
        }

        if (manufacturer.isBlank()) {
            continue;
        }

        if (!containsManufacturerIgnoreCase(manufacturers, manufacturer)) {
            manufacturers.add(manufacturer);
        }
    }

    manufacturers.sort(String.CASE_INSENSITIVE_ORDER);

    return manufacturers;
}
```

Hjælpemetoden kontrollerer, om producenten allerede findes:

```Java
private boolean containsManufacturerIgnoreCase(
        List<String> manufacturers,
        String manufacturer) {

    for (String existingManufacturer : manufacturers) {
        if (existingManufacturer.equalsIgnoreCase(manufacturer)) {
            return true;
        }
    }

    return false;
}
```

## Hvorfor ikke bare bruge `contains()`?

Dette virker:

```Java
if (!manufacturers.contains(manufacturer)) {
    manufacturers.add(manufacturer);
}
```

Men `contains()` skelner mellem store og små bogstaver.

Det betyder, at følgende kunne blive opfattet som tre forskellige producenter:

```PlainText
Drops
DROPS
drops
```

Med `equalsIgnoreCase()` behandles de som samme producent.

---

# 6\. Opret listen over pindestørrelser uden Streams

Den oprindelige kode:

```Java
List<Double> needles = yarns.stream()
        .map(Yarn::getRecommendedNeedleThickness)
        .filter(value -> value != null)
        .distinct()
        .sorted()
        .collect(Collectors.toList());
```

erstattes med:

```Java
private List<Double> createNeedleList(List<Yarn> yarns) {
    List<Double> needles = new ArrayList<>();

    for (Yarn yarn : yarns) {
        Double needle = yarn.getRecommendedNeedleThickness();

        if (needle == null) {
            continue;
        }

        if (!needles.contains(needle)) {
            needles.add(needle);
        }
    }

    needles.sort(Comparator.naturalOrder());

    return needles;
}
```

Her betyder:

```Java
if (!needles.contains(needle))
```

at værdien kun tilføjes, hvis den ikke allerede findes.

Eksempel:

```PlainText
3.0
4.0
3.0
5.0
4.0
```

bliver til:

```PlainText
3.0
4.0
5.0
```

Derefter sorteres listen.

Man kan også undgå `Comparator` og skrive:

```Java
java.util.Collections.sort(needles);
```

---

# 7\. Opret farvevalg uden den generiske `filterChoices()`

Den oprindelige kode:

```Java
List<FilterChoice<YarnColor>> colors = filterChoices(
        Arrays.asList(YarnColor.values()),
        YarnColor::getLabel
);
```

erstattes med:

```Java
private List<ColorChoice> createColorChoices() {
    List<ColorChoice> choices = new ArrayList<>();

    choices.add(new ColorChoice("Alle", null));

    for (YarnColor color : YarnColor.values()) {
        ColorChoice choice = new ColorChoice(
                color.getLabel(),
                color
        );

        choices.add(choice);
    }

    return choices;
}
```

Hvis `YarnColor.values()` indeholder:

```PlainText
RED
BLUE
GREEN
```

bliver resultatet:

```PlainText
ColorChoice("Alle", null)
ColorChoice("Rød", RED)
ColorChoice("Blå", BLUE)
ColorChoice("Grøn", GREEN)
```

---

# 8\. Opret materialevalg

```Java
private List<MaterialChoice> createMaterialChoices() {
    List<MaterialChoice> choices = new ArrayList<>();

    choices.add(new MaterialChoice("Alle", null));

    for (Material material : Material.values()) {
        MaterialChoice choice = new MaterialChoice(
                material.getLabel(),
                material
        );

        choices.add(choice);
    }

    return choices;
}
```

---

# 9\. Opret producentvalg

```Java
private List<ManufacturerChoice> createManufacturerChoices(
        List<String> manufacturers) {

    List<ManufacturerChoice> choices = new ArrayList<>();

    choices.add(new ManufacturerChoice("Alle", null));

    for (String manufacturer : manufacturers) {
        ManufacturerChoice choice = new ManufacturerChoice(
                manufacturer,
                manufacturer
        );

        choices.add(choice);
    }

    return choices;
}
```

Her er label og værdi den samme:

```Java
new ManufacturerChoice("Drops", "Drops")
```

- Første `"Drops"` vises i ComboBoxen.
- Anden `"Drops"` bruges i filteret.

---

# 10\. Opret pindestørrelsesvalg

```Java
private List<NeedleChoice> createNeedleChoices(List<Double> needles) {
    List<NeedleChoice> choices = new ArrayList<>();

    choices.add(new NeedleChoice("Alle", null));

    for (Double needle : needles) {
        String label = NumberText.plainExact(needle);

        NeedleChoice choice = new NeedleChoice(
                label,
                needle
        );

        choices.add(choice);
    }

    return choices;
}
```

For eksempel:

```Java
new NeedleChoice("3,5", 3.5)
```

ComboBoxen viser `"3,5"`, mens programmet arbejder med `Double`\-værdien `3.5`.

---

# 11\. Erstat den generiske `setFilterChoices()`

Den oprindelige metode:

```Java
private static <T> T setFilterChoices(
        ComboBox<FilterChoice<T>> combo,
        List<FilterChoice<T>> choices,
        T selectedValue) {
    // ...
}
```

erstattes af fire konkrete metoder.

## Farve

```Java
private YarnColor setColorChoices(
        ComboBox<ColorChoice> combo,
        List<ColorChoice> choices,
        YarnColor selectedValue) {

    combo.setItems(FXCollections.observableArrayList(choices));

    ColorChoice selectedChoice = choices.get(0);

    for (ColorChoice choice : choices) {
        if (choice.getValue() == selectedValue) {
            selectedChoice = choice;
            break;
        }
    }

    combo.setValue(selectedChoice);

    return selectedChoice.getValue();
}
```

For enums som `YarnColor` kan man sammenligne med:

```Java
==
```

Det er den anbefalede måde at sammenligne enum\-værdier på.

---

## Materiale

```Java
private Material setMaterialChoices(
        ComboBox<MaterialChoice> combo,
        List<MaterialChoice> choices,
        Material selectedValue) {

    combo.setItems(FXCollections.observableArrayList(choices));

    MaterialChoice selectedChoice = choices.get(0);

    for (MaterialChoice choice : choices) {
        if (choice.getValue() == selectedValue) {
            selectedChoice = choice;
            break;
        }
    }

    combo.setValue(selectedChoice);

    return selectedChoice.getValue();
}
```

---

## Producent

```Java
private String setManufacturerChoices(
        ComboBox<ManufacturerChoice> combo,
        List<ManufacturerChoice> choices,
        String selectedValue) {

    combo.setItems(FXCollections.observableArrayList(choices));

    ManufacturerChoice selectedChoice = choices.get(0);

    for (ManufacturerChoice choice : choices) {
        String choiceValue = choice.getValue();

        if (selectedValue == null && choiceValue == null) {
            selectedChoice = choice;
            break;
        }

        if (selectedValue != null &&
                selectedValue.equals(choiceValue)) {
            selectedChoice = choice;
            break;
        }
    }

    combo.setValue(selectedChoice);

    return selectedChoice.getValue();
}
```

Her skal `String` ikke sammenlignes med `==`.

Forkert:

```Java
selectedValue == choiceValue
```

Korrekt:

```Java
selectedValue.equals(choiceValue)
```

---

## Pindestørrelse

```Java
private Double setNeedleChoices(
        ComboBox<NeedleChoice> combo,
        List<NeedleChoice> choices,
        Double selectedValue) {

    combo.setItems(FXCollections.observableArrayList(choices));

    NeedleChoice selectedChoice = choices.get(0);

    for (NeedleChoice choice : choices) {
        Double choiceValue = choice.getValue();

        if (selectedValue == null && choiceValue == null) {
            selectedChoice = choice;
            break;
        }

        if (selectedValue != null &&
                selectedValue.equals(choiceValue)) {
            selectedChoice = choice;
            break;
        }
    }

    combo.setValue(selectedChoice);

    return selectedChoice.getValue();
}
```

---

# 12\. Erstat den generiske `selectAll()`

Den oprindelige metode:

```Java
private static <T> void selectAll(
        ComboBox<FilterChoice<T>> combo) {

    combo.setValue(combo.getItems().get(0));
}
```

erstattes med fire konkrete metoder:

```Java
private void selectAllColors() {
    colorFilter.setValue(colorFilter.getItems().get(0));
}

private void selectAllMaterials() {
    materialFilter.setValue(materialFilter.getItems().get(0));
}

private void selectAllManufacturers() {
    manufacturerFilter.setValue(
            manufacturerFilter.getItems().get(0)
    );
}

private void selectAllNeedles() {
    needleFilter.setValue(needleFilter.getItems().get(0));
}
```

`onResetFilters()` bliver derfor:

```Java
@FXML
private void onResetFilters() {
    filter.reset();

    updatingFilterSelections = true;

    try {
        selectAllColors();
        selectAllMaterials();
        selectAllManufacturers();
        selectAllNeedles();
    } finally {
        updatingFilterSelections = false;
    }

    refreshTable();
}
```

---

# 13\. Filtrering uden Streams

Den oprindelige filtrering:

```Java
List<Yarn> visible = all.stream()
        .filter(filter::matches)
        .collect(Collectors.toList());
```

kan erstattes med en almindelig løkke:

```Java
List<Yarn> visible = new ArrayList<>();

for (Yarn yarn : all) {
    if (filter.matches(yarn)) {
        visible.add(yarn);
    }
}
```

Det gør præcis det samme:

1. Gå gennem alle garnobjekter.
2. Kontroller hvert objekt med `filter.matches(yarn)`.
3. Tilføj kun objektet, hvis resultatet er `true`.

---

# 14\. Filtrering direkte i controlleren

Hvis du også ønsker at undgå `YarnFilter.matches()`, kan controlleren selv kontrollere hvert kriterium.

```Java
private boolean matchesActiveFilters(Yarn yarn) {
    YarnColor selectedColor = filter.getColor();

    if (selectedColor != null &&
            yarn.getColor() != selectedColor) {
        return false;
    }

    Material selectedMaterial = filter.getMaterial();

    if (selectedMaterial != null &&
            yarn.getMaterial() != selectedMaterial) {
        return false;
    }

    String selectedManufacturer = filter.getManufacturer();

    if (selectedManufacturer != null) {
        String yarnManufacturer = yarn.getManufacturer();

        if (yarnManufacturer == null) {
            return false;
        }

        if (!selectedManufacturer.equalsIgnoreCase(yarnManufacturer)) {
            return false;
        }
    }

    Double selectedNeedle = filter.getNeedleThickness();

    if (selectedNeedle != null) {
        Double yarnNeedle = yarn.getRecommendedNeedleThickness();

        if (yarnNeedle == null) {
            return false;
        }

        if (!selectedNeedle.equals(yarnNeedle)) {
            return false;
        }
    }

    String searchText = filter.getSearchText();

    if (searchText != null && !searchText.isBlank()) {
        String normalizedSearch = searchText.trim().toLowerCase();

        if (!matchesSearchText(yarn, normalizedSearch)) {
            return false;
        }
    }

    return true;
}
```

Søgeteksten kan undersøges i relevante felter:

```Java
private boolean matchesSearchText(
        Yarn yarn,
        String normalizedSearch) {

    if (containsIgnoreCase(
            yarn.getManufacturer(),
            normalizedSearch)) {
        return true;
    }

    if (containsIgnoreCase(
            yarn.getDyeLotNumber(),
            normalizedSearch)) {
        return true;
    }

    if (containsIgnoreCase(
            yarn.getFiberComposition(),
            normalizedSearch)) {
        return true;
    }

    if (yarn.getColor() != null &&
            containsIgnoreCase(
                    yarn.getColor().getLabel(),
                    normalizedSearch)) {
        return true;
    }

    if (yarn.getMaterial() != null &&
            containsIgnoreCase(
                    yarn.getMaterial().getLabel(),
                    normalizedSearch)) {
        return true;
    }

    return false;
}
```

Hjælpemetoden:

```Java
private boolean containsIgnoreCase(
        String text,
        String normalizedSearch) {

    if (text == null) {
        return false;
    }

    return text.toLowerCase().contains(normalizedSearch);
}
```

Filtreringsløkken bliver så:

```Java
List<Yarn> visible = new ArrayList<>();

for (Yarn yarn : all) {
    if (matchesActiveFilters(yarn)) {
        visible.add(yarn);
    }
}
```

## Logikken bag `return false`

Metoden stopper, så snart ét kriterium ikke matcher.

Hvis brugeren har valgt:

- Farve: rød
- Materiale: uld
- Producent: Drops

skal garnet matche alle tre:

```PlainText
farve matcher
AND materiale matcher
AND producent matcher
```

Hvis farven ikke matcher, er der ingen grund til at kontrollere resten.

---

# 15\. Beregn summer uden Streams

Den oprindelige kode:

```Java
double totalWeight = visible.stream()
        .mapToDouble(Yarn::getWeight)
        .sum();

int totalSkeins = visible.stream()
        .mapToInt(Yarn::getNumberOfSkeins)
        .sum();
```

erstattes med:

```Java
double totalWeight = 0.0;
int totalSkeins = 0;

for (Yarn yarn : visible) {
    totalWeight = totalWeight + yarn.getWeight();
    totalSkeins = totalSkeins + yarn.getNumberOfSkeins();
}
```

Den kortere variant er:

```Java
for (Yarn yarn : visible) {
    totalWeight += yarn.getWeight();
    totalSkeins += yarn.getNumberOfSkeins();
}
```

---

# 16\. Samlet ny `refreshTable()`

Her er hele metoden uden Streams:

```Java
private void refreshTable() {
    List<Yarn> all = dataManager.getAllYarns();
    List<Yarn> visible = new ArrayList<>();

    // Filtrering med almindelig løkke
    for (Yarn yarn : all) {
        if (matchesActiveFilters(yarn)) {
            visible.add(yarn);
        }
    }

    // Sortering kan fortsat udføres med Comparator.
    visible.sort(sort.comparator());

    // JavaFX kræver en ObservableList til tabellen.
    yarnTable.setItems(
            FXCollections.observableArrayList(visible)
    );

    boolean emptyInventory = all.isEmpty();
    boolean noMatches =
            !emptyInventory && visible.isEmpty();

    boolean showTable =
            !emptyInventory && !noMatches;

    yarnTable.setVisible(showTable);
    yarnTable.setManaged(showTable);

    noYarnState.setVisible(emptyInventory);
    noYarnState.setManaged(emptyInventory);

    noMatchState.setVisible(noMatches);
    noMatchState.setManaged(noMatches);

    // Summering med almindelig løkke
    double totalWeight = 0.0;
    int totalSkeins = 0;

    for (Yarn yarn : visible) {
        totalWeight += yarn.getWeight();
        totalSkeins += yarn.getNumberOfSkeins();
    }

    weightSummaryLabel.setText(
            "Samlet vægt: "
                    + NumberText.grouped(totalWeight)
                    + " g"
    );

    skeinsSummaryLabel.setText(
            "Antal nøgler: " + totalSkeins
    );

    if (filter.isNarrowing()) {
        shownCountLabel.setText(
                "Viser "
                        + visible.size()
                        + " af "
                        + all.size()
                        + " garn"
        );
    } else {
        shownCountLabel.setText(
                all.size() + " garn"
        );
    }
}
```

---

# 17\. Kan `YarnFilter` også fjernes?

Ja. Man kan gemme filterværdierne direkte i controlleren:

```Java
private YarnColor selectedColor;
private Material selectedMaterial;
private String selectedManufacturer;
private Double selectedNeedle;
private String searchText = "";
```

Farvelisteneren bliver:

```Java
colorFilter.valueProperty().addListener(
    (observable, oldValue, newValue) -> {
        if (updatingFilterSelections) {
            return;
        }

        if (newValue == null) {
            selectedColor = null;
        } else {
            selectedColor = newValue.getValue();
        }

        refreshTable();
    }
);
```

Filtreringen kan så læse felterne direkte:

```Java
private boolean matchesActiveFilters(Yarn yarn) {
    if (selectedColor != null &&
            yarn.getColor() != selectedColor) {
        return false;
    }

    if (selectedMaterial != null &&
            yarn.getMaterial() != selectedMaterial) {
        return false;
    }

    if (selectedManufacturer != null) {
        String manufacturer = yarn.getManufacturer();

        if (manufacturer == null ||
                !selectedManufacturer.equalsIgnoreCase(manufacturer)) {
            return false;
        }
    }

    if (selectedNeedle != null) {
        Double needle =
                yarn.getRecommendedNeedleThickness();

        if (needle == null ||
                !selectedNeedle.equals(needle)) {
            return false;
        }
    }

    if (searchText != null && !searchText.isBlank()) {
        String normalizedSearch =
                searchText.trim().toLowerCase();

        if (!matchesSearchText(yarn, normalizedSearch)) {
            return false;
        }
    }

    return true;
}
```

Denne løsning virker, men `YarnFilter` er arkitekturmæssigt bedre, fordi filtertilstanden og filterlogikken samles i én separat klasse.

---

# Sammenligning

| Oprindelig løsning | Alternativ løsning |
| --- | --- |
| Én `FilterChoice<T>` | Fire konkrete Choice\-klasser |
| Én generisk `filterChoices()` | Fire konkrete `create...Choices()` |
| Én generisk `setFilterChoices()` | Fire konkrete `set...Choices()` |
| `stream().filter()` | `for`\-løkke med `if` |
| `map()` | Opret objekt inde i løkken |
| `distinct()` | `contains()` eller manuel søgning |
| `sorted()` | `List.sort()` eller `Collections.sort()` |
| `mapToDouble().sum()` | Variabel og løkke |
| Kortere kode | Mere eksplicit kode |
| Lettere at udvide | Lettere at følge trin for trin |

# Min faglige vurdering

Til undervisning er løkkeversionen ofte lettere at forklare, fordi man tydeligt kan se:

```Java
for (Yarn yarn : all) {
    if (matchesActiveFilters(yarn)) {
        visible.add(yarn);
    }
}
```

Men i den færdige applikation er den oprindelige løsning bedre, især den generiske `FilterChoice<T>`. Den:

- undgår gentagelse
- bevarer typesikkerhed
- samler den fælles logik ét sted
- gør det lettere at tilføje nye filtre

Den bedste mellemvej er derfor ofte:

1. Behold `YarnFilter`.
2. Behold JavaFX\-typer som `ComboBox<ColorChoice>`.
3. Brug almindelige `for`\-løkker i stedet for Streams.
4. Brug konkrete Choice\-klasser, hvis generics endnu ikke er del af pensum.

**Hovedændringen:** Den alternative kode gør alle operationer eksplicitte med separate klasser og løkker. Det øger kodemængden betydeligt, men gør kontrolflowet og filtreringen lettere at følge trin for trin.

