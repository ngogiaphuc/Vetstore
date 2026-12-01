package com.vetstore.seeder;

import com.vetstore.constant.Roles;
import com.vetstore.entity.Role;
import com.vetstore.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RoleSeeder {

    private final RoleRepository roleRepository;

    public void seed() {
        createIfNotExists(Roles.USER);
        createIfNotExists(Roles.CUSTOMER);
        createIfNotExists(Roles.VET);
        createIfNotExists(Roles.OWNER);
        createIfNotExists(Roles.ADMIN);
    }

    private void createIfNotExists(String roleName) {
        if (roleRepository.findByName(roleName).isPresent()) {
            return;
        }

        Role role = new Role();
        role.setName(roleName);

        roleRepository.save(role);
    }
}

