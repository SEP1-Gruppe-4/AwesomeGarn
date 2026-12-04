package awesomegarn.presentation.controllers;

import awesomegarn.domain.Material;
import awesomegarn.domain.Yarn;
import awesomegarn.domain.YarnColor;
import awesomegarn.persistence.DataManager;
import awesomegarn.persistence.DataStorageException;
import awesomegarn.presentation.core.NumberText;
import awesomegarn.presentation.core.SortOption;
import awesomegarn.presentation.core.ViewManager;
import awesomegarn.presentation.core.YarnFilter;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;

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
    @FXML private Button resetFiltersButton;
    @FXML private Button addYarnButton;
    @FXML private TextField searchField;

    // ----- tabel -----
    @FXML private TableView<Yarn> yarnTable;
    @FXML private TableColumn<Yarn, String> colorColumn;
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
    @FXML private Label shownCountLabel;

    private final DataManager dataManager;
    private YarnFilter filter;
    private SortOption sort;
    private List<Yarn> allYarns = new ArrayList<>();

    public YarnOverviewController(DataManager dataManager) {
        this.dataManager = dataManager;
        this.filter = new YarnFilter();
        this.sort = SortOption.NONE;
    }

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

        refresh();
    }

    private static <T> List<FilterChoice<T>> filterChoices(T[] values) {
        List<FilterChoice<T>> choices = new ArrayList<>();
        choices.add(new FilterChoice<>("Alle", null));
        for (T value : values) {
            choices.add(new FilterChoice<>(value.toString(), value));
        }
        return choices;
    }

    private record FilterChoice<T>(String label, T value) {
        @Override
        public String toString() {
            return label;
        }
    }

    /** Fortæller hver kolonne, hvilken tekst den skal vise for et Yarn. */
    private void setupColumns() {
        colorColumn.setCellValueFactory(c ->
                new SimpleStringProperty(String.valueOf(c.getValue().getColor())));

        weightColumn.setCellValueFactory(c ->
                new SimpleStringProperty(NumberText.grouped(c.getValue().getWeight()) + " g"));

        skeinsColumn.setCellValueFactory(c ->
                new SimpleStringProperty(String.valueOf(c.getValue().getNumberOfSkeins())));

        materialColumn.setCellValueFactory(c ->
                new SimpleStringProperty(String.valueOf(c.getValue().getMaterial())));

        manufacturerColumn.setCellValueFactory(c ->
                new SimpleStringProperty(orDash(c.getValue().getManufacturer())));

        needleColumn.setCellValueFactory(c -> {
            Double needle = c.getValue().getRecommendedNeedleThickness();
            return new SimpleStringProperty(needle == null ? "–" : String.valueOf(needle));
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
        Image editIcon = new Image(Objects.requireNonNull(getClass().getResource("/images/edit.png")).toExternalForm());
        Image deleteIcon = new Image(Objects.requireNonNull(getClass().getResource("/images/delete.png")).toExternalForm());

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

                setGraphic(new HBox(6, editButton, deleteButton));
            }
        });
    }


    /** Kaldes, når oversigten vises, og når beholdningen er ændret. */
    public void refresh() {
        try {
            allYarns = dataManager.getAllYarns();
        } catch (DataStorageException e) {
            ViewManager.showStorageError(e);
        }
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
        colorFilter.setValue(null);
        materialFilter.setValue(null);
        manufacturerFilter.setValue(null);
        needleFilter.setValue(null);
        filter.reset();
        refreshTable();
    }

    /** Klik på en kolonneoverskrift. Labelens id er navnet på SortOption.SortField (fx "COLOR"). */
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

    private void editYarn(Yarn yarn) {
        ViewManager.showView("EditYarn", yarn);
    }

    /** Åbner bekræftelsesdialogen. Ved bekræftelse: dataManager.deleteYarn(yarn) */
    private void deleteYarn(Yarn yarn) {
        ViewManager.showConfirmDelete(yarn, () -> {
            try {
                dataManager.deleteYarn(yarn.getId());
                refresh();
            } catch (DataStorageException e) {
                ViewManager.showStorageError(e);
            }
        });
    }

    // ---------- hjælpemetoder  ----------

    /** Henter synlige garn (filter + sortering), skifter mellem tabel/tom-tilstande og opdaterer SUM og "Viser X af Y". */
    private void refreshTable() {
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
        weightSummaryLabel.setText("Samlet vægt: " + NumberText.grouped(totalWeight) + " g");
        skeinsSummaryLabel.setText("Antal nøgler: " + totalSkeins);

        if (filter.isNarrowing()) {
            shownCountLabel.setText("Viser " + shown.size() + " af " + allYarns.size() + " garn");
        } else {
            shownCountLabel.setText("");
        }
    }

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