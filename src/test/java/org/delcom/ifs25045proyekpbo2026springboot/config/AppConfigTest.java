package org.delcom.ifs25045proyekpbo2026springboot.config;

import org.delcom.ifs25045proyekpbo2026springboot.adapter.presenter.PetCarePresenter;
import org.delcom.ifs25045proyekpbo2026springboot.adapter.storage.FileStorage;
import org.delcom.ifs25045proyekpbo2026springboot.domain.repository.IPetCareAiService;
import org.delcom.ifs25045proyekpbo2026springboot.domain.repository.IPetCareRepository;
import org.delcom.ifs25045proyekpbo2026springboot.domain.repository.IPetRepository;
import org.delcom.ifs25045proyekpbo2026springboot.domain.repository.IUserRepository;
import org.delcom.ifs25045proyekpbo2026springboot.usecase.AuthUseCase;
import org.delcom.ifs25045proyekpbo2026springboot.usecase.PetCareAiUseCase;
import org.delcom.ifs25045proyekpbo2026springboot.usecase.PetCareUseCase;
import org.delcom.ifs25045proyekpbo2026springboot.usecase.PetUseCase;
import org.delcom.ifs25045proyekpbo2026springboot.usecase.UserUseCase;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;

import javax.sql.DataSource;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AppConfigTest {

    @TempDir
    Path tempDir;

    @Test
    void wiresBeans() throws Exception {
        AppConfig config = new AppConfig();
        DataSource dataSource = createDataSource();

        IUserRepository userRepository = config.userRepository(dataSource);
        IPetCareRepository petCareRepository = config.petCareRepository(dataSource);
        IPetRepository petRepository = config.petRepository(dataSource);
        PetUseCase petUseCase = config.petUseCase(petRepository, petCareRepository);
        PetCareUseCase petCareUseCase = config.petCareUseCase(petCareRepository, petRepository);
        AuthUseCase authUseCase = config.authUseCase(userRepository);
        UserUseCase userUseCase = config.userUseCase(userRepository);
        PetCarePresenter presenter = config.petCarePresenter();
        FileStorage fileStorage = config.fileStorage(tempDir.toString());
        IPetCareAiService aiService = config.petCareAiService("http://localhost:8080/v1", "test-key", "gpt-4o-mini");
        PetCareAiUseCase petCareAiUseCase = config.petCareAiUseCase(aiService, petCareRepository, petRepository);

        assertNotNull(userRepository);
        assertNotNull(petCareRepository);
        assertNotNull(petCareUseCase);
        assertNotNull(petRepository);
        assertNotNull(petUseCase);
        assertNotNull(authUseCase);
        assertNotNull(userUseCase);
        assertNotNull(presenter);
        assertNotNull(fileStorage);
        assertNotNull(aiService);
        assertNotNull(petCareAiUseCase);
        assertInstanceOf(IPetCareRepository.class, petCareRepository);

        config.seedRootAdmin(authUseCase, "admin", "admin")
                .run(new DefaultApplicationArguments());

        ResourceHandlerRegistry registry = mock(ResourceHandlerRegistry.class);
        var registration = mock(org.springframework.web.servlet.config.annotation.ResourceHandlerRegistration.class);
        when(registry.addResourceHandler(anyString())).thenReturn(registration);
        when(registration.addResourceLocations(anyString())).thenReturn(registration);
        config.uploadResourceConfigurer(fileStorage).addResourceHandlers(registry);
        verify(registry).addResourceHandler("/uploads/**");
        verify(registration).addResourceLocations(anyString());
    }

    private DataSource createDataSource() {
        JdbcDataSource dataSource = new JdbcDataSource();
        dataSource.setURL("jdbc:h2:mem:appconfig_" + System.nanoTime() + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE");
        dataSource.setUser("sa");
        dataSource.setPassword("");
        return dataSource;
    }
}
