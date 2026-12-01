package awesomegarn.presentation.controllers;

import awesomegarn.domain.Yarn;
import awesomegarn.persistence.DataManager;
import awesomegarn.presentation.core.ViewManager;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.util.ResourceBundle;
import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.stream.Collectors;
import awesomegarn.domain.YarnColor;
import awesomegarn.domain.Material;
import awesomegarn.presentation.core.YarnFilter;
import awesomegarn.presentation.core.SortOption;
import awesomegarn.presentation.core.NumberText;
import awesomegarn.persistence.DataStorageException;
import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.control.TableCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.Objects;

/**
 * Controller til YarnOverview.fxml: filtre, søgning, sortering, tabel, SUM og tom-tilstande
 * (FK-04, FK-05, FK-06, FK-09, FK-10, FK-11).
 * Forretningslogikken (filtrering, sortering, summer) ligger her i presentation-laget og bruger
 * YarnFilter og SortOption på listen fra DataManager.
 */
public class YarnOverviewController implements Initializable {

    // ----- filtre og søgning -----
    @FXML private ComboBox<FilterChoice<YarnColor>> colorFilter;
    @FXML private ComboBox<FilterChoice<Material>> materialFilter;
    @FXML private ComboBox<FilterChoice<String>> manufacturerFilter;
    @FXML private ComboBox<FilterChoice<Double>> needleFilter;
    @FXML private Button resetFiltersButton;
    @FXML private Button addYarnButton;
    @FXML private TextField searchField;

    // ----- tabel -----
    @FXML private TableView<Yarn> yarnTable;
    @FXML private TableColumn<Yarn, Yarn> colorColumn;
    @FXML private TableColumn<Yarn, Yarn> weightColumn;
    @FXML private TableColumn<Yarn, Yarn> skeinsColumn;
    @FXML private TableColumn<Yarn, Yarn> materialColumn;
    @FXML private TableColumn<Yarn, Yarn> manufacturerColumn;
    @FXML private TableColumn<Yarn, Yarn> needleColumn;
    @FXML private TableColumn<Yarn, Yarn> washingColumn;
    @FXML private TableColumn<Yarn, Yarn> dyeLotColumn;
    @FXML private TableColumn<Yarn, Yarn> fiberColumn;
    @FXML private TableColumn<Yarn, Yarn> actionsColumn;

    // ----- tom-tilstande og bundlinje -----
    @FXML private VBox noYarnState;
    @FXML private VBox noMatchState;
    @FXML private Label weightSummaryLabel;
    @FXML private Label skeinsSummaryLabel;
    @FXML private Label shownCountLabel;

    private final DataManager dataManager;
    private final YarnFilter filter = new YarnFilter();
    private SortOption sort = SortOption.NONE;
    private boolean updatingFilterSelections;

    /** Oprettes af ControllerFactory. */
    public YarnOverviewController(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    /** Kaldes af FXMLLoader, når @FXML-felterne er sat. */
    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupColumns();
        colorFilter.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (updatingFilterSelections) return;
            filter.setColor(newValue == null ? null : newValue.value());
            refreshTable();
        });
        materialFilter.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (updatingFilterSelections) return;
            filter.setMaterial(newValue == null ? null : newValue.value());
            refreshTable();
        });
        manufacturerFilter.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (updatingFilterSelections) return;
            filter.setManufacturer(newValue == null ? null : newValue.value());
            refreshTable();
        });
        needleFilter.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (updatingFilterSelections) return;
            filter.setNeedleThickness(newValue == null ? null : newValue.value());
            refreshTable();
        });
        searchField.textProperty().addListener((obs, oldValue, newValue) -> {
            filter.setSearchText(newValue);
            refreshTable();
        });
        refresh();
    }

    /** Kaldes, når oversigten vises, og når beholdningen er ændret. */
    public void refresh() {
        refreshFilterOptions();
        refreshTable();
    }

    // ---------- handlere fra FXML ----------

    @FXML
    private void onAddYarn() {
        ViewManager.showView("AddYarn");
    }

    /** "Nulstil filtre": rydder de fire filtre, men IKKE søgefeltet. */
    @FXML
    private void onResetFilters() {
        filter.reset();
        updatingFilterSelections = true;
        try {
            selectAll(colorFilter);
            selectAll(materialFilter);
            selectAll(manufacturerFilter);
            selectAll(needleFilter);
        } finally {
            updatingFilterSelections = false;
        }
        refreshTable();
    }

    /** Klik på en kolonneoverskrift. Labelens id er navnet på SortOption.SortField (fx "COLOR"). */
    @FXML
    private void onSortHeaderClicked(MouseEvent event) {
        String id = ((Node) event.getSource()).getId();
        SortOption.SortField field = SortOption.SortField.valueOf(id);
        boolean ascending = sort.getField() == field ? !sort.isAscending() : true;
        sort = new SortOption(field, ascending);
        refreshTable();
    }

    // ---------- hjælpemetoder (forslag) ----------

    /** Cell value factories og cell factories: farveikon + tekst, vaskeikon, rediger- og slet-knapper. */
    private void setupColumns() {
        colorColumn.setCellValueFactory(cell -> new javafx.beans.property.SimpleObjectProperty<>(cell.getValue()));
        weightColumn.setCellValueFactory(cell -> new javafx.beans.property.SimpleObjectProperty<>(cell.getValue()));
        skeinsColumn.setCellValueFactory(cell -> new javafx.beans.property.SimpleObjectProperty<>(cell.getValue()));
        materialColumn.setCellValueFactory(cell -> new javafx.beans.property.SimpleObjectProperty<>(cell.getValue()));
        manufacturerColumn.setCellValueFactory(cell -> new javafx.beans.property.SimpleObjectProperty<>(cell.getValue()));
        needleColumn.setCellValueFactory(cell -> new javafx.beans.property.SimpleObjectProperty<>(cell.getValue()));
        washingColumn.setCellValueFactory(cell -> new javafx.beans.property.SimpleObjectProperty<>(cell.getValue()));
        dyeLotColumn.setCellValueFactory(cell -> new javafx.beans.property.SimpleObjectProperty<>(cell.getValue()));
        fiberColumn.setCellValueFactory(cell -> new javafx.beans.property.SimpleObjectProperty<>(cell.getValue()));
        actionsColumn.setCellValueFactory(cell -> new javafx.beans.property.SimpleObjectProperty<>(cell.getValue()));

        colorColumn.setCellFactory(column -> yarnCell(yarn -> {
            HBox box = new HBox(6);
            box.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            ImageView icon = new ImageView(new Image(getClass().getResource(
                    "/images/" + yarn.getColor().getIconName() + ".png").toExternalForm()));
            icon.setFitHeight(20); icon.setFitWidth(20); icon.setPreserveRatio(true);
            box.getChildren().addAll(icon, new Label(yarn.getColor().getLabel()));
            return box;
        }));
        weightColumn.setCellFactory(column -> yarnCell(yarn ->
                new Label(NumberText.grouped(yarn.getWeight()) + " g")));
        skeinsColumn.setCellFactory(column -> yarnCell(yarn ->
                new Label(Integer.toString(yarn.getNumberOfSkeins()))));
        materialColumn.setCellFactory(column -> yarnCell(yarn ->
                new Label(yarn.getMaterial().getLabel())));
        manufacturerColumn.setCellFactory(column -> yarnCell(yarn ->
                new Label(yarn.getManufacturer() == null ? "–" : yarn.getManufacturer())));
        needleColumn.setCellFactory(column -> yarnCell(yarn ->
                new Label(yarn.getRecommendedNeedleThickness() == null
                        ? "–" : NumberText.plainExact(yarn.getRecommendedNeedleThickness()))));
        washingColumn.setCellFactory(column -> yarnCell(yarn -> {
            if (yarn.getWashingInstruction() == null) return new Label("–");
            ImageView icon = new ImageView(new Image(getClass().getResource(
                    "/images/" + yarn.getWashingInstruction().getIconName() + ".png").toExternalForm()));
            icon.setFitHeight(24); icon.setFitWidth(24); icon.setPreserveRatio(true);
            return icon;
        }));
        dyeLotColumn.setCellFactory(column -> yarnCell(yarn ->
                new Label(yarn.getDyeLotNumber() == null ? "–" : yarn.getDyeLotNumber())));
        fiberColumn.setCellFactory(column -> yarnCell(yarn ->
                new Label(yarn.getFiberComposition() == null ? "–" : yarn.getFiberComposition())));
        actionsColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Yarn yarn, boolean empty) {
                super.updateItem(yarn, empty);
                setText(null);
                if (empty || yarn == null) {
                    setGraphic(null);
                    return;
                }
                Button edit = createActionButton("edit.png", "Rediger garn", thisYarn -> editYarn(thisYarn), yarn);
                Button delete = createActionButton("delete.png", "Slet garn", thisYarn -> deleteYarn(thisYarn), yarn);
                HBox actions = new HBox(2, edit, delete);
                actions.setAlignment(javafx.geometry.Pos.CENTER);
                setGraphic(actions);
            }
        });
    }

    private Button createActionButton(String iconName, String accessibleText,
                                      Consumer<Yarn> action, Yarn yarn) {
        URL iconUrl = getClass().getResource("/images/" + iconName);
        if (iconUrl == null) {
            throw new IllegalStateException("Mangler tabelikon: /images/" + iconName);
        }
        ImageView icon = new ImageView(new Image(iconUrl.toExternalForm()));
        icon.setFitWidth(16);
        icon.setFitHeight(16);
        icon.setPreserveRatio(true);
        icon.setSmooth(true);

        Button button = new Button();
        button.setGraphic(icon);
        button.setAccessibleText(accessibleText);
        button.getStyleClass().add("row-action-button");
        button.setMinSize(26, 26);
        button.setPrefSize(26, 26);
        button.setMaxSize(26, 26);
        button.setOnAction(event -> action.accept(yarn));
        return button;
    }

    /** Fylder filter-dropdowns: farve og materiale fra enums, producent og pind fra beholdningen (+ "Alle"). */
    private void refreshFilterOptions() {
        List<Yarn> yarns = dataManager.getAllYarns();
        List<String> manufacturers = yarns.stream()
                .map(Yarn::getManufacturer)
                .filter(value -> value != null && !value.isBlank())
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .collect(Collectors.toList());
        List<Double> needles = yarns.stream()
                .map(Yarn::getRecommendedNeedleThickness)
                .filter(value -> value != null)
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        List<FilterChoice<YarnColor>> colors = filterChoices(
                java.util.Arrays.asList(YarnColor.values()), YarnColor::getLabel);
        List<FilterChoice<Material>> materials = filterChoices(
                java.util.Arrays.asList(Material.values()), Material::getLabel);
        List<FilterChoice<String>> manufacturerChoices =
                filterChoices(manufacturers, Function.identity());
        List<FilterChoice<Double>> needleChoices =
                filterChoices(needles, NumberText::plainExact);

        updatingFilterSelections = true;
        try {
            filter.setColor(setFilterChoices(colorFilter, colors, filter.getColor()));
            filter.setMaterial(setFilterChoices(materialFilter, materials, filter.getMaterial()));
            filter.setManufacturer(setFilterChoices(
                    manufacturerFilter, manufacturerChoices, filter.getManufacturer()));
            filter.setNeedleThickness(setFilterChoices(
                    needleFilter, needleChoices, filter.getNeedleThickness()));
        } finally {
            updatingFilterSelections = false;
        }
    }

    private static <T> List<FilterChoice<T>> filterChoices(
            List<T> values, Function<T, String> label) {
        List<FilterChoice<T>> choices = new ArrayList<>();
        choices.add(new FilterChoice<>("Alle", null));
        values.stream()
                .map(value -> new FilterChoice<>(label.apply(value), value))
                .forEach(choices::add);
        return choices;
    }

    private static <T> T setFilterChoices(
            ComboBox<FilterChoice<T>> combo, List<FilterChoice<T>> choices, T selectedValue) {
        combo.setItems(FXCollections.observableArrayList(choices));
        FilterChoice<T> selected = choices.stream()
                .filter(choice -> Objects.equals(choice.value(), selectedValue))
                .findFirst()
                .orElse(choices.get(0));
        combo.setValue(selected);
        return selected.value();
    }

    private static <T> void selectAll(ComboBox<FilterChoice<T>> combo) {
        combo.setValue(combo.getItems().get(0));
    }

    /** Henter synlige garn (filter + sortering), skifter mellem tabel/tom-tilstande og opdaterer SUM og "Viser X af Y". */
    private void refreshTable() {
        List<Yarn> all = dataManager.getAllYarns();
        List<Yarn> visible = all.stream().filter(filter::matches).collect(Collectors.toList());
        visible.sort(sort.comparator());
        yarnTable.setItems(FXCollections.observableArrayList(visible));

        boolean emptyInventory = all.isEmpty();
        boolean noMatches = !emptyInventory && visible.isEmpty();
        yarnTable.setVisible(!emptyInventory && !noMatches);
        yarnTable.setManaged(!emptyInventory && !noMatches);
        noYarnState.setVisible(emptyInventory);
        noYarnState.setManaged(emptyInventory);
        noMatchState.setVisible(noMatches);
        noMatchState.setManaged(noMatches);

        double totalWeight = visible.stream().mapToDouble(Yarn::getWeight).sum();
        int totalSkeins = visible.stream().mapToInt(Yarn::getNumberOfSkeins).sum();
        weightSummaryLabel.setText("Samlet vægt: " + NumberText.grouped(totalWeight) + " g");
        skeinsSummaryLabel.setText("Antal nøgler: " + totalSkeins);
        if (filter.isNarrowing()) {
            shownCountLabel.setText("Viser " + visible.size() + " af " + all.size() + " garn");
        } else {
            shownCountLabel.setText(all.size() + " garn");
        }
    }

    private void editYarn(Yarn yarn) {
        ViewManager.showEdit(yarn);
    }

    /** Åbner bekræftelsesdialogen. Ved bekræftelse: dataManager.deleteYarn(yarn), refresh(). Ved DataStorageException: viewManager.showStorageError(e). */
    private void deleteYarn(Yarn yarn) {
        ViewManager.showConfirmDelete(yarn, () -> {
            try {
                dataManager.deleteYarn(yarn);
                refresh();
            } catch (DataStorageException exception) {
                ViewManager.showStorageError(exception);
            }
        });
    }

    private TableCell<Yarn, Yarn> yarnCell(java.util.function.Function<Yarn, Node> renderer) {
        return new TableCell<>() {
            @Override
            protected void updateItem(Yarn yarn, boolean empty) {
                super.updateItem(yarn, empty);
                setGraphic(empty || yarn == null ? null : renderer.apply(yarn));
            }
        };
    }

    private record FilterChoice<T>(String label, T value) {
        @Override
        public String toString() {
            return label;
        }
    }
}
