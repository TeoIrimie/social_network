package org.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.StringConverter;
import org.domain.CererePrietenie;
import org.domain.StatusCerere;
import org.domain.Utilizator;
import org.domain.validators.NetworkException;
import org.domain.validators.RepositoryException;
import org.domain.validators.ValidationException;
import org.service.CererePrietenieService;
import org.service.PrietenieService;
import org.service.UtilizatorService;
import org.util.events.EntityChangeEvent;
import org.util.observer.Observer;
import org.util.paging.Page;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Main controller for the social network GUI.
 * Observes user, friendship, and friend request services and reloads ObservableLists on every change.
 */
public class MainController implements Observer<EntityChangeEvent> {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML private TableView<Utilizator> usersTable;
    @FXML private TableColumn<Utilizator, Long> userIdColumn;
    @FXML private TableColumn<Utilizator, String> userFirstNameColumn;
    @FXML private TableColumn<Utilizator, String> userLastNameColumn;
    @FXML private Button editUserButton;
    @FXML private Button deleteUserButton;
    @FXML private Button usersPrevButton;
    @FXML private Button usersNextButton;
    @FXML private Label usersPageLabel;
    @FXML private Label currentUserLabel;

    @FXML private TableView<Utilizator> friendsTable;
    @FXML private TableColumn<Utilizator, Long> friendIdColumn;
    @FXML private TableColumn<Utilizator, String> friendFirstNameColumn;
    @FXML private TableColumn<Utilizator, String> friendLastNameColumn;
    @FXML private Button friendsPrevButton;
    @FXML private Button friendsNextButton;
    @FXML private Label friendsPageLabel;

    @FXML private ComboBox<Utilizator> targetUserComboBox;
    @FXML private Button sendRequestButton;
    @FXML private TableView<CererePrietenie> requestsTable;
    @FXML private TableColumn<CererePrietenie, Long> requestIdColumn;
    @FXML private TableColumn<CererePrietenie, String> requestFromColumn;
    @FXML private TableColumn<CererePrietenie, StatusCerere> requestStatusColumn;
    @FXML private TableColumn<CererePrietenie, String> requestDateColumn;
    @FXML private Button approveRequestButton;
    @FXML private Button rejectRequestButton;

    private final ObservableList<Utilizator> modelUtilizatori = FXCollections.observableArrayList();
    private final ObservableList<Utilizator> modelPrieteni = FXCollections.observableArrayList();
    private final ObservableList<CererePrietenie> modelCereri = FXCollections.observableArrayList();

    private UtilizatorService utilizatorService;
    private PrietenieService prietenieService;
    private CererePrietenieService cererePrietenieService;
    private int pageSize = 5;

    private int usersPageNumber = 0;
    private int usersTotalPages = 1;
    private int friendsPageNumber = 0;
    private int friendsTotalPages = 1;
    private Long currentUserId = null;
    private boolean isReloading = false;

    /**
     * Initializes table columns, observable lists, selection listeners, and button bindings.
     */
    @FXML
    private void initialize() {
        //ruleaza automat dupa fxml load, service e inca null aici
        userIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        userFirstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        userLastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        usersTable.setItems(modelUtilizatori);
        //modelUtlz- e observable list(lista smart)- cand facem schimbari pe mU tb userTable vede+executa schimbarile
        //leg fiecare tabel de observerlist


        friendIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        friendFirstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        friendLastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        friendsTable.setItems(modelPrieteni);

        //cereri de prietenie
        requestIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        requestFromColumn.setCellValueFactory(cell -> {// 1. Luam ID-ul celui care a trimis cererea de pe randul asta (ex: 3)
            Long fromId = cell.getValue().getFrom();

            // textul pe care  afisam in celula
            String text;
            if (utilizatorService == null) {
                text = String.valueOf(fromId);// caz de siguranta
            } else {
                Optional<Utilizator> user = utilizatorService.findOne(fromId); // cautam userul de la from in DB
                if (user.isPresent()) {
                    text = formatUser(user.get());  //gasit -> nume (ID: X)
                } else {
                    text = "ID: " + fromId;   // nu l-am gasit -> ID: X
                }
            }

            return new SimpleStringProperty(text);
        });
        requestStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        requestDateColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getDate().format(DATE_FORMATTER)));
        requestsTable.setItems(modelCereri);

        //ca sa arate nume + id in combobox, nu toString-ul lung
        targetUserComboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Utilizator u) {
                if (u == null) {
                    return "";
                } else {
                    return formatUser(u);
                }
            }
            @Override
            public Utilizator fromString(String s) {
                return null;
            }
        });

        //binding: butoanele inactive cat timp nu e selectat nimic

        //getselectio.... tinne minte randul selectat. true cand nu e selectat si false daca e
        var noUserSelection = usersTable.getSelectionModel().selectedItemProperty().isNull();
        editUserButton.disableProperty().bind(noUserSelection);//true-diable
        deleteUserButton.disableProperty().bind(noUserSelection);
        sendRequestButton.disableProperty().bind(noUserSelection);

        var noRequestSelection = requestsTable.getSelectionModel().selectedItemProperty().isNull();
        approveRequestButton.disableProperty().bind(noRequestSelection);
        rejectRequestButton.disableProperty().bind(noRequestSelection);

        //actualizare bind
        usersTable.getSelectionModel().selectedItemProperty().addListener((obs, oldUser, newUser) ->
                onUserSelectionChanged(newUser));

        //pornim cu inapoi/inainte disable pt ca nu avem un utl select->nu prieteni
        friendsPrevButton.setDisable(true);
        friendsNextButton.setDisable(true);
    }

    /**
     * Injects application services and page size, registers this controller as an observer, and loads initial data.
     *
     * @param utilizatorService      the user service
     * @param prietenieService       the friendship service
     * @param cererePrietenieService the friend request service
     * @param pageSize               the number of elements per page
     */
    //salveaza cele 3 serv si pgsize (nu mai sunt null
    public void setServices(UtilizatorService utilizatorService,
                            PrietenieService prietenieService,
                            CererePrietenieService cererePrietenieService,
                            int pageSize) {
        this.utilizatorService = utilizatorService;
        this.prietenieService = prietenieService;
        this.cererePrietenieService = cererePrietenieService;
        this.pageSize = pageSize;

        //abonam controller-ul la service-uri cu(observer)
        this.utilizatorService.addObserver(this);
        this.prietenieService.addObserver(this);
        this.cererePrietenieService.addObserver(this);

        reloadAll();
    }

    /**
     * Called automatically when any observed service modifies data.
     *
     * @param e the entity change event
     */
    @Override
    public void update(EntityChangeEvent e) {
        reloadAll();
    }

    /**
     * Opens the modal dialog for adding a new user.
     */
    @FXML
    private void handleAddUser() {
        openEditUserDialog(null, "Adauga utilizator");
    }

    /**
     * Opens the modal dialog for editing the selected user.
     */
    @FXML
    private void handleEditUser() {
        Utilizator selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            openEditUserDialog(selected, "Modifica utilizator");
        }
    }

    /**
     * Deletes the selected user after user confirmation.
     */
    @FXML
    private void handleDeleteUser() {
        Utilizator selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }
        //da sau nu
        boolean confirmed = MessageAlert.showConfirmationMessage(
                getStage(),
                "Stergere utilizator",
                "Sigur doriti sa stergeti utilizatorul " + formatUser(selected) + "?"
        );
        if (!confirmed) {
            return;
        }
        try {
            prietenieService.stergePrieteniileUtilizatorului(selected.getId());
            utilizatorService.removeUtilizator(selected.getId());
            MessageAlert.showMessage(getStage(), Alert.AlertType.INFORMATION,
                    "Stergere utilizator", "Utilizator sters cu succes!");
        } catch (ValidationException | RepositoryException | IllegalArgumentException | NetworkException e) {
            MessageAlert.showErrorMessage(getStage(), e.getMessage());
        }
    }

    /**
     * Moves to the previous page of users.
     */
    @FXML
    private void handleUsersPrevious() {
        if (usersPageNumber > 0) {
            usersPageNumber--;
            reloadAll();
        }
    }

    /**
     * Moves to the next page of users.
     */
    @FXML
    private void handleUsersNext() {
        if (usersPageNumber + 1 < usersTotalPages) {
            usersPageNumber++;
            reloadAll();
        }
    }

    /**
     * Moves to the previous page of friends for the current user.
     */
    @FXML
    private void handleFriendsPrevious() {
        if (currentUserId != null && friendsPageNumber > 0) {
            friendsPageNumber--;
            loadFriendsPage(currentUserId);
        }
    }

    /**
     * Moves to the next page of friends for the current user.
     */
    @FXML
    private void handleFriendsNext() {
        if (currentUserId != null && friendsPageNumber + 1 < friendsTotalPages) {
            friendsPageNumber++;
            loadFriendsPage(currentUserId);
        }
    }

    /**
     * Sends a friend request from the selected current user to the user chosen in the ComboBox.
     */
    @FXML
    private void handleSendRequest() {
        //cine
        Utilizator currentUser = usersTable.getSelectionModel().getSelectedItem();
        //catre cine
        Utilizator targetUser = targetUserComboBox.getValue();
        if (currentUser == null) {
            MessageAlert.showErrorMessage(getStage(), "Selecteaza utilizatorul curent din tabel!");
            return;
        }
        if (targetUser == null) {
            MessageAlert.showErrorMessage(getStage(), "Alege utilizatorul caruia ii trimiti cererea!");
            return;
        }
        try {
            cererePrietenieService.trimiteCerere(currentUser.getId(), targetUser.getId());
            MessageAlert.showMessage(getStage(), Alert.AlertType.INFORMATION,
                    "Cerere de prietenie", "Cererea a fost trimisa catre " + formatUser(targetUser) + "!");
        } catch (ValidationException | RepositoryException | IllegalArgumentException | NetworkException e) {
            MessageAlert.showErrorMessage(getStage(), e.getMessage());
        }
    }

    /**
     * Approves the selected received friend request.
     */
    //ACEPTAT
    @FXML
    private void handleApproveRequest() {
        respondToSelectedRequest(StatusCerere.APPROVED);
    }

    /**
     * Rejects the selected received friend request.
     */
    //REJECTED
    @FXML
    private void handleRejectRequest() {
        respondToSelectedRequest(StatusCerere.REJECTED);
    }

    private void respondToSelectedRequest(StatusCerere status) {
        Utilizator currentUser = usersTable.getSelectionModel().getSelectedItem();
        CererePrietenie selectedRequest = requestsTable.getSelectionModel().getSelectedItem();
        if (currentUser == null || selectedRequest == null) {
            return;
        }
        try {
            cererePrietenieService.raspundeCerere(selectedRequest.getId(), currentUser.getId(), status);
            String msg;
            if (status == StatusCerere.APPROVED) {
                msg = "Cererea a fost aprobata si prietenia a fost adaugata!";
            } else {
                msg = "Cererea a fost respinsa!";
            }
            MessageAlert.showMessage(getStage(), Alert.AlertType.INFORMATION, "Raspuns cerere", msg);
        } catch (ValidationException | RepositoryException | IllegalArgumentException | NetworkException e) {
            MessageAlert.showErrorMessage(getStage(), e.getMessage());
        }
    }


    // FEREASTRA MICA ADD EDIT
    private void openEditUserDialog(Utilizator utilizator, String title) {
        try {//incarcă desenul ferestruicii din edit-user-view
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/edit-user-view.fxml"));
            Stage dialogStage = new Stage();//creeaza fereastra noua
            dialogStage.setTitle(title);
            dialogStage.initModality(Modality.WINDOW_MODAL); //blocheaza fereastra principala pana inchidem dialogul
            dialogStage.initOwner(getStage());
            dialogStage.setScene(new Scene(loader.load()));//incarca fxml
            dialogStage.setResizable(false);

            EditUserController controller = loader.getController();
            //ia controllerul nou si il da prin setter (unde utilizator e null la Add, sau cel selectat la Edit)
            controller.setService(utilizatorService, dialogStage, utilizator);

            dialogStage.showAndWait();//arata fereastra ssi sta pe loc pana se inchide
        } catch (IOException e) {
            MessageAlert.showErrorMessage(getStage(), "Nu s-a putut deschide fereastra: " + e.getMessage());
        }
    }
    //CHEMAT DE LISTENER CAND DAU CLICK
    private void onUserSelectionChanged(Utilizator newUser) {
        if (isReloading) {
            return;
        }

        //daca so deselectat totul
        if (newUser == null) {
            currentUserId = null;
            clearDetailsPanels();
        } else {

            //alt user
            if (!newUser.getId().equals(currentUserId)) {
                friendsPageNumber = 0;
            }
            currentUserId = newUser.getId();
            currentUserLabel.setText("Utilizator curent: " + formatUser(newUser));
            loadFriendsPage(currentUserId);
            loadReceivedRequests(currentUserId);
        }
    }

    //isReloading opreste listener-ul sa nu reincarce de doua ori cat refacem selectia
    private void reloadAll() {
        isReloading = true; //"nu deranjati" pt onUserSelectionChanged
        try {//SUS
            loadUsersPage();//aduce pg curenta de user din db
            loadTargetUsersCombo();//update dropdown
            reselectCurrentUser();//select  user again in tabel
        } finally {
            isReloading = false;//cu siguranta
        }
        //JOS
        Utilizator selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            currentUserId = selected.getId();
            currentUserLabel.setText("Utilizator curent: " + formatUser(selected));
            loadFriendsPage(currentUserId);
            loadReceivedRequests(currentUserId);
        } else {//NIMENISELECTAT
            currentUserId = null;
            clearDetailsPanels();
        }


    }


    //LOAD USER PER PAGE
    private void loadUsersPage() {
        try {
            Page<Utilizator> page = utilizatorService.getUtilizatoriPage(usersPageNumber, pageSize);
            usersTotalPages = Math.max(1, (page.totalNumberOfElements() + pageSize - 1) / pageSize);
            //ultimul user+ultima pagina? baaack!
            if (usersPageNumber >= usersTotalPages) {
                usersPageNumber = usersTotalPages - 1;
                page = utilizatorService.getUtilizatoriPage(usersPageNumber, pageSize);
            }

            //ce e nou lab7
            //model-tabel -> bagam useri in modelUtilizator(observablelist)
            modelUtilizatori.setAll(page.elementsOnPage());
            usersTable.refresh();//
        } catch (ValidationException | RepositoryException | IllegalArgumentException
                 | NetworkException | UnsupportedOperationException e) {
            MessageAlert.showErrorMessage(getStage(), e.getMessage());
        }

        //ca inainte dar cu label
        usersPageLabel.setText("Pagina " + (usersPageNumber + 1) + " din " + usersTotalPages);
        //dezactiveaza cand esti pe prima/ultima pagina
        usersPrevButton.setDisable(usersPageNumber == 0);
        usersNextButton.setDisable(usersPageNumber >= usersTotalPages - 1);
    }


    //  load friends per page, same ca la user dar pt friends
    private void loadFriendsPage(Long userId) {
        try {
            Page<Utilizator> page = prietenieService.getPrieteniPage(userId, friendsPageNumber, pageSize);
            friendsTotalPages = Math.max(1, (page.totalNumberOfElements() + pageSize - 1) / pageSize);
            if (friendsPageNumber >= friendsTotalPages) {
                friendsPageNumber = friendsTotalPages - 1;
                page = prietenieService.getPrieteniPage(userId, friendsPageNumber, pageSize);
            }
            modelPrieteni.setAll(page.elementsOnPage());
            friendsTable.refresh();
        } catch (ValidationException | RepositoryException | IllegalArgumentException
                 | NetworkException | UnsupportedOperationException e) {
            MessageAlert.showErrorMessage(getStage(), e.getMessage());
        }
        friendsPageLabel.setText("Pagina " + (friendsPageNumber + 1) + " din " + friendsTotalPages);
        friendsPrevButton.setDisable(friendsPageNumber == 0);
        friendsNextButton.setDisable(friendsPageNumber >= friendsTotalPages - 1);
    }



    //LOAD CERERI DE PRIETENIE
    private void loadReceivedRequests(Long userId) {
        try {
                                            //ia lista...
            List<CererePrietenie> cereri = cererePrietenieService.getCereriPrimite(userId);

            //...si o baga in modelcereri
            modelCereri.setAll(cereri);
            requestsTable.refresh();
        } catch (ValidationException | RepositoryException | IllegalArgumentException | NetworkException e) {
            MessageAlert.showErrorMessage(getStage(), e.getMessage());
        }
    }


    //LOAD TOTI UTILIZATORI DROPDOWN
    private void loadTargetUsersCombo() {
        Utilizator previousTarget = targetUserComboBox.getValue();
        Long previousTargetId;
        if (previousTarget != null) {
            previousTargetId = previousTarget.getId();
        } else {
            previousTargetId = null;
        }
        try {
            List<Utilizator> allUsers = new ArrayList<>();
            utilizatorService.getAllUtilizatori().forEach(u -> allUsers.add(u));
            targetUserComboBox.setItems(FXCollections.observableArrayList(allUsers));
                                    //ia toti userii, pune in lista si ii baga in dropdown

            if (previousTargetId != null) {
                Optional<Utilizator> gasit = allUsers.stream()
                        .filter(u -> u.getId().equals(previousTargetId))
                        .findFirst();
                if (gasit.isPresent()) {
                    targetUserComboBox.setValue(gasit.get());
                }
            }
        } catch (RepositoryException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(getStage(), e.getMessage());
        }
    }

    private void reselectCurrentUser() {

       //nu era selectat nimeni
        if (currentUserId == null) {
            usersTable.getSelectionModel().clearSelection();
            return;
        }

        //cauta userul
        Optional<Utilizator> gasit = modelUtilizatori.stream()
                .filter(u -> u.getId().equals(currentUserId))
                .findFirst();
        if (gasit.isPresent()) {
            usersTable.getSelectionModel().select(gasit.get());
        } else {
            usersTable.getSelectionModel().clearSelection();
        }
    }

    private void clearDetailsPanels() {
        currentUserLabel.setText("Utilizator curent: niciunul selectat");
        modelPrieteni.clear();
        modelCereri.clear();
        friendsPageNumber = 0;
        friendsTotalPages = 1;
        friendsPageLabel.setText("Pagina 1 din 1");
        friendsPrevButton.setDisable(true);
        friendsNextButton.setDisable(true);
    }

    private String formatUser(Utilizator u) {
        return u.getFirstName() + " " + u.getLastName() + " (ID: " + u.getId() + ")";
    }

    private Stage getStage() {
        if (usersTable != null && usersTable.getScene() != null) {
            Window window = usersTable.getScene().getWindow();
            if (window instanceof Stage) {
                return (Stage) window;
            }
        }
        return null;
    }
}