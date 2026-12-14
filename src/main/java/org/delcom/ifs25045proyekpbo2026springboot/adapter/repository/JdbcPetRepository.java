package org.delcom.ifs25045proyekpbo2026springboot.adapter.repository;

import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Pet;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetSpecies;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetWeightLog;
import org.delcom.ifs25045proyekpbo2026springboot.domain.repository.IPetRepository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Repository profil hewan dan log berat badan berbasis JDBC (PostgreSQL).
 */
public class JdbcPetRepository implements IPetRepository {

    private static final String PET_COLUMNS =
            "id, user_id, name, species, breed, birth_date, allergies, emergency_vet_contact, photo_path, created_at";

    private final DataSource dataSource;

    public JdbcPetRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public List<Pet> findAll() {
        String sql = "SELECT " + PET_COLUMNS + " FROM pets ORDER BY name, id";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            List<Pet> pets = new ArrayList<>();
            while (rs.next()) {
                pets.add(mapPet(rs));
            }
            return pets;
        } catch (SQLException ex) {
            throw new IllegalStateException("Gagal membaca daftar hewan", ex);
        }
    }

    @Override
    public List<Pet> findByUserId(int userId) {
        String sql = "SELECT " + PET_COLUMNS + " FROM pets WHERE user_id = ? ORDER BY name, id";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet rs = statement.executeQuery()) {
                List<Pet> pets = new ArrayList<>();
                while (rs.next()) {
                    pets.add(mapPet(rs));
                }
                return pets;
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Gagal membaca hewan pengguna", ex);
        }
    }

    @Override
    public Optional<Pet> findById(Integer id) {
        String sql = "SELECT " + PET_COLUMNS + " FROM pets WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? Optional.of(mapPet(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Gagal membaca hewan", ex);
        }
    }

    @Override
    public Pet save(Pet entity) {
        Pet saved = save(entity.getUserId(), entity.getName(), entity.getSpecies(), entity.getBreed(),
                entity.getBirthDate(), entity.getAllergies(), entity.getEmergencyVetContact());
        if (entity.getPhotoPath() != null) {
            saved.changePhotoPath(entity.getPhotoPath());
            update(saved);
        }
        return saved;
    }

    @Override
    public Pet save(int userId, String name, PetSpecies species, String breed, LocalDate birthDate,
                    String allergies, String emergencyVetContact) {
        String sql = """
                INSERT INTO pets (user_id, name, species, breed, birth_date, allergies,
                                  emergency_vet_contact, photo_path, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, NULL, ?)
                """;
        PetSpecies safeSpecies = species == null ? PetSpecies.OTHER : species;
        LocalDateTime createdAt = LocalDateTime.now();
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, userId);
            statement.setString(2, name == null ? "" : name);
            statement.setString(3, safeSpecies.name());
            statement.setString(4, breed == null ? "" : breed);
            setNullableDate(statement, 5, birthDate);
            statement.setString(6, allergies == null ? "" : allergies);
            statement.setString(7, emergencyVetContact == null ? "" : emergencyVetContact);
            statement.setTimestamp(8, Timestamp.valueOf(createdAt));
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new IllegalStateException("Gagal mendapatkan ID hewan baru");
                }
                return new Pet(keys.getInt(1), userId, name, safeSpecies, breed, birthDate,
                        allergies, emergencyVetContact, null, createdAt);
            }
        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "Gagal menyimpan hewan (SQLState " + ex.getSQLState() + "): " + ex.getMessage(), ex);
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM pets WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new IllegalStateException("Gagal menghapus hewan", ex);
        }
    }

    @Override
    public void update(Pet entity) {
        String sql = """
                UPDATE pets
                SET name = ?, species = ?, breed = ?, birth_date = ?, allergies = ?,
                    emergency_vet_contact = ?, photo_path = ?
                WHERE id = ?
                """;
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, entity.getName());
            statement.setString(2, entity.getSpecies().name());
            statement.setString(3, entity.getBreed());
            setNullableDate(statement, 4, entity.getBirthDate());
            statement.setString(5, entity.getAllergies());
            statement.setString(6, entity.getEmergencyVetContact());
            statement.setString(7, entity.getPhotoPath());
            statement.setInt(8, entity.getId());
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException("Gagal mengubah hewan", ex);
        }
    }

    @Override
    public List<Pet> findBy(Predicate<Pet> predicate) {
        return findAll().stream().filter(predicate).toList();
    }

    @Override
    public PetWeightLog saveWeightLog(int petId, Double weightKg, LocalDate recordedAt, String notes) {
        String sql = "INSERT INTO pet_weight_logs (pet_id, weight_kg, recorded_at, notes) VALUES (?, ?, ?, ?)";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, petId);
            statement.setDouble(2, weightKg);
            statement.setDate(3, Date.valueOf(recordedAt));
            statement.setString(4, notes == null ? "" : notes);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new IllegalStateException("Gagal mendapatkan ID catatan berat badan baru");
                }
                return new PetWeightLog(keys.getInt(1), petId, weightKg, recordedAt, notes);
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Gagal menyimpan catatan berat badan", ex);
        }
    }

    @Override
    public List<PetWeightLog> findWeightLogsByPetId(int petId) {
        String sql = "SELECT id, pet_id, weight_kg, recorded_at, notes FROM pet_weight_logs "
                + "WHERE pet_id = ? ORDER BY recorded_at DESC, id DESC";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, petId);
            try (ResultSet rs = statement.executeQuery()) {
                List<PetWeightLog> logs = new ArrayList<>();
                while (rs.next()) {
                    logs.add(new PetWeightLog(
                            rs.getInt("id"),
                            rs.getInt("pet_id"),
                            rs.getDouble("weight_kg"),
                            rs.getDate("recorded_at").toLocalDate(),
                            rs.getString("notes")));
                }
                return logs;
            }
        } catch (SQLException ex) {
            throw new IllegalStateException("Gagal membaca catatan berat badan", ex);
        }
    }

    @Override
    public boolean deleteWeightLog(int logId) {
        String sql = "DELETE FROM pet_weight_logs WHERE id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, logId);
            return statement.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new IllegalStateException("Gagal menghapus catatan berat badan", ex);
        }
    }

    @Override
    public void deleteWeightLogsByPetId(int petId) {
        String sql = "DELETE FROM pet_weight_logs WHERE pet_id = ?";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, petId);
            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException("Gagal menghapus catatan berat badan hewan", ex);
        }
    }

    private static void setNullableDate(PreparedStatement statement, int index, LocalDate value)
            throws SQLException {
        if (value == null) {
            statement.setNull(index, Types.DATE);
        } else {
            statement.setDate(index, Date.valueOf(value));
        }
    }

    private static Pet mapPet(ResultSet rs) throws SQLException {
        Date birthDate = rs.getDate("birth_date");
        return new Pet(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getString("name"),
                PetSpecies.parse(rs.getString("species")),
                rs.getString("breed"),
                birthDate == null ? null : birthDate.toLocalDate(),
                rs.getString("allergies"),
                rs.getString("emergency_vet_contact"),
                rs.getString("photo_path"),
                rs.getTimestamp("created_at").toLocalDateTime());
    }
}
