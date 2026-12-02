package org.service;

import org.domain.Prietenie;
import org.domain.Tuple;
import org.domain.Utilizator;
import org.domain.validators.NetworkException;
import org.domain.validators.ValidationException;
import org.repository.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;

import org.repository.db.PrietenieDbRepository;
import org.util.paging.Page;
import org.util.paging.Pageable;

import org.util.events.ChangeEventType;
import org.util.events.EntityChangeEvent;
import org.util.observer.Observable;
import org.util.observer.Observer;

/**
 *  Service for managing Prietenie entities.
 */
public class PrietenieService implements Observable<EntityChangeEvent> {
    private final Repository<Tuple<Long, Long>, Prietenie> repoPrietenii;
    private final Repository<Long, Utilizator> repoUtilizatori;

    private final List<Observer<EntityChangeEvent>> observers = new ArrayList<>();






    /**
     * Constructor for PrietenieService.
     * @param repoPrietenii the repository for prietenii
     * @param repoUtilizatori the repository for utilizatori
     */
    public PrietenieService(Repository<Tuple<Long, Long>, Prietenie> repoPrietenii,
                            Repository<Long, Utilizator> repoUtilizatori) {
        this.repoPrietenii = repoPrietenii;
        this.repoUtilizatori = repoUtilizatori;
    }


    /**
     * Creates and saves a new friendship between two users.
     * @param id1 the ID of the first user
     * @param id2 the ID of the second user
     * @throws org.domain.validators.NetworkException if the users do not exist or are already friends
     */

    //CU OPTIONAL
    public void addPrietenie(Long id1, Long id2)  {
        Optional.ofNullable(repoUtilizatori.findOne(id1)).orElseThrow(() -> new NetworkException("Utilizatorul cu ID " + id1 + " nu exista!"));
        //daca da null da exceptie
        Optional.ofNullable(repoUtilizatori.findOne(id2))
                .orElseThrow(() -> new NetworkException("Utilizatorul cu ID " + id2 + " nu exista!"));

        Prietenie p = new Prietenie(id1, id2);

        // Impachetam manual rezultatul repoPrietenii.save(p)
        Optional.ofNullable(repoPrietenii.save(p))
                .ifPresent(existing -> {//prietenia e prezenta deja
                    throw new NetworkException("Cei doi utilizatori sunt deja prieteni!");
                });


        notifyObservers(new EntityChangeEvent(ChangeEventType.ADD, p));

    }


    /**
     * Removes a friendship between two users.
     * @param id1 the ID of the first user
     * @param id2 the ID of the second user
     * @throws org.domain.validators.NetworkException if the friendship does not exist
     */
    public void removePrietenie(Long id1, Long id2) {
        Tuple<Long, Long> id = new Tuple<>(id1, id2);
        Prietenie stearsa =Optional.ofNullable(repoPrietenii.delete(id))
                .orElseThrow(() -> new NetworkException("Prietenia nu exista!"));


        notifyObservers(new EntityChangeEvent(ChangeEventType.DELETE, stearsa));
    }

    /**
     * Utility method to delete all friendships of a specific user.
     * @param idUtilizator the ID of the user whose friendships will be deleted
     */
    public void stergePrieteniileUtilizatorului(Long idUtilizator) {
                                                    //sugetie cerinta; coverteste in stream din iterable
        List<Tuple<Long, Long>> prieteniiDeSters = StreamSupport.stream(repoPrietenii.findAll().spliterator(), false)
                //filtru pt doar prietenii de-alu cel de sters
                .filter(p -> p.getId().getLeft().equals(idUtilizator) || p.getId().getRight().equals(idUtilizator))
                //etrage doar idurile; referinta la metoda
                .map(Prietenie::getId)
                .toList();

        prieteniiDeSters.forEach(repoPrietenii::delete);

        //lab7
        if (!prieteniiDeSters.isEmpty()) {
            notifyObservers(new EntityChangeEvent(ChangeEventType.DELETE, idUtilizator));
        }
    }


    /**
     * Returns all friendships.
     * @return an Iterable containing all friendships
     */
    public Iterable<Prietenie> getAllPrietenii() {
        return repoPrietenii.findAll();
    }







    //lab6
    /**
     * Returns one page with the friends of a user. Works only with the database repository.
     * @param userId the id of the user
     * @param pageNumber the number of the page, starting from 0
     * @param pageSize the number of friends on a page
     * @return the page; empty if the user has no friends or pageNumber is after the last page
     * @throws IllegalArgumentException if pageNumber is negative or pageSize is not positive
     * @throws NetworkException if the user does not exist
     * @throws UnsupportedOperationException if the repository does not support paging
     */
    public Page<Utilizator> getPrieteniPage(Long userId, int pageNumber, int pageSize) {
        if (pageNumber < 0 || pageSize <= 0) {
            throw new IllegalArgumentException("Pagina trebuie sa fie >= 0 si dimensiunea paginii > 0!");
        }
        if (!(repoPrietenii instanceof PrietenieDbRepository dbRepo)) {
            throw new UnsupportedOperationException("Paginarea exista doar pentru repository.type=DATABASE");
        }
        Optional.ofNullable(repoUtilizatori.findOne(userId))
                .orElseThrow(() -> new NetworkException("Utilizatorul cu ID " + userId + " nu exista!"));
        return dbRepo.findFriendsOnPage(userId, new Pageable(pageNumber, pageSize));
    }



    //LAB7

    /**
     * Registers an observer for friendship changes.
     *
     * @param e the observer to add
     */
    @Override
    public void addObserver(Observer<EntityChangeEvent> e) {
        observers.add(e);
    }

    /**
     * Removes an observer for friendship changes.
     *
     * @param e the observer to remove
     */
    @Override
    public void removeObserver(Observer<EntityChangeEvent> e) {
        observers.remove(e);
    }

    /**
     * Notifies all registered observers about a friendship change.
     *
     * @param t the change event
     */
    @Override
    public void notifyObservers(EntityChangeEvent t) {
        observers.forEach(o -> o.update(t));
    }





}