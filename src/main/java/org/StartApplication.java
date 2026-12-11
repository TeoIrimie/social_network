package org;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.controller.MainController;
import org.controller.MessageAlert;
import org.domain.CererePrietenie;
import org.domain.Prietenie;
import org.domain.Tuple;
import org.domain.Utilizator;
import org.domain.validators.CererePrietenieValidator;
import org.domain.validators.PrietenieValidator;
import org.domain.validators.RepositoryException;
import org.domain.validators.UtilizatorValidator;
import org.domain.validators.ValidationException;
import org.domain.validators.Validator;
import org.repository.Repository;
import org.repository.factory.RepositoryFactory;
import org.service.CererePrietenieService;
import org.service.PrietenieService;
import org.service.UtilizatorService;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * JavaFX entry point for the Social Network application.
 * Builds repositories through RepositoryFactory, creates services, and injects them into the main controller.
 */
public class StartApplication extends Application {

    /**
     * Loads application configuration from config.properties.
     *
     * @return the loaded Properties object
     * @throws IOException if the configuration file is missing or cannot be read
     */
    private Properties loadProperties() throws IOException {
        Properties props = new Properties();
        try (InputStream in = StartApplication.class.getResourceAsStream("/config.properties")) {
            if (in == null) {
                throw new IOException("Nu s-a gasit fisierul config.properties!");
            }
            props.load(in);
        }
        return props;
    }

    /**
     * Initializes services, loads the main FXML view, injects services into the controller, and shows the stage.
     *
     * @param stage the primary JavaFX stage
     */
    @Override
    public void start(Stage stage) {
        try {
            Properties config = loadProperties();

            Validator<Utilizator> validatorLungime = u -> {
                if (u.getFirstName() != null && u.getFirstName().length() > 20) {
                    throw new ValidationException("Prenumele este prea lung (max 20)!");
                }
                if (u.getLastName() != null && u.getLastName().length() > 20) {
                    throw new ValidationException("Numele este prea lung (max 20)!");
                }
            };
            Validator<Utilizator> utilizatorValidator = new UtilizatorValidator().andThen(validatorLungime);
            Validator<Prietenie> prietenieValidator = new PrietenieValidator();
            Validator<CererePrietenie> cerereValidator = new CererePrietenieValidator();

            //factory alege repo-ul din config.properties
            RepositoryFactory factory = new RepositoryFactory(config);
            Repository<Long, Utilizator> utilizatorRepo = factory.createUtilizatorRepository(utilizatorValidator);
            Repository<Tuple<Long, Long>, Prietenie> prietenieRepo = factory.createPrietenieRepository(prietenieValidator);
            Repository<Long, CererePrietenie> cerereRepo = factory.createCererePrietenieRepository(cerereValidator);

            UtilizatorService utilizatorService = new UtilizatorService(utilizatorRepo, prietenieRepo);
            PrietenieService prietenieService = new PrietenieService(prietenieRepo, utilizatorRepo);

            //cerere prietenie lab 7
            CererePrietenieService cererePrietenieService = new CererePrietenieService(
                    cerereRepo, utilizatorRepo, prietenieRepo, prietenieService
            );

            int pageSize = Integer.parseInt(config.getProperty("page.size", "5").trim());

            //stage- fereastra de windows
            //scene-continutul, desenul incarcat din main-view)

            //biectul loader este creat ii dam locatia la main-view
            FXMLLoader loader = new FXMLLoader(StartApplication.class.getResource("/org/main-view.fxml"));
            Scene scene = new Scene(loader.load());// se creeaza mainctrl + init , acum se face magia, transforma leaga apeleaza initialize() (mom null) si baga in new scene
            MainController controller = loader.getController();
            //la load- maincontroller creat singur, aici preluam si noi


            stage.setTitle("Retea de Socializare");
            stage.setScene(scene); //baga continutul(scene) in fereastra stage

            //incvarca serviceurile si pagesize
            //set service  se face dupa initialize care s-a facut mai sus in maincontr
            controller.setServices(utilizatorService, prietenieService, cererePrietenieService, pageSize);
            stage.show();
        } catch (IOException | IllegalArgumentException | RepositoryException | ValidationException e) {
            MessageAlert.showErrorMessage(stage, "Eroare la pornirea aplicatiei: " + e.getMessage());
        }
    }

    /**
     * Starts the JavaFX application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}