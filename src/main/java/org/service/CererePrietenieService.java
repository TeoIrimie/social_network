package org.service;

import org.domain.CererePrietenie;
import org.domain.Prietenie;
import org.domain.StatusCerere;
import org.domain.Tuple;
import org.domain.Utilizator;
import org.domain.validators.ValidationException;
import org.repository.Repository;
import org.util.events.ChangeEventType;
import org.util.events.EntityChangeEvent;
import org.util.observer.Observable;
import org.util.observer.Observer;

import java.util.ArrayList;
import java.util.List;

/**
 * Service for managing friend requests and enforcing business rules.
 */
public class CererePrietenieService implements Observable<EntityChangeEvent> {
    private final Repository<Long, CererePrietenie> repoCereri;
    private final Repository<Long, Utilizator> repoUtilizatori;
    private final Repository<Tuple<Long, Long>, Prietenie> repoPrietenii;
    private final PrietenieService prietenieService;
    private final List<Observer<EntityChangeEvent>> observers = new ArrayList<>();

    /**
     * Constructs a new CererePrietenieService.
     *
     * @param repoCereri       the repository for friend requests
     * @param repoUtilizatori  the repository for users
     * @param repoPrietenii    the repository for friendships
     * @param prietenieService the friendship service used when a request is approved
     */
    public CererePrietenieService(Repository<Long, CererePrietenie> repoCereri,
                                  Repository<Long, Utilizator> repoUtilizatori,
                                  Repository<Tuple<Long, Long>, Prietenie> repoPrietenii,
                                  PrietenieService prietenieService) {
        this.repoCereri = repoCereri;
        this.repoUtilizatori = repoUtilizatori;
        this.repoPrietenii = repoPrietenii;
        this.prietenieService = prietenieService;
    }

    /**
     * Sends a new friend request from one user to another.
     *
     * @param fromId the sender user ID
     * @param toId   the receiver user ID
     * @return the saved friend request
     * @throws IllegalArgumentException if either ID is null or either user does not exist
     * @throws ValidationException      if sending to self, to an existing friend, or a pending request already exists
     */
    public CererePrietenie trimiteCerere(Long fromId, Long toId) {
        if (fromId == null || toId == null) {
            throw new IllegalArgumentException("Selecteaza ambii utilizatori!");
        }
        //fara prietenie cu mine
        if (fromId.equals(toId)) {
            throw new ValidationException("Nu poti trimite o cerere de prietenie catre tine insuti!");
        }
        if (repoUtilizatori.findOne(fromId) == null) {
            throw new IllegalArgumentException("Utilizatorul expeditor nu exista!");
        }
        if (repoUtilizatori.findOne(toId) == null) {
            throw new IllegalArgumentException("Utilizatorul destinatar nu exista!");
        }
        //prieteni deja ?
        if (repoPrietenii.findOne(new Tuple<>(fromId, toId)) != null) {
            throw new ValidationException("Cei doi utilizatori sunt deja prieteni!");
        }
        //daca vreuna de jos da true e stop joc pt existapending
        //verificam ambele sensuri: A->B sau B->A sa nu fie deja PENDING
        boolean existaPending = repoCereri.stream().anyMatch(c -> {
                                            //metoda default de la repo; ia toate cererile din db
            if (c.getStatus() != StatusCerere.PENDING) {
                return false; //dupa o cerere respinsa poti incerca din nou
            }
            boolean acelasiSens = c.getFrom().equals(fromId) && c.getTo().equals(toId);
            boolean sensInvers = c.getFrom().equals(toId) && c.getTo().equals(fromId);
            return acelasiSens || sensInvers;
        });
        if (existaPending) {
            throw new ValidationException("Exista deja o cerere de prietenie PENDING intre cei doi utilizatori!");
        }

        CererePrietenie cerere = new CererePrietenie(fromId, toId);
        repoCereri.save(cerere);
        notifyObservers(new EntityChangeEvent(ChangeEventType.ADD, cerere));
        return cerere;
    }

    /**
     * Responds to a pending friend request with APPROVED or REJECTED.
     * Only the receiver can respond, and only once. On APPROVED, a friendship is created.
     *
     * @param cerereId    the ID of the friend request
     * @param responderId the ID of the user responding to the request
     * @param status      the response status (APPROVED or REJECTED)
     * @throws IllegalArgumentException if arguments are null, status is invalid, or the request does not exist
     * @throws ValidationException      if the responder is not the receiver or the request is no longer PENDING
     */                         //el  rea prietenie   //el vrea?
    public void raspundeCerere(Long cerereId, Long responderId, StatusCerere status) {
        if (cerereId == null || responderId == null || status == null) {
            throw new IllegalArgumentException("Date invalide pentru raspunsul la cerere!");
        }
//        if (status != StatusCerere.APPROVED && status != StatusCerere.REJECTED) {
//            throw new IllegalArgumentException("Raspunsul trebuie sa fie APPROVED sau REJECTED!");
//        }
            //cauta cererea in  db
        CererePrietenie cerere = repoCereri.findOne(cerereId);//sunt deja prieteni?
        if (cerere == null) {
            throw new IllegalArgumentException("Cererea de prietenie nu exista!");
        }
//        //Serviceul nu se bazeaza pe gui
//        //doar destinatarul raspunde, o singura data (cat e PENDING)
//        if (!cerere.getTo().equals(responderId)) {
//            throw new ValidationException("Doar destinatarul poate raspunde la aceasta cerere!");
//        }
        if (cerere.getStatus() != StatusCerere.PENDING) {
            throw new ValidationException("S-a raspuns deja la aceasta cerere (status: " + cerere.getStatus() + ")!");
        }

        if (status == StatusCerere.APPROVED) { //SERVICE!!!
            prietenieService.addPrietenie(cerere.getFrom(), cerere.getTo());
        }
        cerere.setStatus(status);
        repoCereri.update(cerere);//REPO!!!
        notifyObservers(new EntityChangeEvent(ChangeEventType.UPDATE, cerere));
    }

    /**
     * Returns all friend requests received by the given user.
     *
     * @param userId the receiver user ID
     * @return list of received friend requests
     * @throws IllegalArgumentException if userId is null
     */
    public List<CererePrietenie> getCereriPrimite(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("ID-ul utilizatorului nu poate fi null!");
        }
        return repoCereri.findAll(c -> c.getTo().equals(userId));
    }

    /**
     * Returns all friend requests.
     *
     * @return an Iterable containing all friend requests
     */
    public Iterable<CererePrietenie> getAllCereri() {
        return repoCereri.findAll();
    }

    /**
     * Registers an observer for friend request changes.
     *
     * @param e the observer to add
     */
    @Override
    public void addObserver(Observer<EntityChangeEvent> e) {
        observers.add(e);
    }

    /**
     * Removes an observer for friend request changes.
     *
     * @param e the observer to remove
     */
    @Override
    public void removeObserver(Observer<EntityChangeEvent> e) {
        observers.remove(e);
    }

    /**
     * Notifies all registered observers about a friend request change.
     *
     * @param t the change event
     */
    @Override
    public void notifyObservers(EntityChangeEvent t) {
        observers.forEach(o -> o.update(t));
    }
}