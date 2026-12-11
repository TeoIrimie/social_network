package org.repository.db;

import org.domain.CererePrietenie;
import org.domain.StatusCerere;
import org.domain.validators.RepositoryException;
import org.domain.validators.ValidationException;
import org.domain.validators.Validator;
import org.repository.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC repository for managing CererePrietenie entities in PostgreSQL.
 */
public class CererePrietenieDbRepository implements Repository<Long, CererePrietenie> {
    private final Validator<CererePrietenie> validator;
    private final String url;
    private final String user;
    private final String password;

    /**
     * Constructs a new CererePrietenieDbRepository.
     *
     * @param validator the validator for friend requests
     * @param url       the JDBC database URL
     * @param user      the database username
     * @param password  the database password
     */
    public CererePrietenieDbRepository(Validator<CererePrietenie> validator, String url, String user, String password) {
        this.validator = validator;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    //helper: scoate o cerere din randul curent din ResultSet si construieste un obiect Java CererePrietenie
    private CererePrietenie extractEntity(ResultSet resultSet) throws SQLException {
        CererePrietenie cerere = new CererePrietenie(
                resultSet.getLong("from_id"),
                resultSet.getLong("to_id"),
                //transform textul ex"PENDING" din DB in enum-ul Java
                StatusCerere.valueOf(resultSet.getString("status")),
                resultSet.getTimestamp("date").toLocalDateTime()
        );
        cerere.setId(resultSet.getLong("id"));
        return cerere;
    }

    /**
     * Finds a friend request by its ID.
     *
     * @param id the ID of the friend request, must not be null
     * @return the friend request if found, or null otherwise
     * @throws IllegalArgumentException if id is null
     * @throws RepositoryException      if a database error occurs
     */
    @Override
    public CererePrietenie findOne(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("id must be not null");
        }
        String sql = "SELECT * FROM friend_requests WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);//pune id in locul primului ?
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return extractEntity(resultSet);
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la findOne cerere: " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Returns all friend requests ordered by ID.
     *
     * @return an Iterable containing all friend requests
     * @throws RepositoryException if a database error occurs
     */
    @Override
    public Iterable<CererePrietenie> findAll() {
        List<CererePrietenie> cereri = new ArrayList<>();
        String sql = "SELECT * FROM friend_requests ORDER BY id";
        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                cereri.add(extractEntity(resultSet));//face obiectul si il baga in lista
            }
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la findAll cereri: " + e.getMessage(), e);
        }
        return cereri;
    }

    /**
     * Saves a new friend request into the database and sets its generated ID.
     *
     * @param entity the friend request to save, must not be null
     * @return null if saved successfully, or the entity if its ID already exists
     * @throws IllegalArgumentException if entity is null
     * @throws ValidationException      if entity is not valid
     * @throws RepositoryException      if a database error occurs
     */
    //returneaza null daca salvarea a reusit
    @Override
    public CererePrietenie save(CererePrietenie entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity must not be null");
        }
        validator.validate(entity);
        if (entity.getId() != null && findOne(entity.getId()) != null) {
            return entity;
        }

        String sql = "INSERT INTO friend_requests (from_id, to_id, status, date) VALUES (?, ?, ?, ?)";
        //luam id-ul generat automat de baza de date
        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, entity.getFrom());
            ps.setLong(2, entity.getTo());
            ps.setString(3, entity.getStatus().name());
            ps.setTimestamp(4, Timestamp.valueOf(entity.getDate()));
            ps.executeUpdate();//baga efectiv randul in baza de date

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    entity.setId(keys.getLong(1));
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la save cerere: " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Deletes a friend request by its ID.
     *
     * @param id the ID of the friend request to delete, must not be null
     * @return the removed friend request, or null if not found
     * @throws IllegalArgumentException if id is null
     * @throws RepositoryException      if a database error occurs
     */
    @Override
    public CererePrietenie delete(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("id must not be null");
        }
        CererePrietenie gasita = findOne(id);
        if (gasita == null) {
            return null;
        }

        String sql = "DELETE FROM friend_requests WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la delete cerere: " + e.getMessage(), e);
        }
        return gasita;
    }

    /**
     * Updates an existing friend request in the database.
     *
     * @param entity the friend request to update, must not be null
     * @return null if updated successfully, or the entity if its ID does not exist
     * @throws IllegalArgumentException if entity is null
     * @throws ValidationException      if entity is not valid or its ID is null
     * @throws RepositoryException      if a database error occurs
     */
    @Override
    public CererePrietenie update(CererePrietenie entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity must not be null");
        }
        validator.validate(entity);
        if (entity.getId() == null) {
            throw new ValidationException("ID invalid;");
        }

        String sql = "UPDATE friend_requests SET from_id = ?, to_id = ?, status = ?, date = ? WHERE id = ?";
        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, entity.getFrom());
            ps.setLong(2, entity.getTo());
            ps.setString(3, entity.getStatus().name());
            ps.setTimestamp(4, Timestamp.valueOf(entity.getDate()));
            ps.setLong(5, entity.getId());

            int rows = ps.executeUpdate();//cate randuri au fost modificate in bd
            if (rows == 0) {
                return entity; //0 randuri modificate = id inexistent
            }
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la update cerere: " + e.getMessage(), e);
        }
        return null;
    }
}