package org.delcom.ifs25045proyekpbo2026springboot.adapter.repository;

import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCare;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Recurrence;
import org.delcom.ifs25045proyekpbo2026springboot.domain.repository.IPetCareRepository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Repository perawatan berbasis JDBC (PostgreSQL).
 */
public class JdbcPetCareRepository implements IPetCareRepository {
    private final DataSource dataSource;

    public JdbcPetCareRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public List<PetCare> findAll() {
        String sql = """
                SELECT id, user_id, pet_name, pet_type, title, description, cover_path, finished, created_at, finished_at,
                       due_date, recurrence, pet_id
                FROM pet_cares ORDER BY created_at DESC, id DESC
                """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            List<PetCare> petCares = new ArrayList<>();
            while (rs.next()) {
                petCares.add(mapRow(rs));
            }
            return petCares;
        } catch (SQLException ex) {
            throw new IllegalStateException("Gagal membaca daftar perawatan", ex);
        }
    }

    @Override
    public List<PetCare> findByUserId(int userId) {
        String sql = """
                SELECT id, user_id, pet_name, pet_type, title, description, cover_path, finished, created_at, finished_at,
                       due_date, recurrence, pet_id
                FROM pet_cares WHERE user_id = ? ORDER BY created_at DESC, id DESC
                """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet rs = statement.executeQuery()) {
                List<PetCare> petCares = new ArrayList<>();
                while (rs.next()) {
                    petCares.add(mapRow(rs));
                }
                return petCares;
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Gagal membaca perawatan pengguna", ex);
        }
    }

    @Override
    public Optional<PetCare> findById(Integer id) {
        String sql = """
                SELECT id, user_id, pet_name, pet_type, title, description, cover_path, finished, created_at, finished_at,
                       due_date, recurrence, pet_id
                FROM pet_cares WHERE id = ?
                """;
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet rs = null;
        try {
            connection = dataSource.getConnection();
            statement = connection.prepareStatement(sql);
            statement.setInt(1, id);
            rs = statement.executeQuery();
            if (rs.next()) {
                return Optional.of(mapRow(rs));
            }
            return Optional.empty();
        } catch (SQLException ex) {
            throw new IllegalStateException("Gagal membaca perawatan", ex);
        } finally {
            closeQuietly(rs);
            closeQuietly(statement);
            closeQuietly(connection);
        }
    }

    @Override
    public PetCare save(PetCare entity) {
        return save(entity.getUserId(), entity.getPetId(), entity.getPetName(), entity.getPetType(),
                entity.getTitle(), entity.getDescription(), entity.getDueDate(), entity.getRecurrence());
    }

    @Override
    public PetCare save(int userId, Integer petId, String petName, String petType, String title,
                        String description, LocalDateTime dueDate, Recurrence recurrence) {
        Recurrence safeRecurrence = recurrence == null ? Recurrence.NONE : recurrence;
        String sql = """
                INSERT INTO pet_cares (user_id, pet_name, pet_type, title, description, cover_path, finished,
                                       created_at, finished_at, due_date, recurrence, pet_id)
                VALUES (?, ?, ?, ?, ?, NULL, FALSE, ?, NULL, ?, ?, ?)
                """;
        LocalDateTime createdAt = LocalDateTime.now();
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, userId);
            statement.setString(2, petName == null ? "" : petName);
            statement.setString(3, petType == null ? "" : petType);
            statement.setString(4, title);
            statement.setString(5, description == null ? "" : description);
            statement.setTimestamp(6, Timestamp.valueOf(createdAt));
            setNullableTimestamp(statement, 7, dueDate);
            statement.setString(8, safeRecurrence.name());
            setNullableInt(statement, 9, petId);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new IllegalStateException("Gagal mendapatkan ID perawatan baru");
                }
                return new PetCare(keys.getInt(1), userId, petName, petType, title, description, null, false, createdAt, null,
                        dueDate, safeRecurrence, petId);
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Gagal menyimpan perawatan", ex);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM pet_cares WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new IllegalStateException("Gagal menghapus perawatan", ex);
        }
    }

    @Override
    public void update(PetCare entity) {
        String sql = """
                UPDATE pet_cares
                SET pet_name = ?, pet_type = ?, title = ?, description = ?, cover_path = ?, finished = ?, finished_at = ?,
                    due_date = ?, recurrence = ?, pet_id = ?
                WHERE id = ?
                """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, entity.getPetName());
            statement.setString(2, entity.getPetType());
            statement.setString(3, entity.getTitle());
            statement.setString(4, entity.getDescription());
            statement.setString(5, entity.getCoverPath());
            statement.setBoolean(6, entity.isFinished());
            if (entity.getFinishedAt() == null) {
                statement.setNull(7, Types.TIMESTAMP);
            } else {
                statement.setTimestamp(7, Timestamp.valueOf(entity.getFinishedAt()));
            }
            setNullableTimestamp(statement, 8, entity.getDueDate());
            statement.setString(9, entity.getRecurrence().name());
            setNullableInt(statement, 10, entity.getPetId());
            statement.setInt(11, entity.getId());
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException("Gagal mengubah perawatan", ex);
        }
    }

    @Override
    public List<PetCare> findBy(Predicate<PetCare> predicate) {
        return findAll().stream().filter(predicate).toList();
    }

    private static void setNullableTimestamp(PreparedStatement statement, int index, LocalDateTime value)
            throws SQLException {
        if (value == null) {
            statement.setNull(index, Types.TIMESTAMP);
        } else {
            statement.setTimestamp(index, Timestamp.valueOf(value));
        }
    }

    private static void setNullableInt(PreparedStatement statement, int index, Integer value)
            throws SQLException {
        if (value == null) {
            statement.setNull(index, Types.BIGINT);
        } else {
            statement.setInt(index, value);
        }
    }

    private static void closeQuietly(AutoCloseable closeable) {
        if (closeable == null) {
            return;
        }
        try {
            closeable.close();
        } catch (Exception ignored) {
            // best-effort close; primary SQLException already handled above
        }
    }

    private static PetCare mapRow(ResultSet rs) throws SQLException {
        Timestamp finishedAt = rs.getTimestamp("finished_at");
        Timestamp dueDate = rs.getTimestamp("due_date");
        int petIdValue = rs.getInt("pet_id");
        Integer petId = rs.wasNull() ? null : petIdValue;
        return new PetCare(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getString("pet_name"),
                rs.getString("pet_type"),
                rs.getString("title"),
                rs.getString("description"),
                rs.getString("cover_path"),
                rs.getBoolean("finished"),
                rs.getTimestamp("created_at").toLocalDateTime(),
                finishedAt == null ? null : finishedAt.toLocalDateTime(),
                dueDate == null ? null : dueDate.toLocalDateTime(),
                Recurrence.parse(rs.getString("recurrence")),
                petId
        );
    }
}
