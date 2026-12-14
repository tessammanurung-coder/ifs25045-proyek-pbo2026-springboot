package org.delcom.ifs25045proyekpbo2026springboot;

import org.delcom.ifs25045proyekpbo2026springboot.adapter.presenter.PetCarePresenter;
import org.delcom.ifs25045proyekpbo2026springboot.domain.repository.IPetCareRepository;
import org.delcom.ifs25045proyekpbo2026springboot.domain.repository.IUserRepository;
import org.delcom.ifs25045proyekpbo2026springboot.usecase.AuthUseCase;
import org.delcom.ifs25045proyekpbo2026springboot.usecase.PetCareUseCase;
import org.delcom.ifs25045proyekpbo2026springboot.usecase.UserUseCase;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;

@SpringBootTest
@ActiveProfiles("test")
class AppTest {

    @Autowired
    private IPetCareRepository petCareRepository;

    @Autowired
    private IUserRepository userRepository;

    @Autowired
    private PetCareUseCase petCareUseCase;

    @Autowired
    private AuthUseCase authUseCase;

    @Autowired
    private UserUseCase userUseCase;

    @Autowired
    private PetCarePresenter petCarePresenter;

    @Test
    void contextLoadsAndWiresCleanArchitectureBeans() {
        assertNotNull(petCareRepository);
        assertNotNull(userRepository);
        assertNotNull(petCareUseCase);
        assertNotNull(authUseCase);
        assertNotNull(userUseCase);
        assertNotNull(petCarePresenter);
    }

    @Test
    void mainDelegatesToSpringApplicationRun() throws Exception {
        ConfigurableApplicationContext context = mock(ConfigurableApplicationContext.class);
        try (MockedStatic<SpringApplication> mocked = mockStatic(SpringApplication.class)) {
            mocked.when(() -> SpringApplication.run(
                    eq(App.class),
                    any(String[].class)
            )).thenReturn(context);

            App.main(new String[]{"--server.port=0"});

            mocked.verify(() -> SpringApplication.run(
                    eq(App.class),
                    any(String[].class)
            ));
        }
    }
}
