package org.delcom.ifs25045proyekpbo2026springboot.adapter.repository;

import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Recurrence;
import java.time.LocalDateTime;
import java.sql.Statement;
import java.sql.Connection;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.PetCare;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.Role;
import org.delcom.ifs25045proyekpbo2026springboot.domain.entity.User;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JdbcRepositoryTest {

    private JdbcUserRepository userRepository;
    private JdbcPetCareRepository petCareRepository;

    @BeforeEach
    void setUp() {
        DataSource dataSource = createDataSource();
        SchemaInitializer.initialize(dataSource);
        userRepository = new JdbcUserRepository(dataSource);
        petCareRepository = new JdbcPetCareRepository(dataSource);
    }

    private DataSource createDataSource() {
        JdbcDataSource dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:jdbc_repo_" + System.nanoTime() + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE");
        dataSource.setUser("sa");
        dataSource.setPassword("");
        return dataSource;
    }

    @Test
    void userCrudAndFinders() {
        User saved = userRepository.saveNew("andi", "hash", "Andi", Role.USER);
        assertTrue(saved.getId() > 0);

        assertTrue(userRepository.findByUsername("ANDI").isPresent());
        assertEquals(1, userRepository.findAll().size());
        assertTrue(userRepository.findById(saved.getId()).isPresent());
        assertEquals(1, userRepository.findBy(user -> user.getUsername().equals("andi")).size());

        saved.changeFullName("Andi Baru");
        saved.changePhotoPath("profiles/a.png");
        userRepository.update(saved);
        assertEquals("Andi Baru", userRepository.findById(saved.getId()).orElseThrow().getFullName());

        User viaSave = userRepository.save(new User(0, "budi", "h", "Budi", Role.USER, null));
        assertTrue(viaSave.getId() > 0);

        assertTrue(userRepository.deleteById(viaSave.getId()));
        assertFalse(userRepository.deleteById(viaSave.getId()));
        assertTrue(userRepository.findByUsername("tidakada").isEmpty());
        assertTrue(userRepository.findById(999).isEmpty());
    }

    @Test
    void petCareCrudAndFinders() {
        User owner = userRepository.saveNew("owner", "hash", "Owner", Role.USER);
        PetCare created = petCareRepository.save(owner.getId(), "Mimi", "Kucing Persia", "Vaksin", "Deskripsi");
        assertEquals("Deskripsi", created.getDescription());
        assertEquals("Mimi", created.getPetName());
        assertEquals("Kucing Persia", created.getPetType());

        PetCare nullFields = petCareRepository.save(owner.getId(), null, null, "NullFields", null);
        assertEquals("", nullFields.getDescription());
        assertEquals("", nullFields.getPetName());
        assertEquals("", nullFields.getPetType());

        PetCare viaEntity = petCareRepository.save(new PetCare(0, owner.getId(), "Rex", "Anjing", "Lain", "D"));
        assertTrue(viaEntity.getId() > 0);
        assertEquals("Rex", petCareRepository.findById(viaEntity.getId()).orElseThrow().getPetName());

        assertEquals(3, petCareRepository.findAll().size());
        assertEquals(3, petCareRepository.findByUserId(owner.getId()).size());
        assertTrue(petCareRepository.findById(created.getId()).isPresent());
        assertTrue(petCareRepository.findById(999).isEmpty());
        assertEquals(1, petCareRepository.findBy(petCare -> petCare.getTitle().equals("Vaksin")).size());

        created.changePetName("Momo");
        created.changePetType("Kelinci");
        created.changeTitle("Judul Baru");
        created.changeDescription("Desc");
        created.changeCoverPath("pets/x.png");
        created.changeFinished(true);
        petCareRepository.update(created);
        PetCare updated = petCareRepository.findById(created.getId()).orElseThrow();
        assertEquals("Momo", updated.getPetName());
        assertEquals("Kelinci", updated.getPetType());
        assertEquals("Judul Baru", updated.getTitle());
        assertEquals("pets/x.png", updated.getCoverPath());
        assertTrue(updated.isFinished());
        assertTrue(updated.getFinishedAt() != null);

        updated.changeFinished(false);
        petCareRepository.update(updated);
        assertFalse(petCareRepository.findById(created.getId()).orElseThrow().isFinished());

        assertTrue(petCareRepository.deleteById(created.getId()));
        assertFalse(petCareRepository.deleteById(created.getId()));
        List<PetCare> remaining = petCareRepository.findByUserId(owner.getId());
        assertEquals(2, remaining.size());
    }

    @Test
    void petCarePersistsDueDateAndRecurrence() {
        User owner = userRepository.saveNew("owner2", "hash", "Owner", Role.USER);
        LocalDateTime due = LocalDateTime.of(2026, 12, 20, 9, 30);

        PetCare created = petCareRepository.save(owner.getId(), "Mimi", "Kucing", "Vaksin", "D", due, Recurrence.WEEKLY);
        assertEquals(due, created.getDueDate());
        assertEquals(Recurrence.WEEKLY, created.getRecurrence());

        PetCare loaded = petCareRepository.findById(created.getId()).orElseThrow();
        assertEquals(due, loaded.getDueDate());
        assertEquals(Recurrence.WEEKLY, loaded.getRecurrence());

        PetCare legacy = petCareRepository.save(owner.getId(), "Rex", "Anjing", "Tanpa jadwal", "");
        PetCare legacyLoaded = petCareRepository.findById(legacy.getId()).orElseThrow();
        assertEquals(null, legacyLoaded.getDueDate());
        assertEquals(Recurrence.NONE, legacyLoaded.getRecurrence());

        PetCare nullRecurrence = petCareRepository.save(owner.getId(), "Rex", "Anjing", "Null", "", null, null);
        assertEquals(Recurrence.NONE, nullRecurrence.getRecurrence());

        loaded.changeDueDate(due.plusDays(3));
        loaded.changeRecurrence(Recurrence.MONTHLY);
        petCareRepository.update(loaded);
        PetCare updated = petCareRepository.findByUserId(owner.getId()).stream()
                .filter(petCare -> petCare.getId() == created.getId()).findFirst().orElseThrow();
        assertEquals(due.plusDays(3), updated.getDueDate());
        assertEquals(Recurrence.MONTHLY, updated.getRecurrence());

        updated.changeDueDate(null);
        petCareRepository.update(updated);
        assertEquals(null, petCareRepository.findById(created.getId()).orElseThrow().getDueDate());

        PetCare viaEntity = petCareRepository.save(
                new PetCare(0, owner.getId(), "Z", "Z", "Via entity", "", null, false,
                        LocalDateTime.now(), null, due, Recurrence.DAILY));
        PetCare viaEntityLoaded = petCareRepository.findById(viaEntity.getId()).orElseThrow();
        assertEquals(due, viaEntityLoaded.getDueDate());
        assertEquals(Recurrence.DAILY, viaEntityLoaded.getRecurrence());
    }

    @Test
    void schemaMigrationAddsColumnsToExistingDatabaseAndIsIdempotent() throws Exception {
        DataSource legacy = createDataSource();
        try (Connection connection = legacy.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("""
                    CREATE TABLE pet_cares (
                        id INTEGER GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
                        user_id INTEGER NOT NULL,
                        pet_name VARCHAR(200) NOT NULL,
                        pet_type VARCHAR(100) NOT NULL DEFAULT '',
                        title VARCHAR(500) NOT NULL,
                        description TEXT,
                        cover_path VARCHAR(500),
                        finished BOOLEAN NOT NULL DEFAULT FALSE,
                        created_at TIMESTAMP NOT NULL,
                        finished_at TIMESTAMP
                    )
                    """);
            statement.execute("INSERT INTO pet_cares (user_id, pet_name, title, created_at) "
                    + "VALUES (1, 'Lama', 'Data lama', CURRENT_TIMESTAMP)");
        }

        SchemaInitializer.initialize(legacy);
        SchemaInitializer.initialize(legacy);

        JdbcPetCareRepository repository = new JdbcPetCareRepository(legacy);
        PetCare old = repository.findAll().get(0);
        assertEquals("Data lama", old.getTitle());
        assertEquals(null, old.getDueDate());
        assertEquals(Recurrence.NONE, old.getRecurrence());

        PetCare fresh = repository.save(1, "Baru", "K", "Dengan jadwal",
                "", LocalDateTime.of(2026, 12, 20, 9, 0), Recurrence.DAILY);
        assertEquals(Recurrence.DAILY, repository.findById(fresh.getId()).orElseThrow().getRecurrence());
    }
}
