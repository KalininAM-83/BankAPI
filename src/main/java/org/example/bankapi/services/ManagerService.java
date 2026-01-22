package org.example.bankapi.services;

import org.example.bankapi.model.entities.Manager;
import org.example.bankapi.model.enums.ManagerStatus;
import org.example.bankapi.repository.ManagerRepository;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ManagerService {
    //public Map<UUID, Manager> managerRepository = new HashMap<>();

    private final ManagerRepository managerRepository;

    public ManagerService(ManagerRepository managerRepository) {
        this.managerRepository = managerRepository;
    }

    public Manager createManager(String name, String lastname, String email, String password) {
        Manager manager = new Manager();
        manager.setId(UUID.randomUUID());
        manager.setName(name);
        manager.setLastname(lastname);
        manager.setEmail(email);
        manager.setPassword(password);
        manager.setCreatedAt(OffsetDateTime.now());
        manager.setUpdatedAt(OffsetDateTime.now());
        manager.setStatus(ManagerStatus.ACTIVE);
        managerRepository.save(manager);
        return manager;
    }

    public Manager updateManager(Manager manager){
        manager.setUpdatedAt(OffsetDateTime.now());
        managerRepository.save(manager);
        return manager;
    }

    public Manager getManager(UUID managerId){
        return managerRepository.findById(managerId).orElse(null);
    }

    public List<Manager> getAll(){
        return managerRepository.findAll();
    }
}
