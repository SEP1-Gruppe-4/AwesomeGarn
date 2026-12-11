package awesomegarn.presentation.yarnmanagement;

import awesomegarn.domain.Material;
import awesomegarn.domain.Yarn;
import awesomegarn.domain.YarnColor;
import awesomegarn.persistence.DataManager;
import awesomegarn.persistence.DataStorageException;
import awesomegarn.presentation.core.NumberFormatter;
import awesomegarn.presentation.core.ViewManager;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.image.ImageView;
import javafx.scene.effect.ColorAdjust;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.net.URL;
import java.util.*;

/**
 * Controller til YarnOverview.fxml: filtre, søgning, sortering, tabel, SUM og tom-tilstande
 * Forretningslogikken (filtrering, sortering, summer) ligger her i presentation-laget og bruger
 * YarnFilter og SortOption på listen fra DataManager.
 */
public class YarnOverviewController implements Initializable {

    // ----- filtre og søgning -----
    @FXML private ComboBox<FilterChoice<YarnColor>> colorFilter;
    @FXML private ComboBox<FilterChoice<Material>> materialFilter;
    @FXML private ComboBox<String> manufacturerFilter;
    @FXML private ComboBox<String> needleFilter;
    @FXML private TextField searchField;

    // ----- tabel -----
    @FXML private TableView<Yarn> yarnTable;
    @FXML private TableColumn<Yarn, Yarn> colorColumn;
    @FXML private TableColumn<Yarn, String> weightColumn;
    @FXML private TableColumn<Yarn, String> skeinsColumn;
    @FXML private TableColumn<Yarn, String> materialColumn;
    @FXML private TableColumn<Yarn, String> manufacturerColumn;
    @FXML private TableColumn<Yarn, String> needleColumn;
    @FXML private TableColumn<Yarn, String> washingColumn;
    @FXML private TableColumn<Yarn, String> dyeLotColumn;
    @FXML private TableColumn<Yarn, String> fiberColumn;
    @FXML private TableColumn<Yarn, Void> actionsColumn;

    // ----- tom-tilstande og bundlinje -----
    @FXML private VBox noYarnState;
    @FXML private VBox noMatchState;
    @FXML private Label weightSummaryLabel;
    @FXML private Label skeinsSummaryLabel;
    @FXML private ImageView weightSummaryIcon;
    @FXML private ImageView skeinsSummaryIcon;
    @FXML private Label shownCountLabel;

    private final DataManager dataManager;
    private final YarnFilter filter;
    private SortOption sort;
    private List<Yarn> allYarns = new ArrayList<>();
    private static final String ALL = "Alle";

    /** Opretter oversigtscontrolleren med dataadgang, filtre og sortering uden aktivt felt. */
    public YarnOverviewController(DataManager dataManager) {
        this.dataManager = dataManager;
        this.filter = new YarnFilter();
        this.sort = SortOption.NONE;
    }

    /** Konfigurerer tabel og filtre, registrerer brugerhandlinger og indlæser beholdningen. */
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        colorFilter.getItems().setAll(filterChoices(YarnColor.values()));
        materialFilter.getItems().setAll(filterChoices(Material.values()));
        setupColumns();

        // Listerners på filtre
        colorFilter.setOnAction(e -> {
            FilterChoice<YarnColor> choice = colorFilter.getValue();
            filter.setColor(choice == null ? null : choice.value());
            refreshTable();
        });

        materialFilter.setOnAction(e -> {
            FilterChoice<Material> choice = materialFilter.getValue();
            filter.setMaterial(choice == null ? null : choice.value());
            refreshTable();
        });

        manufacturerFilter.setOnAction(e -> {
            String choice = manufacturerFilter.getValue();
            filter.setManufacturer(choice == null || choice.equals(ALL) ? null : choice);
            refreshTable();
        });

        needleFilter.setOnAction(e -> {
            String choice = needleFilter.getValue();
            filter.setNeedleThickness(choice == null || choice.equals(ALL) ? null : Double.valueOf(choice));
            refreshTable();
        });

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filter.setSearchText(newValue);
            refreshTable();
        });

        // Gør bundlinjens ikoner sorte
        ColorAdjust blackEffect = new ColorAdjust();
        blackEffect.setHue(0);
        blackEffect.setSaturation(0);
        blackEffect.setBrightness(-1);

        weightSummaryIcon.setEffect(blackEffect);
        skeinsSummaryIcon.setEffect(blackEffect);

        refresh();
    }

    /** Opretter valgmuligheder med en indledende mulighed for alle værdier. */
    private static <T> List<FilterChoice<T>> filterChoices(T[] values) {
        List<FilterChoice<T>> choices = new ArrayList<>();
        choices.add(new FilterChoice<>("Alle", null));
        for (T value : values) {
            choices.add(new FilterChoice<>(value.toString(), value));
        }
        return choices;
    }

    /** Samler den viste etiket og den filtreringsværdi, som valget repræsenterer. */
    private record FilterChoice<T>(String label, T value) {

        /** Returnerer etiketten, så valget vises korrekt i en ComboBox. */
        @Override
        public String toString() {
            return label;
        }
    }

    /** Fortæller hver kolonne, hvilken tekst den skal vise for et Yarn. */
    private void setupColumns() {
        colorColumn.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue()));
        colorColumn.setCellFactory(_ -> new TableCell<>() {
            @Override
            protected void updateItem(Yarn yarn, boolean empty) {
                super.updateItem(yarn, empty);

                if (empty || yarn == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }

                String url = Objects.requireNonNull(getClass().getResource(
                        "/icons/" + yarn.getColor().getIconName() + ".png")).toExternalForm();
                setText(yarn.getColor().toString());
                setGraphic(new ImageView(new Image(url, 22, 22, true, true)));
                setGraphicTextGap(8);
            }
        });

        weightColumn.setCellValueFactory(c ->
                new SimpleStringProperty(
                    NumberFormatter.grouped(c.getValue().getWeight()) + " g"));

        skeinsColumn.setCellValueFactory(c ->
                new SimpleStringProperty(String.valueOf(c.getValue().getNumberOfSkeins())));

        materialColumn.setCellValueFactory(c ->
                new SimpleStringProperty(String.valueOf(c.getValue().getMaterial())));

        manufacturerColumn.setCellValueFactory(c ->
                new SimpleStringProperty(orDash(c.getValue().getManufacturer())));

        needleColumn.setCellValueFactory(c -> {
            Double needle = c.getValue().getRecommendedNeedleThickness();
            return new SimpleStringProperty(needle == null ? "–" : NumberFormatter.plain(needle));
        });

        washingColumn.setCellValueFactory(c -> {
            Object washing = c.getValue().getWashingInstruction();
            return new SimpleStringProperty(washing == null ? "–" : String.valueOf(washing));
        });

        dyeLotColumn.setCellValueFactory(c ->
                new SimpleStringProperty(orDash(c.getValue().getDyeLotNumber())));

        fiberColumn.setCellValueFactory(c ->
                new SimpleStringProperty(orDash(c.getValue().getFiberComposition())));

        // Rediger- og slet-knapper på hver række
        Image editIcon = new Image(Objects.requireNonNull(getClass().getResource("/icons/edit.png")).toExternalForm());
        Image deleteIcon = new Image(Objects.requireNonNull(getClass().getResource("/icons/delete.png")).toExternalForm());

        actionsColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);

                if (empty) {
                    setGraphic(null);
                    return;
                }

                Yarn yarn = getTableRow().getItem();

                Button editButton = new Button();
                editButton.setGraphic(iconView(editIcon));
                editButton.setOnAction(e -> editYarn(yarn));

                Button deleteButton = new Button();
                deleteButton.setGraphic(iconView(deleteIcon));
                deleteButton.setOnAction(e -> deleteYarn(yarn));

                HBox buttons = new HBox(6, editButton, deleteButton);
                buttons.setAlignment(Pos.CENTER);

                setGraphic(buttons);
            }
        });
    }

    /** Fylder producent-boksen med de producenter, der findes i beholdningen. */
    private void updateManufacturerOptions() {
        String selected = manufacturerFilter.getValue();

        List<String> manufacturers = new ArrayList<>();
        for (Yarn yarn : allYarns) {
            String manufacturer = yarn.getManufacturer();
            if (manufacturer != null && !manufacturer.isBlank()
                    && !manufacturers.contains(manufacturer)) {
                manufacturers.add(manufacturer);
            }
        }
        Collections.sort(manufacturers);
        manufacturers.add(0, ALL);

        manufacturerFilter.getItems().setAll(manufacturers);
        manufacturerFilter.setValue(manufacturers.contains(selected) ? selected : null);
    }

    /** Fylder pind-boksen med de pindetykkelser, der findes i beholdningen. */
    private void updateNeedleOptions() {
        String selected = needleFilter.getValue();

        List<Double> needles = new ArrayList<>();
        for (Yarn yarn : allYarns) {
            Double needle = yarn.getRecommendedNeedleThickness();
            if (needle != null && !needles.contains(needle)) {
                needles.add(needle);
            }
        }
        Collections.sort(needles);

        List<String> options = new ArrayList<>();
        options.add(ALL);
        for (Double needle : needles) {
            options.add(String.valueOf(needle));
        }

        needleFilter.getItems().setAll(options);
        needleFilter.setValue(options.contains(selected) ? selected : null);
    }

    /** Giver en filterboks den grønne stil, når filteret er i brug. */
    private void markActive(ComboBox<?> box, boolean active) {
        box.getStyleClass().remove("filter-chip-active");
        if (active) {
            box.getStyleClass().add("filter-chip-active");
        }
    }

    /** Kaldes, når oversigten vises, og når beholdningen er ændret. */
    public void refresh() {
        try {
            allYarns = dataManager.getAllYarns();
        } catch (DataStorageException e) {
            ViewManager.showStorageError(e);
            return;
        }
        updateManufacturerOptions();
        updateNeedleOptions();
        refreshTable();
    }

    // ---------- handlere fra FXML ----------

    /** Åbner en tom formular til registrering af garn. */
    @FXML
    private void onAddYarn() {
        ViewManager.showYarnForm(null);
    }

    /** Åbner formularen med det valgte garns oplysninger til redigering. */
    private void editYarn(Yarn yarn) {
        ViewManager.showYarnForm(yarn);
    }

    /** "Nulstil filtre": rydder de fire filtre, men IKKE søgefeltet. */
    /** Rydder de fire filtre og opdaterer tabellen uden at ændre søgeteksten. */
    @FXML
    private void onResetFilters() {
        colorFilter.setValue(null);
        materialFilter.setValue(null);
        manufacturerFilter.setValue(null);
        needleFilter.setValue(null);
        filter.reset();
        refreshTable();
    }


    /** Klik på en kolonneoverskrift. Labelens id er navnet på SortOption.SortField (fx "COLOR"). */
    /** Skifter sorteringsretning ved gentagne klik på samme kolonneoverskrift. */
    @FXML
    private void onSortHeaderClicked(MouseEvent event) {
        String id = ((Node) event.getSource()).getId();
        SortOption.SortField clicked = SortOption.SortField.valueOf(id);

        boolean ascending = true;
        if (sort.getField() == clicked) {
            ascending = !sort.isAscending();
        }
        sort = new SortOption(clicked, ascending);
        refreshTable();
    }

    /** Åbner bekræftelsesdialogen. Ved bekræftelse: dataManager.deleteYarn(yarn) */
    /** Åbner bekræftelsesdialogen og sletter først garnet, når sletningen bekræftes. */
    private void deleteYarn(Yarn yarn) {
        ViewManager.showConfirmDelete(yarn, () -> {
            try {
                dataManager.deleteYarn(yarn.getId());
                refresh();
            } catch (DataStorageException e) {
                ViewManager.showStorageError(e);
            } catch (NoSuchElementException e) {
                ViewManager.showError(
                    "Garnet blev ikke fundet",
                    "Garnet kunne ikke slettes.",
                    List.of(e.getMessage()),
                    "OK"
                );
            }
        });
    }

    // ---------- hjælpemetoder  ----------

    /** Henter synlige garn (filter + sortering), skifter mellem tabel/tom-tilstande og opdaterer SUM og "Viser X af Y". */
    private void refreshTable() {
        // Markerer aktive filtre med anden farve
        markActive(colorFilter, filter.getColor() != null);
        markActive(materialFilter, filter.getMaterial() != null);
        markActive(manufacturerFilter, filter.getManufacturer() != null);
        markActive(needleFilter, filter.getNeedleThickness() != null);

        List<Yarn> shown = new ArrayList<>();
        for (Yarn yarn : allYarns) {
            if (filter.matches(yarn)) {
                shown.add(yarn);
            }
        }
        if (sort.getField() != null) {
            shown.sort(sort.comparator());
        }
        yarnTable.getItems().setAll(shown);

        boolean noYarn = allYarns.isEmpty();
        boolean noMatch = !noYarn && shown.isEmpty();
        show(yarnTable, !noYarn && !noMatch);
        show(noYarnState, noYarn);
        show(noMatchState, noMatch);

        double totalWeight = 0;
        int totalSkeins = 0;
        for (Yarn yarn : shown) {
            totalWeight += yarn.getWeight();
            totalSkeins += yarn.getNumberOfSkeins();
        }
        weightSummaryLabel.setText("Samlet vægt: " + NumberFormatter.grouped(totalWeight) + " g");
        skeinsSummaryLabel.setText("Antal nøgler: " + totalSkeins);

        if (filter.isNarrowing()) {
            shownCountLabel.setText("Viser " + shown.size() + " af " + allYarns.size() + " garn");
        } else {
            shownCountLabel.setText("");
        }
    }

    /** Viser eller skjuler en node både visuelt og i layoutberegningen. */
    private void show(Node node, boolean visible) {
        node.setVisible(visible);
        node.setManaged(visible);
    }

    /** Valgfrie felter kan være null eller tomme; vis en bindestreg i så fald. */
    private String orDash(String value) {
        return (value == null || value.isBlank()) ? "–" : value;
    }

    /** Laver et lille ikon i en fast størrelse til en knap. */
    private ImageView iconView(Image image) {
        ImageView view = new ImageView(image);
        view.setFitWidth(16);
        view.setFitHeight(16);
        view.setPreserveRatio(true);
        return view;
    }
}