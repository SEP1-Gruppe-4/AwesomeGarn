package awesomegarn.presentation.shell;

import awesomegarn.presentation.core.ViewManager;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Tab;
import javafx.scene.layout.StackPane;

/** Controller for hovedvinduets faner og dets lag til dialogoverlays. */
public class MainViewController
{
    @FXML private Tab overviewTab;
    @FXML private Tab statisticsTab;
    @FXML private StackPane overlayLayer;

    /** Opdaterer statistikfanen, hver gang brugeren vælger den. */
    @FXML
    private void initialize()
    {
        statisticsTab.setOnSelectionChanged(event -> {
            if (statisticsTab.isSelected())
            {
                ViewManager.refreshStatistics()
;            }
        });
    }

    /** Sætter indholdet på den fane, der svarer til visningens navn. */
    public void setContent(Node content, String viewName) {
        switch (viewName)
        {
            case "YarnOverview" -> overviewTab.setContent(content);
            case "Statistics" -> statisticsTab.setContent(content);
            default -> throw new IllegalArgumentException(
                "Unknown view: " + viewName);
        }
    }

    /** Lægger en dialog oven på hovedindholdet og gør overlaylaget synligt. */
    public void showOverlay(Node dialog) {
        overlayLayer.getChildren().add(dialog);
        overlayLayer.setManaged(true);
        overlayLayer.setVisible(true);
    }

    /** Fjerner det øverste overlay og skjuler laget, når der ikke er flere overlays. */
    public void closeOverlay() {
        if (!overlayLayer.getChildren().isEmpty())
        {
            overlayLayer.getChildren().removeLast();
        }

        if (overlayLayer.getChildren().isEmpty())
        {
            overlayLayer.setVisible(false);
            overlayLayer.setManaged(false);
        }
    }
}
