package org.repository.factory;

import org.domain.Prietenie;
import org.domain.Tuple;
import org.domain.Utilizator;
import org.domain.validators.Validator;
import org.repository.InMemoryRepository;
import org.repository.Repository;
import org.repository.db.PrietenieDbRepository;
import org.repository.db.UtilizatorDbRepository;
import org.repository.file.PrietenieFileRepository;
import org.repository.file.UtilizatorFileRepository;

import java.util.EnumMap;
import java.util.Map;
import java.util.Properties;
import java.util.function.Supplier;

import org.domain.CererePrietenie;
import org.repository.db.CererePrietenieDbRepository;


public class RepositoryFactory {
    private final Properties config;

    public RepositoryFactory(Properties config) {
        this.config = config;
    }



    /**
     * Creates a repository for Utilizator based on the configuration properties.
     * @param validator the validator used for Utilizator entities
     * @return a Repository instance for Utilizator
     * @throws IllegalArgumentException if the repository type is missing or unknown
     */
    public Repository<Long, Utilizator> createUtilizatorRepository(Validator<Utilizator> validator) {
        String tipStocare = config.getProperty("repository.type");
        if (tipStocare == null) {
            throw new IllegalArgumentException("repository.type lipseste din configurare!");
        }

        RepositoryType type = RepositoryType.valueOf(tipStocare.trim().toUpperCase());

        // Harta care asociaza fiecarui tip reteta (Supplier-ul) de creare
        Map<RepositoryType, Supplier<Repository<Long, Utilizator>>> mapCreatori = new EnumMap<>(RepositoryType.class);
        //Cheia este tipul de stocare (un RepositoryType: MEMORY,...
        //Valoarea (Value) este reteta (Supplier) care stie sa creeze repository-ul pentru acel tip.

                                                //expresie lambda de tip Supplier
        mapCreatori.put(RepositoryType.MEMORY, () -> new InMemoryRepository<>(validator));
        mapCreatori.put(RepositoryType.FILE, () -> new UtilizatorFileRepository(validator, config.getProperty("file.utilizatori")));
        mapCreatori.put(RepositoryType.DATABASE, () -> new UtilizatorDbRepository(validator, config.getProperty("repository.db.url"), config.getProperty("repository.db.user"), config.getProperty("repository.db.password")));

        Supplier<Repository<Long, Utilizator>> supplier = mapCreatori.get(type);
        if (supplier == null) {
            throw new IllegalArgumentException("Tip de repository necunoscut: " + type);
        }

        // Se apeleaza get() doar pentru tipul selectat din config
        //initierea efectiva
        return supplier.get();



//        RepositoryType type = RepositoryType.valueOf(tipStocare);
//        switch (type) {
//            case MEMORY:
//                return new InMemoryRepository<>(validator);
//            case FILE:
//                return new UtilizatorFileRepository(validator, config.getProperty("file.utilizatori"));
//            case DATABASE:
//                return new UtilizatorDbRepository(validator, config.getProperty("db.url"), config.getProperty("db.user"), config.getProperty("db.password"));
//            default:
//                throw new IllegalArgumentException("Tip de repository necunoscut pentru utilizatori!");
//        }
    }


    /**
     * Creates a repository for Prietenie based on the configuration properties.
     * @param validator the validator used for Prietenie entities
     * @return a Repository instance for prietenie
     * @throws IllegalArgumentException if the repository type is missing or unknown
     */
    public Repository<Tuple<Long, Long>, Prietenie> createPrietenieRepository(Validator<Prietenie> validator) {
        String tipStocare = config.getProperty("repository.type");
        if (tipStocare == null) {
            throw new IllegalArgumentException("repository.type lipseste din configurare!");
        }

        RepositoryType type = RepositoryType.valueOf(tipStocare.trim().toUpperCase());

        Map<RepositoryType, Supplier<Repository<Tuple<Long, Long>, Prietenie>>> mapCreatori = new EnumMap<>(RepositoryType.class);

        mapCreatori.put(RepositoryType.MEMORY, () -> new InMemoryRepository<>(validator));
        mapCreatori.put(RepositoryType.FILE, () -> new PrietenieFileRepository(validator, config.getProperty("file.prietenii")));
        mapCreatori.put(RepositoryType.DATABASE, () -> new PrietenieDbRepository(validator, config.getProperty("repository.db.url"), config.getProperty("repository.db.user"), config.getProperty("repository.db.password")));

        Supplier<Repository<Tuple<Long, Long>, Prietenie>> supplier = mapCreatori.get(type);
        if (supplier == null) {
            throw new IllegalArgumentException("Tip de repository necunoscut: " + type);
        }

        return supplier.get();



//        RepositoryType type = RepositoryType.valueOf(tipStocare);
//        switch (type) {
//            case MEMORY:
//                return new InMemoryRepository<>(validator);
//            case FILE:
//                //config proprieties are pathul
//                return new PrietenieFileRepository(validator, config.getProperty("file.prietenii"));
//            case DATABASE:
//                return new PrietenieDbRepository(validator, config.getProperty("db.url"), config.getProperty("db.user"), config.getProperty("db.password"));
//            default:
//                throw new IllegalArgumentException("Tip de repository necunoscut pentru prietenii!");
//        }
    }



    /**
     * Creates a repository for CererePrietenie based on the configuration properties.
     *
     * @param validator the validator used for CererePrietenie entities
     * @return a Repository instance for CererePrietenie
     * @throws IllegalArgumentException if the repository type is missing or unsupported
     */
    public Repository<Long, CererePrietenie> createCererePrietenieRepository(Validator<CererePrietenie> validator) {
        String tipStocare = config.getProperty("repository.type");
        if (tipStocare == null) {
            throw new IllegalArgumentException("repository.type lipseste din configurare!");
        }

        RepositoryType type = RepositoryType.valueOf(tipStocare.trim().toUpperCase());

        Map<RepositoryType, Supplier<Repository<Long, CererePrietenie>>> mapCreatori = new EnumMap<>(RepositoryType.class);
        mapCreatori.put(RepositoryType.MEMORY, () -> new InMemoryRepository<>(validator));
        mapCreatori.put(RepositoryType.DATABASE, () -> new CererePrietenieDbRepository(
                validator,
                config.getProperty("repository.db.url"),
                config.getProperty("repository.db.user"),
                config.getProperty("repository.db.password")
        ));

        Supplier<Repository<Long, CererePrietenie>> supplier = mapCreatori.get(type);
        if (supplier == null) {
            throw new IllegalArgumentException("Tip de repository nesuportat pentru cereri de prietenie: " + type);
        }

        return supplier.get();
    }



}