package org.repository.db;

import org.domain.Utilizator;
import org.domain.validators.RepositoryException;
import org.domain.validators.ValidationException;
import org.domain.validators.Validator;
import org.repository.Repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UtilizatorDbRepository implements Repository<Long, Utilizator> {
    private Validator<Utilizator> validator;
    private String url;
    private String user;
    private String password;

    public UtilizatorDbRepository(Validator<Utilizator> validator, String url, String user, String password) {
        this.validator = validator;
        this.url = url;
        this.user = user;
        this.password = password;
    }

    @Override
    public Utilizator findOne(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("id must be not null");
        }

        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM users WHERE id = ?")) {

            statement.setLong(1, id);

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

    @Override
    public Iterable<Utilizator> findAll() {
        List<Utilizator> utilizatori = new ArrayList<>();
        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM users ORDER BY id");
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                Utilizator utilizator = new Utilizator(
                        resultSet.getString("first_name"),
                        resultSet.getString("last_name")
                );
                utilizator.setId(resultSet.getLong("id"));
                utilizatori.add(utilizator);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Eroare la findAll utilizator: " + e.getMessage(), e);
        }
        return utilizatori;
    }

    @Override
    public Utilizator save(Utilizator entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity must not be null");
        }
        validator.validate(entity);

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

    @Override
    public Utilizator delete(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("id must not be null");
        }

        Utilizator gasit = findOne(id);
        if (gasit == null) {
            return null; // conform interfetei daca e Optional sau null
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