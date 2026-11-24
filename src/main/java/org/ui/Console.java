package org.ui;

import org.domain.Utilizator;
import org.domain.validators.ValidationException;
import org.service.ComunitateService;
import org.service.PrietenieService;
import org.domain.validators.NetworkException;
import org.service.UtilizatorService;
import org.domain.validators.RepositoryException;

import org.util.paging.Page;

import java.util.Scanner;


/**
 * Interfata cu utilizatorul de tip consola.
 */
public class Console {

    private final UtilizatorService utilizatorService;
    private final PrietenieService prietenieService;
    private final ComunitateService comunitateService;
    private final Scanner scanner;

    //lab6
    private final int pageSize;


    public Console(UtilizatorService utilizatorService,
                   PrietenieService prietenieService,
                   ComunitateService comunitateService, int pageSize) {
        this.utilizatorService = utilizatorService;
        this.prietenieService = prietenieService;
        this.comunitateService = comunitateService;
        this.scanner = new Scanner(System.in);

        this.pageSize = pageSize;
    }
    private void printMenu() {
        System.out.println("\n REȚEA DE SOCIALIZARE ");
        System.out.println("1. Adauga utilizator");
        System.out.println("2. Sterge utilizator");
        System.out.println("3. Adauga prietenie");
        System.out.println("4. Sterge prietenie");
        System.out.println("5. Afiseaza numarul de comunitati (componente conexe)");
        System.out.println("6. Afiseaza cea mai sociabila comunitate (cel mai lung drum)");
        System.out.println("7. Afiseaza toti utilizatorii");
        System.out.println("8. Afiseaza toate prieteniile");
        System.out.println("9. Afiseaza utilizatorii pe pagini");
        System.out.println("10. Afiseaza prietenii unui utilizator pe pagini");
        System.out.println("0. Iesire");
        System.out.print("Alege o optiune: ");
    }


    /**
     * switch case for the needed action
     */
    public void run() {
        boolean running = true;
        while (running) {
            printMenu();
            String option = scanner.nextLine();
            try {
                switch (option) {
                    case "1" -> addUtilizator();
                    case "2" -> removeUtilizator();
                    case "3" -> addPrietenie();
                    case "4" -> removePrietenie();
                    case "5" -> printNrOfCommunities();
                    case "6" -> printMostSociableCommunity();
                    case "7" -> printAllUtilizatori();
                    case "8" -> printAllPrietenii();
                    case "9" -> printUtilizatoriPePagini();
                    case "10" -> printPrieteniPePagini();
                    case "0" -> {
                        System.out.println("Bye bye...");
                        running = false;
                    }
                    default -> System.out.println("Optiune invalida!");
                }
            } catch (NumberFormatException e) {

                System.out.println("Eroare: ID-ul introdus trebuie sa fie un nr valid!");
            } catch (ValidationException | NetworkException | IllegalArgumentException e) {
                System.out.println("Eroare: " + e.getMessage());

                //Repoexception
            } catch (RepositoryException e) {
                System.out.println("A aparut o eroare neasteptata: " + e.getMessage());
            }
            catch(UnsupportedOperationException e)
            {      System.out.println("A aparut o eroare neasteptata: " + e.getMessage());   }
        }
    }
//1
//    private void addUtilizator() {
//        System.out.print("Prenume: ");
//        String firstName = scanner.nextLine();
//        System.out.print("Nume: ");
//        String lastName = scanner.nextLine();
//        System.out.print("ID (numeric): ");
//        Long id = Long.parseLong(scanner.nextLine());
//// Citim ID-ul ca String pentru a permite lăsarea lui goală
//        System.out.print("ID (lăsați gol pentru generare automată în DB): ");
//        String idStr = scanner.nextLine();
//
//        Utilizator u = new Utilizator(firstName, lastName);
//
//        // Dacă utilizatorul a introdus un ID (folositor pentru MEMORY și FILE), îl setăm
//        if (!idStr.trim().isEmpty()) {
//            u.setId(Long.parseLong(idStr));
//        }
//
//        // Trimitem la service.
//        // Daca folosim DB, id-ul este null acum, dar repository-ul de DB il va prelua
//        // cu getGeneratedKeys() si il va pune in obiectul 'u'.
//        utilizatorService.addUtilizator(u);
//
//        // Afișăm ID-ul curent, exact cum cere cerința la laborator:
//        // "la adăugarea unui utilizator, aplicația afişează id-ul primit de la baza de date."
//        System.out.println("Utilizator adaugat cu succes! (ID atribuit: " + u.getId() + ")");
//    }

    private void addUtilizator() {
        System.out.print("Prenume: ");
        String firstName = scanner.nextLine();
        System.out.print("Nume: ");
        String lastName = scanner.nextLine();

        System.out.print("ID (lăsați gol pentru DB): ");
        String idStr = scanner.nextLine();

        Utilizator u = new Utilizator(firstName, lastName);

        // Dacă s-a tastat ceva (pentru lucrul cu FILE/MEMORY), setăm ID-ul manual
        if (!idStr.trim().isEmpty()) {
            u.setId(Long.parseLong(idStr.trim()));
        }

        // Pentru DB, u.getId() este null acum, dar repository-ul îl va popula
        utilizatorService.addUtilizator(u);
        System.out.println("Utilizator adaugat cu succes! (ID atribuit: " + u.getId() + ")");
    }

//2
    private void removeUtilizator() {
        System.out.print("ID-ul utilizatorului de sters: ");
        Long id = Long.parseLong(scanner.nextLine());
        utilizatorService.removeUtilizator(id);

        prietenieService.stergePrieteniileUtilizatorului(id);

        System.out.println("Utilizator sters cu succes!");
    }
//3
    private void addPrietenie() {
        System.out.print("ID Utilizator 1: ");
        Long id1 = Long.parseLong(scanner.nextLine());
        System.out.print("ID Utilizator 2: ");
        Long id2 = Long.parseLong(scanner.nextLine());
        prietenieService.addPrietenie(id1, id2);
        System.out.println("Prietenie adaugata cu succes!");
    }
//4
    private void removePrietenie() {
        System.out.print("ID Utilizator 1: ");
        Long id1 = Long.parseLong(scanner.nextLine());
        System.out.print("ID Utilizator 2: ");
        Long id2 = Long.parseLong(scanner.nextLine());
        prietenieService.removePrietenie(id1, id2);
        System.out.println("Prietenie stearsa cu succes!");
    }
//5
    private void printNrOfCommunities() {
        int nr = comunitateService.getNrOfCommunities();
        System.out.println("Numarul de comunitati din retea este: " + nr);
    }
//6
    private void printMostSociableCommunity() {
        System.out.println("Cea mai sociabila comunitate (iduri): " + comunitateService.getMostSociableCommunity());
    }
//7
    private void printAllUtilizatori() {
        System.out.println("\nUTILIZATORI");

        // Inlocuit bucla for clasica cu method reference catre System.out::println
        utilizatorService.getAllUtilizatori().forEach(System.out::println);

//        for (Utilizator u :  utilizatorService.getAllUtilizatori()) {
//            System.out.println(u);
//        }
    }
//8
    private void printAllPrietenii() {
        System.out.println("\nPRIETENII");
        prietenieService.getAllPrietenii().forEach(System.out::println);
    }


    //lab6
    //9
    private void printUtilizatoriPePagini() {
        System.out.println("\nUTILIZATORI PE PAGINI");
        navigheazaPagini(null);
    }

    //10
    private void printPrieteniPePagini() {
        System.out.print("ID-ul utilizatorului: ");
        Long id = Long.parseLong(scanner.nextLine());
        System.out.println("\nPRIETENII UTILIZATORULUI " + id + " PE PAGINI");
        navigheazaPagini(id);
    }

    /**
     * Shows the pages one by one; n = next, p = previous, q = quit.
     * @param userId the user whose friends are shown, or null to show all the users
     */
    private void navigheazaPagini(Long userId) {
        int pageNumber = 0;
        boolean running = true;
        while (running) {
            Page<Utilizator> page = getPage(userId, pageNumber);//primeste ori lisa cu ultilizatori ori cyu prieteni

            //formula interesanta+ cazul de 0 pagini
            int totalPages = Math.max(1, (page.totalNumberOfElements() + pageSize - 1) / pageSize);

            // dupa stergeri
//            if (pageNumber >= totalPages) {
//                pageNumber = totalPages - 1;
//                continue;
//            }

            if (page.elementsOnPage().isEmpty()) {
                System.out.println("Nu exista elemente de afisat.");
            }

            //printeaza utilizatorul
            page.elementsOnPage().forEach(System.out::println);
                                            //pgnr incepe de la 0
            System.out.println("Pagina " + (pageNumber + 1) + " din " + totalPages);

            System.out.print("Comanda (n = inainte, p = inapoi, q = iesire): ");
            String command = scanner.nextLine().trim();
            switch (command) {
                case "n" -> {
                    if (pageNumber + 1 >= totalPages) System.out.println("Esti deja pe ultima pagina!");
                    else pageNumber++;
                }
                case "p" -> {
                    if (pageNumber == 0) System.out.println("Esti deja pe prima pagina!");
                    else pageNumber--;
                }
                case "q" -> running = false;
                default -> System.out.println("Comanda invalida!");
            }
        }
    }

    private Page<Utilizator> getPage(Long userId, int pageNumber) {
        if (userId == null) {
            return utilizatorService.getUtilizatoriPage(pageNumber, pageSize);
        }
        return prietenieService.getPrieteniPage(userId, pageNumber, pageSize);
    }






}