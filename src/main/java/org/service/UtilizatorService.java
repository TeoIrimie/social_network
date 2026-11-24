package org.service;

import org.domain.Prietenie;
//import org.domain.validators.Tuple;
import org.domain.Tuple;
import org.domain.Utilizator;
import org.domain.validators.NetworkException;
import org.domain.validators.ValidationException;
import org.repository.Repository;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.StreamSupport;

import org.repository.PagingRepository;
import org.util.paging.Page;
import org.util.paging.Pageable;

/**
 * Service for managing Utilizator entities. cu Stream API, Optional si Referinte la metode */
public class UtilizatorService {


    private final Repository<Long, Utilizator> repoUtilizatori;
    private final Repository<Tuple<Long, Long>, Prietenie> repoPrietenii;
    /**
     * Constructor for UtilizatorService.
     * @param repoUtilizatori the repository for utilizatori
     */
    public UtilizatorService(Repository<Long, Utilizator> repoUtilizatori,Repository<Tuple<Long, Long>, Prietenie> repoPrietenii) {
        this.repoUtilizatori = repoUtilizatori;
        this.repoPrietenii = repoPrietenii;
    }


//new
    /**
     * Finds a user by ID wrapped in an Optional.
     * @param id the ID of the utilizator
     * @return Optional containing the utilizator if found, empty otherwise
     */
    public Optional<Utilizator> findOne(Long id) {
        return Optional.ofNullable(repoUtilizatori.findOne(id));
    }


    /**
     * Adds a new utilizator.
     * @param u the utilizator to be added
     * @throws org.domain.validators.NetworkException if a user with the same ID already exists
     */
    //null daca salvarea a reusit, obiectul daca nu a reusit
    public void addUtilizator(Utilizator u) {
        Optional.ofNullable(repoUtilizatori.save(u))//cutie goala daca a reusit
                .ifPresent(existing -> {//daca exista ceva in cutie executa c e jos
                    throw new NetworkException("Un utilizator cu acest ID exista deja!");
                });

    }

    /**
     * Removes a utilizator by ID.
     * @param id the ID of the utilizator to be removed
     * @return the removed utilizator
     * @throws org.domain.validators.NetworkException if the utilizator does not exist
     */
    //null daca idul nu exista, obiectul daca a reusit
    public Utilizator removeUtilizator(Long id) {
        return Optional.ofNullable(repoUtilizatori.delete(id))//gol throw..
                .orElseThrow(() -> new NetworkException("Utilizatorul nu exista!"));
    }


    /**
     * Returns all utilizatori.
     * @return an Iterable containing all utilizatori
     */
    public Iterable<Utilizator> getAllUtilizatori() {
        return repoUtilizatori.findAll();
    }

    private void incarcaPrieteni(Utilizator u) {
        // Curatam lista ca să nu avem duplicate dacă o apelăm de mai multe ori
        u.getFriends().clear();

        repoPrietenii.findAll().forEach(p -> {
            if (p.getId().getLeft().equals(u.getId())) {
                Utilizator prieten = repoUtilizatori.findOne(p.getId().getRight());
                if (prieten != null) u.addFriend(prieten);
            } else if (p.getId().getRight().equals(u.getId())) {
                Utilizator prieten = repoUtilizatori.findOne(p.getId().getLeft());
                if (prieten != null) u.addFriend(prieten);
            }
        });
    }




    /**
     * Filters users based on a given predicate.
     * @param filter the filtering condition (e.g., a lambda or a method from CriteriiUtilizator)
     * @return a list of users matching the condition
     */
    public List<Utilizator> filtreazaUtilizatori(Predicate<Utilizator> filter) {
        return StreamSupport.stream(repoUtilizatori.findAll().spliterator(), false)
                .peek(this::incarcaPrieteni) // Populează lista u.getFriends() pentru fiecare obiect
                .filter(filter)              // Acum CriteriiUtilizator::faraPrieteni va funcționa corect!
                .toList();
    }



    //lab6

    /**
     * Returns one page of utilizatori. Works only with the database repository.
     * @param pageNumber the number of the page, starting from 0
     * @param pageSize the number of utilizatori on a page
     * @return the page; empty if pageNumber is after the last page
     * @throws IllegalArgumentException if pageNumber is negative or pageSize is not positive
     * @throws UnsupportedOperationException if the repository does not support paging
     */
    public Page<Utilizator> getUtilizatoriPage(int pageNumber, int pageSize) {
        if (pageNumber < 0 || pageSize <= 0) {
            throw new IllegalArgumentException("Pagina trebuie sa fie >= 0 si dimensiunea paginii > 0!");
        }
        if (!(repoUtilizatori instanceof PagingRepository<Long, Utilizator> pagingRepo)) {
            throw new UnsupportedOperationException("Paginarea exista doar pentru repository.type=DATABASE");
        }
        return pagingRepo.findAllOnPage(new Pageable(pageNumber, pageSize));
    }












}

