package tn.esprit.yassinejouini4IET;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import tn.esprit.yassinejouini4IET.Service.IClientService;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class jouiniyassine4IetApplicationTests {

    @Autowired
    private ApplicationContext context;

    @Test
    void contextLoads() {
        assertNotNull(context);
        assertNotNull(context.getBean(IClientService.class));
    }
}
