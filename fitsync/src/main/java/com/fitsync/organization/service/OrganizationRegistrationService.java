
package com.fitsync.organization.service;

import com.fitsync.common.enums.OrganizationRole;
import com.fitsync.organization.dto.OrganizationRegistrationRequestDto;
import com.fitsync.organization.entity.Organization;
import com.fitsync.organization.entity.OrganizationUser;
import com.fitsync.organization.entity.User;
import com.fitsync.organization.repository.OrganizationRepository;
import com.fitsync.organization.repository.OrganizationUserRepository;


import com.fitsync.organization.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrganizationRegistrationService {

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final OrganizationUserRepository organizationUserRepository;
    private final PasswordEncoder passwordEncoder;

    public OrganizationRegistrationService(
            UserRepository userRepository,
            OrganizationRepository organizationRepository,
            OrganizationUserRepository organizationUserRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.organizationUserRepository = organizationUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void registerOrganization(
            OrganizationRegistrationRequestDto requestDto) {

        String email = requestDto.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "Email is already registered"
            );
        }

        String username = requestDto.getUsername();

        if (username != null && !username.isBlank()) {
            username = username.trim();

            if (userRepository.existsByUsername(username)) {
                throw new IllegalArgumentException(
                        "Username is already taken"
                );
            }
        } else {
            username = null;
        }

        // 1. Create User
        User user = new User();

        user.setFullName(requestDto.getFullName().trim());
        user.setEmail(email);
        user.setUsername(username);
        user.setPassword(
                passwordEncoder.encode(requestDto.getPassword())
        );
        user.setPhone(requestDto.getPhone());

        User savedUser = userRepository.save(user);

        // 2. Create Organization
        String organizationName =
                requestDto.getOrganizationName().trim();

        String slug = organizationName
                .toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");

        if (slug.isBlank()) {
            throw new IllegalArgumentException(
                    "Invalid organization name"
            );
        }

        String uniqueSlug = slug;
        int counter = 1;

        while (organizationRepository.existsBySlug(uniqueSlug)) {
            uniqueSlug = slug + "-" + counter++;
        }

        Organization organization = new Organization();
        organization.setOrganizationName(organizationName);
        organization.setSlug(uniqueSlug);

        Organization savedOrganization =
                organizationRepository.save(organization);

        // 3. Assign OWNER membership
        OrganizationUser organizationUser = new OrganizationUser();

        organizationUser.setUser(savedUser);
        organizationUser.setOrganization(savedOrganization);
        organizationUser.setRole(OrganizationRole.OWNER);

        organizationUserRepository.save(organizationUser);
    }
}
