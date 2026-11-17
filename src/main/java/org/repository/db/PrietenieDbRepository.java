package org.repository.db;

import org.domain.Prietenie;
import org.domain.Tuple;
import org.domain.validators.RepositoryException;
import org.domain.validators.Validator;
import org.repository.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PrietenieDbRepository implements Repository<Tuple<Long, Long>, Prietenie> {
    private final Validator<Prietenie> validator;
    private final String url;
    private final String user;
    private final String password;

    public PrietenieDbRepository(Validator<Prietenie> validator, String url, String user, String password) {
        this.validator = validator;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    private Tuple<Long, Long> ordoneazaTuplu(Tuple<Long, Long> id) {
        Long id1 = Math.min(id.getLeft(), id.getRight());
        Long id2 = Math.max(id.getLeft(), id.getRight());
        return new Tuple<>(id1, id2);
    }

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

    @Override
    public Prietenie save(Prietenie entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity must not be null");
        }
        validator.validate(entity);

        // Ordine corectă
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
        return null; // Return null on success
    }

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