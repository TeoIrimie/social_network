package org.controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

import java.util.Optional;

/**
 * Utility class for displaying JavaFX alert dialogs.
 */
public class MessageAlert {

    private MessageAlert() {
    }


    //java are deja o clasa gata Alert care face ferestrele alea mici


    /**
     * Displays an alert dialog with the given type, header, and message text.
     *
     * @param owner  the owner stage of the alert, may be null
     * @param type   the alert type
     * @param header the header text
     * @param text   the message content
     */
    public static void showMessage(Stage owner, Alert.AlertType type, String header, String text) {
        Alert alert = new Alert(type);
        alert.setHeaderText(header);
        alert.setContentText(text);
        configureAlert(alert, owner);
        alert.showAndWait();
    }

    /**
     * Displays an error alert dialog with the given error message.
     *
     * @param owner the owner stage of the alert, may be null
     * @param text  the error message content
     */
    public static void showErrorMessage(Stage owner, String text) {
        Alert alert = new Alert(Alert.AlertType.ERROR);//creaza alertul cu tipul primit
        alert.setTitle("Eroare");
        alert.setHeaderText("A aparut o eroare");//explicatie
        alert.setContentText(text);//mesajul concret al erorii, e.getMessage()
        configureAlert(alert, owner);//ii pune cssul si fereastra parinte
        alert.showAndWait();
    }

    /**
     * Displays a confirmation dialog and returns true if the user confirmed.
     *
     * @param owner  the owner stage of the alert, may be null
     * @param header the confirmation header
     * @param text   the confirmation question
     * @return true if the user clicked YES, false otherwise
     */
    public static boolean showConfirmationMessage(Stage owner, String header, String text) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, text, ButtonType.YES, ButtonType.NO);
        alert.setTitle("Confirmare");
        alert.setHeaderText(header);
        configureAlert(alert, owner);
        Optional<ButtonType> raspuns = alert.showAndWait();//ne intoarce ce buton a apasat
        if (raspuns.isPresent() && raspuns.get() == ButtonType.YES) {
            return true;
        } else {
            return false;
        }
    }

    //pune css-ul si leaga alerta de fereastra parinte
    private static void configureAlert(Alert alert, Stage owner) {
        var css = MessageAlert.class.getResource("/org/style.css");
        if (css != null) {
            alert.getDialogPane().getStylesheets().add(css.toExternalForm());
        }
        if (owner != null) {
            alert.initOwner(owner);
        }
    }
}