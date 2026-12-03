package awesomegarn.presentation.controllers;

import awesomegarn.presentation.core.ViewManager;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;

public class MainController {

    // NONE bruges på Tilføj/Rediger
    public enum Tab { OVERVIEW, STATISTICS, NONE }

    @FXML private StackPane contentHolder;
    @FXML private StackPane overlayLayer;
    @FXML private Button overviewTab;
    @FXML private Button statisticsTab;

    public void setContent(Node content, Tab activeTab) {
        contentHolder.getChildren().setAll(content);
        overviewTab.getStyleClass().setAll(
                activeTab == Tab.OVERVIEW ? "nav-button-active" : "nav-button");
        statisticsTab.getStyleClass().setAll(
                activeTab == Tab.STATISTICS ? "nav-button-active" : "nav-button");
    }

    /** Viser en dialog oven på siden (gør overlayLayer synlig og managed). */
    public void showOverlay(Node dialog) {
        overlayLayer.getChildren().setAll(dialog);
        overlayLayer.setManaged(true);
        overlayLayer.setVisible(true);
    }

    public void closeOverlay() {
        overlayLayer.getChildren().clear();
        overlayLayer.setVisible(false);
        overlayLayer.setManaged(false);
    }

    @FXML
    private void onOverviewTab() {
        ViewManager.showView("YarnOverview");
    }

    @FXML
    private void onStatisticsTab() {
        ViewManager.showView("Statistics");
    }
}
