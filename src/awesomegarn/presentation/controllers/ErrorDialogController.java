package awesomegarn.presentation.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.List;

/** Controller til ErrorDialog.fxml: generisk fejldialog (registreringsfejl, lagringsfejl, indlæsningsfejl). */
public class ErrorDialogController {

    @FXML private Label titleLabel;
    @FXML private Label introLabel;
    @FXML private VBox messagesBox;
    @FXML private Button okButton;

    private Runnable onClose;

    /** Sætter teksterne og fylder messagesBox med én Label pr. besked (CSS-klasse error-text). Ingen beskeder: skjul messagesBox. */
    public void setup(String title, String intro, List<String> messages, String buttonText, Runnable onClose) {
        this.onClose = onClose;
        titleLabel.setText(title);
        introLabel.setText(intro);
        okButton.setText(buttonText);
        messagesBox.getChildren().clear();
        if (messages == null || messages.isEmpty()) {
            messagesBox.setVisible(false);
            messagesBox.setManaged(false);
        } else {
            messagesBox.setVisible(true);
            messagesBox.setManaged(true);
            for (String message : messages) {
                Label label = new Label(message);
                label.getStyleClass().add("error-text");
                label.setWrapText(true);
                messagesBox.getChildren().add(label);
            }
        }
    }

    @FXML
    private void onClose() {
        if (onClose != null) onClose.run();
    }
}
