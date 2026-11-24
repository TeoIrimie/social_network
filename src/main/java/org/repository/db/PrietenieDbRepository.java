package org.repository.db;

import org.domain.Prietenie;
import org.domain.Tuple;
import org.domain.validators.RepositoryException;
import org.domain.validators.Validator;
import org.domain.Utilizator;
import org.repository.Repository;
import org.util.paging.Page;
import org.util.paging.Pageable;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository for managing Prietenie entities in a PostgreSQL database.
 */
public class PrietenieDbRepository implements Repository<Tuple<Long, Long>, Prietenie> {
    private final Validator<Prietenie> validator;
    private final String url;
    private final String user;
    private final String password;

    /**
     * Constructor for PrietenieDbRepository.
     * @param validator the validator for Prietenie entities
     * @param url the JDBC URL of the database
     * @param user the database username
     * @param password the database password
     */
    public PrietenieDbRepository(Validator<Prietenie> validator, String url, String user, String password) {
        this.validator = validator;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    /**
     * Orders the user IDs in ascending order (min, max) for consistent storage.
     * @param id the tuple containing the two user IDs
     * @return a new Tuple with ordered IDs
     */
    private Tuple<Long, Long> ordoneazaTuplu(Tuple<Long, Long> id) {
        Long id1 = Math.min(id.getLeft(), id.getRight());
        Long id2 = Math.max(id.getLeft(), id.getRight());
        return new Tuple<>(id1, id2);
    }

    /**
     * Finds a friendship in the database by its composite identifier.
     * @param id the tuple of user IDs, must not be null
     * @return the friendship with the specified id, or null if it does not exist
     * @throws IllegalArgumentException if id is null
     * @throws RepositoryException if a database access error occurs
     */
    @Override
    public Prietenie findOne(Tuple<Long, Long> id) {
        if (id == null) {
            throw new IllegalArgumentException("id must be not null");
        }

        Tuple<Long, Long> orderedId = ordoneazaTuplu(id);

        String sql = "SELECT * FROM friendships WHERE id1 = ? AND id2 = ?";
        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, orderedId.getLeft());
            statement.setLong(2, orderedId.getRight());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Prietenie prietenie = new Prietenie(
                            resultSet.getLong("id1"),
                            resultSet.getLong("id2")
                    );
                    prietenie.setDate(resultSet.getTimestamp("friends_from").toLocalDateTime());
                    return prietenie;
                }
            }
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la findOne prietenie: " + e.getMessage(), e);
        }
        return null;
    }

    /**
     * Returns all friendships from the database ordered by user IDs.
     * @return an Iterable containing all friendships
     * @throws RepositoryException if a database access error occurs
     */
    @Override
    public Iterable<Prietenie> findAll() {
        List<Prietenie> prietenii = new ArrayList<>();
        String sql = "SELECT * FROM friendships ORDER BY id1, id2";
        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                Prietenie prietenie = new Prietenie(
                        resultSet.getLong("id1"),
                        resultSet.getLong("id2")
                );
                prietenie.setDate(resultSet.getTimestamp("friends_from").toLocalDateTime());
                prietenii.add(prietenie);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la findAll prietenii: " + e.getMessage(), e);
        }
        return prietenii;
    }


    //new-lab6
    /**
     * Returns the friends of a user from one page, ordered by id.
     * @param userId the id of the user whose friends are returned
     * @param pageable the number (from 0) and the size of the requested page
     * @return the page with the friends and the total number of friends of the user;
     * an empty page if the user has no friends or the page is after the last one
     * @throws RepositoryException if a database access error occurs
     */

    public Page<Utilizator> findFriendsOnPage(Long userId, Pageable pageable) {
        String sqlCount = "SELECT count(*) FROM friendships WHERE id1 = ? OR id2 = ?";
        // prietenul este celalalt id din prietenie
        String sql = "SELECT u.id, u.first_name, u.last_name FROM friendships f " +
                "JOIN users u ON u.id = CASE WHEN f.id1 = ? THEN f.id2 ELSE f.id1 END " +
                "WHERE f.id1 = ? OR f.id2 = ? ORDER BY u.id LIMIT ? OFFSET ?";


        //count
        try (Connection connection = DriverManager.getConnection(url, user, password)) {
            int total = 0;
            try (PreparedStatement statement = connection.prepareStatement(sqlCount)) {
                statement.setLong(1, userId);
                statement.setLong(2, userId);
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (resultSet.next()) {
                        total = resultSet.getInt(1);
                    }
                }
            }
            if (total == 0) {
                return new Page<>(List.of(), 0);
            }
            //utilizatorii care sunt prieteni
            List<Utilizator> prieteni = new ArrayList<>();
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, userId);
                statement.setLong(2, userId);
                statement.setLong(3, userId);
                statement.setInt(4, pageable.pageSize());
                statement.setInt(5, pageable.offset());
                try (ResultSet resultSet = statement.executeQuery()) {
                    while (resultSet.next()) {
                        Utilizator prieten = new Utilizator(
                                resultSet.getString("first_name"),
                                resultSet.getString("last_name")
                        );
                        prieten.setId(resultSet.getLong("id"));
                        prieteni.add(prieten);
                    }
                }
            }
            return new Page<>(prieteni, total);
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la findFriendsOnPage: " + e.getMessage(), e);
        }
    }




















    /**
     * Saves the given friendship into the database.
     * @param entity the friendship to be saved, must not be null
     * @return null if the friendship is saved, otherwise returns the entity (if it already exists)
     * @throws IllegalArgumentException if the given entity is null
     * @throws org.domain.validators.ValidationException if the entity is not valid
     * @throws RepositoryException if a database access error occurs
     */
    @Override
    public Prietenie save(Prietenie entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity must not be null");
        }
        validator.validate(entity);

        // Ordine corecta
        Long id1 = Math.min(entity.getId().getLeft(), entity.getId().getRight());
        Long id2 = Math.max(entity.getId().getLeft(), entity.getId().getRight());
        Tuple<Long, Long> orderedId = new Tuple<>(id1, id2);

        if (findOne(orderedId) != null) {
            return entity;
        }

        String sql = "INSERT INTO friendships (id1, id2, friends_from) VALUES (?, ?, ?)";
        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, id1);
            ps.setLong(2, id2);
            ps.setTimestamp(3, Timestamp.valueOf(entity.getDate()));

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RepositoryException("Eroare la save prietenie: " + e.getMessage(), e);
        }
        return null; // Return null pt succes
    }

    /**
     * Removes the friendship with the specified composite id from the database.
     * @param id the tuple of user IDs to be removed, must not be null
     * @return the removed friendship, or null if there is no friendship with the given id
     * @throws IllegalArgumentException if the given id is null
     * @throws RepositoryException if a database access error occurs
     */
    @Override
    public Prietenie delete(Tuple<Long, Long> id) {
        if (id == null) {
            throw new IllegalArgumentException("id must be not null");
        }

        Tuple<Long, Long> orderedId = ordoneazaTuplu(id);
        Prietenie gasita = findOne(orderedId);
        if (gasita == null) {
            return null;
        }

        String sql = "DELETE FROM friendships WHERE id1 = ? AND id2 = ?";
        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setLong(1, orderedId.getLeft());
            ps.setLong(2, orderedId.getRight());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RepositoryException("Eroare la delete prietenie: " + e.getMessage(), e);
        }

        return gasita; // Return deleted entity
    }

    /**
     * Updates the given friendship in the database.
     * @param entity the friendship to be updated, must not be null
     * @return null if the friendship is updated, otherwise returns the entity (if id does not exist)
     * @throws IllegalArgumentException if the given entity is null
     * @throws org.domain.validators.ValidationException if the entity is not valid
     * @throws RepositoryException if a database access error occurs
     */
    @Override
    public Prietenie update(Prietenie entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity must not be null");
        }
        validator.validate(entity);

        Long id1 = Math.min(entity.getId().getLeft(), entity.getId().getRight());
        Long id2 = Math.max(entity.getId().getLeft(), entity.getId().getRight());

        String sql = "UPDATE friendships SET friends_from = ? WHERE id1 = ? AND id2 = ?";
        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setTimestamp(1, Timestamp.valueOf(entity.getDate()));
            ps.setLong(2, id1);
            ps.setLong(3, id2);

            int rows = ps.executeUpdate();
            if (rows == 0) {
                return entity; // ID not found
            }

        } catch (SQLException e) {
            throw new RepositoryException("Eroare la update prietenie: " + e.getMessage(), e);
        }

        return null;
    }
}