package org.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.domain.Utilizator;
import org.domain.validators.NetworkException;
import org.domain.validators.RepositoryException;
import org.domain.validators.ValidationException;
import org.service.UtilizatorService;

/**
 * Controller for the add/edit user modal window.
 * Receives null for adding a new user, or an existing Utilizator for editing.
 */
public class EditUserController {
    @FXML
    private TextField firstNameField;
    @FXML
    private TextField lastNameField;

    private UtilizatorService service;
    private Stage dialogStage;
    private Utilizator utilizator; //null = adaugare, ultilizatorul -modificare

    /**
     * Injects the user service, modal stage, and target user into the controller.
     *
     * @param service    the user service
     * @param stage      the modal dialog stage
     * @param utilizator the user to edit, or null when adding a new user
     */
    public void setService(UtilizatorService service, Stage stage, Utilizator utilizator) {
        this.service = service;
        this.dialogStage = stage;
        this.utilizator = utilizator;
        if (utilizator != null) {
            firstNameField.setText(utilizator.getFirstName());
            lastNameField.setText(utilizator.getLastName());
        }
    }

    /**
     * Saves the new or updated user through the service.
     */
    @FXML
    private void handleSave() {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();

        try {   //SAVE NEW
            if (utilizator == null) {
                Utilizator nou = new Utilizator(firstName, lastName);
                service.addUtilizator(nou);
                MessageAlert.showMessage(dialogStage, Alert.AlertType.INFORMATION,
                        "Salvare utilizator", "Utilizator adaugat cu succes (ID: " + nou.getId() + ").");
            } else { //MODIFICAM
                //obiect nou ca sa nu modificam tabelul daca pica validarea
                Utilizator actualizat = new Utilizator(firstName, lastName);
                actualizat.setId(utilizator.getId());
                service.updateUtilizator(actualizat);
                MessageAlert.showMessage(dialogStage, Alert.AlertType.INFORMATION,
                        "Modificare utilizator", "Utilizator modificat cu succes!");
            }
            dialogStage.close();//inchide doar daca a reusit, altfel asteapta sati rezolvi greselile
        } catch (ValidationException | RepositoryException | IllegalArgumentException | NetworkException e) {
            MessageAlert.showErrorMessage(dialogStage, e.getMessage());
        }
    }

    /**
     * Closes the dialog without saving changes.
     */
    @FXML
    private void handleCancel() {
        dialogStage.close();
    }
}