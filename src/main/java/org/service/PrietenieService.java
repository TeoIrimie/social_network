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

/**
 *  Service for managing Prietenie entities.
 */
public class PrietenieService {
    private final Repository<Tuple<Long, Long>, Prietenie> repoPrietenii;
    private final Repository<Long, Utilizator> repoUtilizatori;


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
    }


    /**
     * Removes a friendship between two users.
     * @param id1 the ID of the first user
     * @param id2 the ID of the second user
     * @throws org.domain.validators.NetworkException if the friendship does not exist
     */
    public void removePrietenie(Long id1, Long id2) {
        Tuple<Long, Long> id = new Tuple<>(id1, id2);
        Optional.ofNullable(repoPrietenii.delete(id))
                .orElseThrow(() -> new NetworkException("Prietenia nu exista!"));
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
    }


    /**
     * Returns all friendships.
     * @return an Iterable containing all friendships
     */
    public Iterable<Prietenie> getAllPrietenii() {
        return repoPrietenii.findAll();
    }
}