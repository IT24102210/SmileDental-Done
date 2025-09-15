package com.dental.service;

import com.dental.entity.Role;
import com.dental.entity.User;
import com.dental.repository.RoleRepository;
import com.dental.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
public class DataInitializationService implements CommandLineRunner {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Initialize Roles
        createRoleIfNotFound(Role.RoleName.ROLE_ADMIN);
        createRoleIfNotFound(Role.RoleName.ROLE_PATIENT);
        createRoleIfNotFound(Role.RoleName.ROLE_DENTIST);
        createRoleIfNotFound(Role.RoleName.ROLE_RECEPTIONIST);
        createRoleIfNotFound(Role.RoleName.ROLE_INVENTORY_MANAGER);
        createRoleIfNotFound(Role.RoleName.ROLE_BILLING_ASSISTANT);

        // Initialize Users
        createUserIfNotFound("admin@test.com", "admin", "ROLE_ADMIN");
        createUserIfNotFound("patient@test.com", "patient", "ROLE_PATIENT");
        createUserIfNotFound("dentist@test.com", "dentist", "ROLE_DENTIST");
        createUserIfNotFound("receptionist@test.com", "receptionist", "ROLE_RECEPTIONIST");
        createUserIfNotFound("inventory@test.com", "inventory", "ROLE_INVENTORY_MANAGER");
        createUserIfNotFound("billing@test.com", "billing", "ROLE_BILLING_ASSISTANT");
    }

    private void createRoleIfNotFound(Role.RoleName roleName) {
        if (roleRepository.findByName(roleName).isEmpty()) {
            roleRepository.save(new Role(roleName));
        }
    }

    private void createUserIfNotFound(String email, String username, String roleNameStr) {
        if (userRepository.findByUsername(username).isEmpty()) {
            User user = new User();
            user.setUsername(username);
            user.setEmail(email);
            user.setPassword(passwordEncoder.encode("password")); // Default password for all is "password"
            user.setFirstName(username);
            user.setLastName("User");
            user.setPhone("1234567890");
            user.setIsActive(true);

            Role.RoleName roleName = Role.RoleName.valueOf(roleNameStr);
            Role userRole = roleRepository.findByName(roleName)
                    .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
            Set<Role> roles = new HashSet<>();
            roles.add(userRole);
            user.setRoles(roles);

            userRepository.save(user);
        }
    }
}
