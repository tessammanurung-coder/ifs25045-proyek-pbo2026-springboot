package org.delcom.ifs25045proyekpbo2026springboot.config;

import org.delcom.ifs25045proyekpbo2026springboot.adapter.ai.OpenAiPetCareService;
import org.delcom.ifs25045proyekpbo2026springboot.adapter.presenter.PetCarePresenter;
import org.delcom.ifs25045proyekpbo2026springboot.adapter.repository.JdbcPetCareRepository;
import org.delcom.ifs25045proyekpbo2026springboot.adapter.repository.JdbcPetRepository;
import org.delcom.ifs25045proyekpbo2026springboot.adapter.repository.JdbcUserRepository;
import org.delcom.ifs25045proyekpbo2026springboot.adapter.repository.SchemaInitializer;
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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.sql.DataSource;

/**
 * Composition root Spring: merakit dependency antar-layer.
 */
@Configuration
public class AppConfig {

    @Bean
    public IUserRepository userRepository(DataSource dataSource) {
        SchemaInitializer.initialize(dataSource);
        return new JdbcUserRepository(dataSource);
    }

    @Bean
    public IPetCareRepository petCareRepository(DataSource dataSource) {
        return new JdbcPetCareRepository(dataSource);
    }

    @Bean
    public IPetRepository petRepository(DataSource dataSource) {
        return new JdbcPetRepository(dataSource);
    }

    @Bean
    public PetCareUseCase petCareUseCase(IPetCareRepository petCareRepository, IPetRepository petRepository) {
        return new PetCareUseCase(petCareRepository, petRepository);
    }

    @Bean
    public PetUseCase petUseCase(IPetRepository petRepository, IPetCareRepository petCareRepository) {
        return new PetUseCase(petRepository, petCareRepository);
    }

    @Bean
    public IPetCareAiService petCareAiService(
            @Value("${OPENAI_ENDPOINT:https://delcom.org/api/v1}") String endpoint,
            @Value("${OPENAI_KEY:key}") String key,
            @Value("${OPENAI_MODEL:nama-model}") String model
    ) {
        return new OpenAiPetCareService(endpoint, key, model);
    }

    @Bean
    public PetCareAiUseCase petCareAiUseCase(
            IPetCareAiService petCareAiService,
            IPetCareRepository petCareRepository,
            IPetRepository petRepository
    ) {
        return new PetCareAiUseCase(petCareAiService, petCareRepository, petRepository);
    }

    @Bean
    public AuthUseCase authUseCase(IUserRepository userRepository) {
        return new AuthUseCase(userRepository);
    }

    @Bean
    public UserUseCase userUseCase(IUserRepository userRepository) {
        return new UserUseCase(userRepository);
    }

    @Bean
    public PetCarePresenter petCarePresenter() {
        return new PetCarePresenter();
    }

    @Bean
    public FileStorage fileStorage(@Value("${app.upload-dir:uploads}") String uploadDir) {
        return new FileStorage(uploadDir);
    }

    @Bean
    public ApplicationRunner seedRootAdmin(
            AuthUseCase authUseCase,
            @Value("${app.root-username:admin}") String rootUsername,
            @Value("${app.root-password:admin}") String rootPassword
    ) {
        return args -> authUseCase.ensureRootAdmin(rootUsername, rootPassword);
    }

    @Bean
    public WebMvcConfigurer uploadResourceConfigurer(FileStorage fileStorage) {
        return new WebMvcConfigurer() {
            @Override
            public void addResourceHandlers(ResourceHandlerRegistry registry) {
                String location = fileStorage.root().toUri().toString();
                if (!location.endsWith("/")) {
                    location = location + "/";
                }
                registry.addResourceHandler("/uploads/**").addResourceLocations(location);
            }
        };
    }
}
