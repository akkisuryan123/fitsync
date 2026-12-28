
package com.fitsync.organization.controller;

import com.fitsync.organization.dto.OrganizationRegistrationRequestDto;
import com.fitsync.organization.service.OrganizationRegistrationService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class OrganizationRegistrationController {

    private final OrganizationRegistrationService registrationService;

    public OrganizationRegistrationController(
            OrganizationRegistrationService registrationService) {

        this.registrationService = registrationService;
    }

    @PostMapping("/register-organization")
    public ResponseEntity<String> registerOrganization(
            @Valid @RequestBody
            OrganizationRegistrationRequestDto requestDto) {

        registrationService.registerOrganization(requestDto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Organization and owner registered successfully");
    }
}
