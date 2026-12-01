package awesomegarn.presentation.controllers;

import awesomegarn.persistence.DataManager;
import javafx.fxml.FXML;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import awesomegarn.presentation.core.StatisticsCalculator;
import awesomegarn.presentation.core.NumberText;
import awesomegarn.domain.Statistics;
import javafx.collections.FXCollections;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;

/**
 * Controller til Statistics.fxml (FK-12, US-09): samlet antal nøgler, samlet vægt og garntyper pr. primær fiber.
 * Der er to kort ("Antal nøgler brugt" er udeladt).
 */
public class StatisticsController {

    @FXML private Label totalSkeinsLabel;
    @FXML private Label totalWeightLabel;
    @FXML private VBox fiberPanel;
    @FXML private PieChart fiberChart;
    @FXML private Label donutCountLabel;
    @FXML private Label primaryFiberLabel;
    @FXML private GridPane materialGrid;
    @FXML private VBox emptyState;

    private final DataManager dataManager;

    /** Oprettes af ControllerFactory. */
    public StatisticsController(DataManager dataManager) {
        this.dataManager = dataManager;
    }

    /**
     * Henter dataManager.getAllYarns(), beregner statistikken (StatisticsCalculator) og opdaterer visningen:
     * tallene i kortene, cirkeldiagrammet (farve pr. materiale: Material.getChartColor()), "Primær fiber: X (n%)"
     * og én række pr. materiale i materialGrid. Tom beholdning: skjul fiberPanel og vis emptyState.
     */
    public void refresh() {
        Statistics statistics = new StatisticsCalculator().calculate(dataManager.getAllYarns());
        totalSkeinsLabel.setText(Integer.toString(statistics.getTotalSkeins()));
        totalWeightLabel.setText(NumberText.grouped(statistics.getTotalWeight()) + " g");
        boolean empty = statistics.getTotalYarnTypes() == 0;
        fiberPanel.setVisible(!empty);
        fiberPanel.setManaged(!empty);
        emptyState.setVisible(empty);
        emptyState.setManaged(empty);
        if (empty) return;

        donutCountLabel.setText(Integer.toString(statistics.getTotalYarnTypes()));
        Statistics.MaterialStat mostCommon = statistics.getMostCommon();
        primaryFiberLabel.setText("Primær fiber: " + mostCommon.getMaterial().getLabel()
                + " (" + formatPercent(mostCommon.getPercent()) + ")");

        fiberChart.setData(FXCollections.observableArrayList());
        for (Statistics.MaterialStat stat : statistics.getMaterialStats()) {
            PieChart.Data data = new PieChart.Data(
                    stat.getMaterial().getLabel(), stat.getYarnTypes());
            fiberChart.getData().add(data);
        }

        while (materialGrid.getChildren().stream().anyMatch(node -> node instanceof Label
                && GridPane.getRowIndex(node) != null && GridPane.getRowIndex(node) > 0)) {
            materialGrid.getChildren().removeIf(node ->
                    GridPane.getRowIndex(node) != null && GridPane.getRowIndex(node) > 0);
        }
        int row = 1;
        for (Statistics.MaterialStat stat : statistics.getMaterialStats()) {
            Label fiber = new Label(stat.getMaterial().getLabel());
            Label types = new Label(Integer.toString(stat.getYarnTypes()));
            types.setAlignment(javafx.geometry.Pos.CENTER);
            types.setMaxWidth(Double.MAX_VALUE);
            Label skeins = new Label(Integer.toString(stat.getSkeins()));
            skeins.setAlignment(javafx.geometry.Pos.CENTER);
            skeins.setMaxWidth(Double.MAX_VALUE);
            fiber.getStyleClass().add("fiber-cell");
            types.getStyleClass().add("fiber-cell");
            skeins.getStyleClass().add("fiber-cell");
            materialGrid.add(fiber, 0, row);
            materialGrid.add(types, 1, row);
            materialGrid.add(skeins, 2, row);
            row++;
        }
    }

    private String formatPercent(double percent) {
        return percent == Math.rint(percent)
                ? Integer.toString((int) percent) + "%"
                : NumberText.plain(percent) + "%";
    }
}
