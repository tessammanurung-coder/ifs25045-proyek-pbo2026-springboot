package org.delcom.ifs25045proyekpbo2026springboot.adapter.repository;

import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Pet;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCare;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetSpecies;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetWeightLog;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Recurrence;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Role;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.User;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JdbcPetRepositoryTest {

    private JdbcDataSource dataSource;
    private JdbcPetRepository petRepository;
    private JdbcPetCareRepository petCareRepository;
    private int userId;
    private int otherUserId;

    @BeforeEach
    void setUp() {
        dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:jdbc_pet_" + System.nanoTime() + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE");
        dataSource.setUser("sa");
        dataSource.setPassword("");
        DataSource ds = dataSource;
        SchemaInitializer.initialize(ds);
        JdbcUserRepository users = new JdbcUserRepository(ds);
        userId = users.saveNew("andi", "hash", "Andi", Role.USER).getId();
        otherUserId = users.saveNew("budi", "hash", "Budi", Role.USER).getId();
        petRepository = new JdbcPetRepository(ds);
        petCareRepository = new JdbcPetCareRepository(ds);
    }

    @Test
    void savesFindsAndUpdatesPets() {
        LocalDate birth = LocalDate.of(2025, 5, 1);
        Pet saved = petRepository.save(userId, "Mochi", PetSpecies.CAT, "Persia", birth, "Ayam", "Klinik A");
        assertTrue(saved.getId() > 0);

        Pet loaded = petRepository.findById(saved.getId()).orElseThrow();
        assertEquals("Mochi", loaded.getName());
        assertEquals(PetSpecies.CAT, loaded.getSpecies());
        assertEquals("Persia", loaded.getBreed());
        assertEquals(birth, loaded.getBirthDate());
        assertEquals("Ayam", loaded.getAllergies());
        assertEquals("Klinik A", loaded.getEmergencyVetContact());
        assertNull(loaded.getPhotoPath());
        assertTrue(loaded.getCreatedAt() != null);

        Pet noBirth = petRepository.save(userId, null, null, null, null, null, null);
        assertEquals("", petRepository.findById(noBirth.getId()).orElseThrow().getName());
        assertEquals(PetSpecies.OTHER, petRepository.findById(noBirth.getId()).orElseThrow().getSpecies());
        assertNull(petRepository.findById(noBirth.getId()).orElseThrow().getBirthDate());

        petRepository.save(otherUserId, "Punya Budi", PetSpecies.DOG, "", null, "", "");
        assertEquals(2, petRepository.findByUserId(userId).size());
        assertEquals(3, petRepository.findAll().size());
        assertEquals(1, petRepository.findBy(pet -> pet.getName().equals("")).size());
        assertTrue(petRepository.findById(9999).isEmpty());

        loaded.changeName("Mochi Baru");
        loaded.changeSpecies(PetSpecies.DOG);
        loaded.changeBirthDate(null);
        loaded.changePhotoPath("anabul/m.png");
        petRepository.update(loaded);
        Pet updated = petRepository.findById(saved.getId()).orElseThrow();
        assertEquals("Mochi Baru", updated.getName());
        assertEquals(PetSpecies.DOG, updated.getSpecies());
        assertNull(updated.getBirthDate());
        assertEquals("anabul/m.png", updated.getPhotoPath());
    }

    @Test
    void includesDatabaseReasonWhenSavingPetFailsWithoutPhoto() throws Exception {
        try (var connection = dataSource.getConnection(); var statement = connection.createStatement()) {
            statement.execute("ALTER TABLE pets ADD CONSTRAINT reject_pet_name CHECK (name <> 'Ditolak')");
        }

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> petRepository.save(userId, "Ditolak", PetSpecies.CAT, "", null, "", ""));

        assertTrue(error.getMessage().contains(error.getCause().getMessage()));
        assertTrue(error.getMessage().contains("SQLState"));
    }

    @Test
    void migratesLegacyPetProfileColumns() throws Exception {
        JdbcDataSource legacy = new JdbcDataSource();
        legacy.setURL("jdbc:h2:mem:legacy_pet_" + System.nanoTime()
                + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE");
        legacy.setUser("sa");
        legacy.setPassword("");

        try (var connection = legacy.getConnection(); var statement = connection.createStatement()) {
            statement.execute("""
                    CREATE TABLE pets (
                        id INTEGER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
                        user_id INTEGER NOT NULL,
                        name VARCHAR(200) NOT NULL,
                        species VARCHAR(20) NOT NULL,
                        breed VARCHAR(200) NOT NULL DEFAULT '',
                        birth_date DATE,
                        gender VARCHAR(20) NOT NULL,
                        photo_path VARCHAR(500),
                        created_at TIMESTAMP NOT NULL
                    )
                    """);
            statement.execute("""
                    INSERT INTO pets (user_id, name, species, breed, birth_date, gender, photo_path, created_at)
                    VALUES (1, 'Mimi', 'CAT', '', NULL, 'female', NULL, CURRENT_TIMESTAMP)
                    """);
        }

        SchemaInitializer.initialize(legacy);
        SchemaInitializer.initialize(legacy);

        JdbcPetRepository legacyRepository = new JdbcPetRepository(legacy);
        Pet addedWithoutGender = legacyRepository.save(1, "Lili", PetSpecies.CAT, "", null, "", "");
        assertTrue(addedWithoutGender.getId() > 0);
        Pet migrated = legacyRepository.findById(1).orElseThrow();
        assertEquals("", migrated.getAllergies());
        assertEquals("", migrated.getEmergencyVetContact());

        migrated.changeAllergies("Ayam");
        migrated.changeEmergencyVetContact("Klinik A");
        legacyRepository.update(migrated);
        Pet updated = legacyRepository.findById(1).orElseThrow();
        assertEquals("Ayam", updated.getAllergies());
        assertEquals("Klinik A", updated.getEmergencyVetContact());
    }

    @Test
    void saveEntityKeepsPhotoPath() {
        Pet viaEntity = petRepository.save(new Pet(0, userId, "Foto", PetSpecies.RABBIT, "", null, "", "",
                "anabul/f.png", LocalDateTime.now()));
        assertEquals("anabul/f.png", petRepository.findById(viaEntity.getId()).orElseThrow().getPhotoPath());
        Pet noPhoto = petRepository.save(new Pet(0, userId, "Tanpa", PetSpecies.RABBIT, "", null));
        assertNull(petRepository.findById(noPhoto.getId()).orElseThrow().getPhotoPath());
    }

    @Test
    void weightLogsAreSavedOrderedAndDeleted() {
        Pet pet = petRepository.save(userId, "Mochi", PetSpecies.CAT, "", null, "", "");
        PetWeightLog older = petRepository.saveWeightLog(pet.getId(), 3.0, LocalDate.of(2026, 11, 1), null);
        PetWeightLog newer = petRepository.saveWeightLog(pet.getId(), 3.4, LocalDate.of(2026, 12, 1), "kontrol");

        List<PetWeightLog> logs = petRepository.findWeightLogsByPetId(pet.getId());
        assertEquals(2, logs.size());
        assertEquals(newer.getId(), logs.get(0).getId());
        assertEquals(3.4, logs.get(0).getWeightKg().doubleValue());
        assertEquals("kontrol", logs.get(0).getNotes());
        assertEquals("", logs.get(1).getNotes());

        assertTrue(petRepository.deleteWeightLog(older.getId()));
        assertFalse(petRepository.deleteWeightLog(older.getId()));
        petRepository.deleteWeightLogsByPetId(pet.getId());
        assertTrue(petRepository.findWeightLogsByPetId(pet.getId()).isEmpty());
    }

    @Test
    void deletingPetCascadesWeightLogs() {
        Pet pet = petRepository.save(userId, "Mochi", PetSpecies.CAT, "", null, "", "");
        petRepository.saveWeightLog(pet.getId(), 3.0, LocalDate.now(), "");
        assertTrue(petRepository.deleteById(pet.getId()));
        assertFalse(petRepository.deleteById(pet.getId()));
        assertTrue(petRepository.findWeightLogsByPetId(pet.getId()).isEmpty());
    }

    @Test
    void petCareStoresAndUpdatesPetId() {
        Pet pet = petRepository.save(userId, "Mochi", PetSpecies.CAT, "", null, "", "");
        PetCare linked = petCareRepository.save(userId, pet.getId(), "Mochi", "K", "Terkait", "", null, Recurrence.NONE);
        PetCare legacy = petCareRepository.save(userId, "Rex", "A", "Lama", "");

        assertEquals(pet.getId(), petCareRepository.findById(linked.getId()).orElseThrow().getPetId());
        assertNull(petCareRepository.findById(legacy.getId()).orElseThrow().getPetId());

        legacy.changePetId(pet.getId());
        petCareRepository.update(legacy);
        assertEquals(pet.getId(), petCareRepository.findById(legacy.getId()).orElseThrow().getPetId());
        linked.changePetId(null);
        petCareRepository.update(linked);
        assertNull(petCareRepository.findById(linked.getId()).orElseThrow().getPetId());

        PetCare viaEntity = petCareRepository.save(new PetCare(0, userId, "Mochi", "K", "Entity", "", null, false,
                LocalDateTime.now(), null, null, Recurrence.NONE, pet.getId()));
        assertEquals(pet.getId(), petCareRepository.findById(viaEntity.getId()).orElseThrow().getPetId());
    }
}
