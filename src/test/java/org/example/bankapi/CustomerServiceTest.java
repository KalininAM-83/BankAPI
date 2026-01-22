package org.example.bankapi;

import org.example.bankapi.model.entities.Customer;
import org.example.bankapi.services.CustomerService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
public class CustomerServiceTest {
    @Autowired
    private CustomerService customerService;

    @BeforeEach
    void setUp() {
    }

    @Test
    void testCreateCustomer() {
        Customer customer = customerService.createCustomer("Alex", "Dook", "a.dook@gmail.com", "SPB", "9090909090");
        Assertions.assertNotNull(customerService.getCustomer(customer.getId()), "Клиент должен быть создан");
    }

    @Test
    void updateCustomer() throws InterruptedException {
        Customer customer = customerService.createCustomer("Aex", "Dook", "a.dook@gmail.com", "SPB", "9090909090");
        customer.setEmail("alex.dook@mail.ru");
        Thread.sleep(2000);
        Customer updateCustomer =  customerService.updateCustomer(customer);
        Assertions.assertEquals("alex.dook@mail.ru", updateCustomer.getEmail());
        Assertions.assertTrue(updateCustomer.getUpdatedAt().isAfter(updateCustomer.getCreatedAt()));
    }
}
