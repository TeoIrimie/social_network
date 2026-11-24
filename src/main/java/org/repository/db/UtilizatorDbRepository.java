package org.repository.db;

import org.domain.Utilizator;
import org.domain.validators.RepositoryException;
import org.domain.validators.ValidationException;
import org.domain.validators.Validator;
import org.repository.PagingRepository;
import org.util.paging.Page;
import org.util.paging.Pageable;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Repository for managing Utilizator entities in a PostgreSQL database.
 */
public class UtilizatorDbRepository implements PagingRepository<Long, Utilizator> {
    private Validator<Utilizator> validator;
    private String url;
    private String user;
    private String password;

    /**
     * Constructor for UtilizatorDbRepository.
     * @param validator the validator for Utilizator entities
     * @param url the JDBC URL of the database
     * @param user the database username
     * @param password the database password
     */
    public UtilizatorDbRepository(Validator<Utilizator> validator, String url, String user, String password) {
        this.validator = validator;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    /**
     * Finds a user in the database by its identifier.
     * @param id the id of the user to be returned, must not be null
     * @return the user with the specified id, or null if there is no user with the given id
     * @throws IllegalArgumentException if id is null
     * @throws RepositoryException if a database access error occurs
     */
    @Override
    public Utilizator findOne(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("id must be not null");
        }//check

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM users WHERE id = ?")) {
                                                                                    //linia de sql
            statement.setLong(1, id); //schimbam ? 1 cu id

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Utilizator utilizator = new Utilizator(
                            resultSet.getString("first_name"),
                            resultSet.getString("last_name")
                    );
                    utilizator.setId(resultSet.getLong("id"));
                    return utilizator;
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la findOne utilizator: " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Returns all users from the database ordered by id.
     * @return an Iterable containing all users
     * @throws RepositoryException if a database access error occurs
     */
    @Override
    public Iterable<Utilizator> findAll() {
        List<Utilizator> utilizatori = new ArrayList<>(); //save in list
        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM users ORDER BY id");
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                Utilizator utilizator = new Utilizator(
                        resultSet.getString("first_name"),
                        resultSet.getString("last_name")
                );
                utilizator.setId(resultSet.getLong("id"));
                utilizatori.add(utilizator);//aici se adauga
            }
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la findAll utilizator: " + e.getMessage(), e);
        }
        return utilizatori;
    }


    //new-lab6
    /**
     * Returns the users of one page, ordered by id.
     * @param pageable the number (from 0) and the size of the requested page
     * @return the page with the users and the total number of users;
     * an empty page if there are no users or the page is after the last one
     * @throws RepositoryException if a database access error occurs
     */
    @Override
    public Page<Utilizator> findAllOnPage(Pageable pageable) {
        try (Connection connection = DriverManager.getConnection(url, user, password)) {

            //nr total calc in count
            int total = count(connection);

            //lista goala si 0, nu mai intra in select
            if (total == 0) {
                return new Page<>(List.of(), 0);
            }
            return new Page<>(findAllOnPage(connection, pageable), total);
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la findAllOnPage utilizator: " + e.getMessage(), e);
        }
    }

    // numarul total de utilizatori, pe conexiunea primita
    private int count(Connection connection) {
        try (PreparedStatement statement = connection.prepareStatement("SELECT count(*) FROM users");
             ResultSet resultSet = statement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la count utilizator: " + e.getMessage(), e);
        }
    }

    // doar utilizatorii de pe pagina ceruta HELPER
    private List<Utilizator> findAllOnPage(Connection connection, Pageable pageable) {
        List<Utilizator> utilizatori = new ArrayList<>();//pagina goala, lista goala
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT * FROM users ORDER BY id LIMIT ? OFFSET ?")) {
            statement.setInt(1, pageable.pageSize());//limit-maxim de utilizatori
            statement.setInt(2, pageable.offset());//offset-peste cati sare
            try (ResultSet resultSet = statement.executeQuery()) {//try in try sa inchida si resultset

                //ii ia pe rand
                while (resultSet.next()) {
                    Utilizator utilizator = new Utilizator(
                            resultSet.getString("first_name"),
                            resultSet.getString("last_name")
                    );
                    utilizator.setId(resultSet.getLong("id"));
                    utilizatori.add(utilizator);//add la lista
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la findAllOnPage utilizator: " + e.getMessage(), e);
        }
        return utilizatori;
    }




















    /**
     * Saves the given user into the database and sets its generated ID.
     * @param entity the user to be saved, must not be null
     * @return null if the given user is saved, otherwise returns the entity (if id already exists)
     * @throws IllegalArgumentException if the given entity is null
     * @throws ValidationException if the entity is not valid
     * @throws RepositoryException if a database access error occurs
     */
    @Override
    public Utilizator save(Utilizator entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity must not be null");
        }
        validator.validate(entity);
        //il am deja
        if (entity.getId() != null && findOne(entity.getId()) != null) {
            return entity;
        }


        validator.validate(entity);

        String sql = "INSERT INTO users (first_name, last_name) VALUES (?, ?)";

        // RETURN_GENERATED_KEYS pentru a lua id-ul
        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, entity.getFirstName());
            ps.setString(2, entity.getLastName());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    entity.setId(keys.getLong(1)); // id generat din baza de date
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la save utilizator: " + e.getMessage(), e);
        }

        return null;
    }

    /**
     * Removes the user with the specified id from the database.
     * @param id the id of the user to be removed, must not be null
     * @return the removed user, or null if there is no user with the given id
     * @throws IllegalArgumentException if the given id is null
     * @throws RepositoryException if a database access error occurs
     */
    @Override
    public Utilizator delete(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("id must not be null");
        }

        Utilizator gasit = findOne(id);
        if (gasit == null) {
            return null;
        }

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = connection.prepareStatement("DELETE FROM users WHERE id = ?")) {

            ps.setLong(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RepositoryException("Eroare la delete utilizator: " + e.getMessage(), e);
        }
        return gasit;
    }

    /**
     * Updates the given user in the database.
     * @param entity the user to be updated, must not be null
     * @return null if the user is updated, otherwise returns the entity (if id does not exist)
     * @throws IllegalArgumentException if the given entity is null
     * @throws ValidationException if the entity is not valid or its ID is null
     * @throws RepositoryException if a database access error occurs
     */
    @Override
    public Utilizator update(Utilizator entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity must not be null");
        }
        validator.validate(entity);

        if (entity.getId() == null) {
            throw new ValidationException("ID invalid;");
        }

        String sql = "UPDATE users SET first_name = ?, last_name = ? WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, entity.getFirstName());
            ps.setString(2, entity.getLastName());
            ps.setLong(3, entity.getId());

            int rowsUpdated = ps.executeUpdate();
            if (rowsUpdated == 0) {
                return entity; // ID inexistent
            }
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la update utilizator: " + e.getMessage(), e);
        }
        return null;
    }
}