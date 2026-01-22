package org.example.bankapi;

import org.example.bankapi.model.entities.Manager;
import org.example.bankapi.services.ManagerService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
public class ManagerServiceTest {
    @Autowired
    protected ManagerService managerService;

    @BeforeEach
    void setUp(){
    }

    @Test
    void testCreateManager(){
        Manager manager = managerService.createManager("Chack", "Meen", "c.meen@gmail.com", "001122");
        Assertions.assertNotNull(managerService.getManager(manager.getId()), "Менеджер должен быть создан");
        Assertions.assertEquals("Chack", managerService.getManager(manager.getId()).getName());
        Assertions.assertEquals("Meen", managerService.getManager(manager.getId()).getLastname());
    }

    @Test
    void testUpdateManager() throws InterruptedException {
        Manager manager = managerService.createManager("Chack", "Meen", "c.meen@gmail.com", "001122");
        manager.setEmail("chack.meen@gmail.com");
        Thread.sleep(2000);
        Manager updateManager = managerService.updateManager(manager);
        Assertions.assertEquals("chack.meen@gmail.com", updateManager.getEmail());
        Assertions.assertTrue(updateManager.getUpdatedAt().isAfter(updateManager.getCreatedAt()));
    }
}
