package ru.diasoft.library;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.ApplicationContext;
import ru.diasoft.library.service.TokenManager;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ViewerApplicationTest {

    @MockBean
    private TokenManager tokenManager;

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void contextLoads() {
        assertThat(applicationContext).isNotNull();
    }

    @Test
    void applicationStartsSuccessfully() {
        assertThat(applicationContext.getStartupDate()).isPositive();
    }
}