package com.fitsync.organization.controller;

import com.fitsync.organization.dto.OrganizationRequestDto;
import com.fitsync.organization.dto.OrganizationResponseDto;
import com.fitsync.organization.service.OrganizationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/organizations")
public class OrganizationController {

    private final OrganizationService organizationService;

    public OrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    @PostMapping
    public ResponseEntity<OrganizationResponseDto> createOrganization(
            @Valid @RequestBody OrganizationRequestDto requestDto) {

        OrganizationResponseDto response =
                organizationService.createOrganization(requestDto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

}