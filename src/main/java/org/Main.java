/*
package org;

import org.domain.CriteriiUtilizator;
import org.domain.Prietenie;
import org.domain.Tuple;
import org.domain.Utilizator;
import org.domain.validators.PrietenieValidator;
import org.domain.validators.UtilizatorValidator;
import org.domain.validators.ValidationException;
import org.domain.validators.Validator;
import org.repository.Repository;
import org.repository.factory.RepositoryFactory;
//import org.repository.file.PrietenieFileRepository;
//import org.repository.file.UtilizatorFileRepository;
import org.service.ComunitateService;
import org.service.PrietenieService;
import org.service.UtilizatorService;
import org.ui.Console;

import java.io.IOException;
import java.util.List;
import java.util.Properties;
import java.util.function.Predicate;


public class Main {

    //seminar4
    static Properties loadProperties() {
        final var props = new Properties();
        try (final var io = Main.class.getResourceAsStream("/config.properties")) {
            if (io == null) throw new RuntimeException("could not find config properties");
            props.load(io);
        } catch (IOException e) {
            throw new RuntimeException("Eroare la citirea fisierului de configurare", e);
        }
        return props;
    }

    public static void main(String[] args) {
        Properties config = loadProperties();

        //initializare Validatoare
        //exemplu lambada + validator
        //Regula noua scrisa direct ca Lambda ( B.1)
        Validator<Utilizator> validatorLungime = u -> {
            if (u.getFirstName() != null && u.getFirstName().length() > 20)
                throw new ValidationException("Prenumele este prea lung (max 20)!");
            if (u.getLastName() != null && u.getLastName().length() > 20)
                throw new ValidationException("Numele este prea lung (max 20)!");
        };

        // init cu valid si and then
        Validator<Utilizator> utilizatorValidatorCompus = new UtilizatorValidator().andThen(validatorLungime);
        Validator<Prietenie> prietenieValidator = new PrietenieValidator();

        //Initializare Repository-uri + acuma cu map si supplier
        RepositoryFactory factory = new RepositoryFactory(config);

        Repository<Long, Utilizator> utilizatorRepository = factory.createUtilizatorRepository(utilizatorValidatorCompus);
        Repository<Tuple<Long, Long>, Prietenie> prietenieRepository = factory.createPrietenieRepository(prietenieValidator);
        // Initializare Service + acuma cu stream api si optional
        UtilizatorService utilizatorService = new UtilizatorService(utilizatorRepository,prietenieRepository);
        PrietenieService prietenieService = new PrietenieService(prietenieRepository, utilizatorRepository);
        ComunitateService comunitateService = new ComunitateService(utilizatorRepository, prietenieRepository);
        System.out.println("\nToti utilizatorii cu numele 'Pop' ");
        // toti popii
        // 1 def REGULA (Predicate)
        Predicate<Utilizator> conditie = CriteriiUtilizator.areNumele("Pop");

        // 2 obțin REZULTATELE (List)
        List<Utilizator> utilizatoriGasiti = utilizatorService.filtreazaUtilizatori(conditie);

        //  lista de rezultate
        utilizatoriGasiti.forEach(System.out::println);
        System.out.println("\nToti A fara prieteni");
// ex filtre: auta toti utilizatorii al caror prenume incepe cu "A" SI care nu au prieteni (folosind method reference)
        Predicate<Utilizator> filtruCompus = CriteriiUtilizator.prenumeleIncepeCu("A")
                .and(CriteriiUtilizator::faraPrieteni);

        List<Utilizator> rezultate = utilizatorService.filtreazaUtilizatori(filtruCompus);
        rezultate.forEach(System.out::println);


        //test pagina goala dupa ultima
        System.out.println("Test pagina dupa ultima: " + utilizatorService.getUtilizatoriPage(100, 5));

        //paging
        int pageSize = Integer.parseInt(config.getProperty("page.size", "5").trim());

        //  UI
        Console console = new Console(utilizatorService, prietenieService, comunitateService,pageSize);
        console.run();
    }
}*/

package org;

import javafx.application.Application;

/**
 * Application launcher that starts the JavaFX GUI.
 */
public class Main {

    /**
     * Launches StartApplication.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        Application.launch(StartApplication.class, args);
    }
}

