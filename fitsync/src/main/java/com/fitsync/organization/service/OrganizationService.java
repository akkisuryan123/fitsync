package com.fitsync.organization.service;

import com.fitsync.common.enums.OrganizationStatus;
import com.fitsync.organization.dto.OrganizationRequestDto;
import com.fitsync.organization.dto.OrganizationResponseDto;
import com.fitsync.organization.entity.Organization;
import com.fitsync.organization.repository.OrganizationRepository;
import org.hibernate.annotations.SecondaryRow;
import org.springframework.stereotype.Service;

@Service
public class OrganizationService {

    private OrganizationRepository organizationRepository;
    public  OrganizationService(OrganizationRepository organizationRepository)
    {
        this.organizationRepository=organizationRepository;
    }

public OrganizationResponseDto createOrganization(OrganizationRequestDto requestDto) {

    String organizationName = requestDto.getOrganizationName().trim();

    String slug = organizationName
            .toLowerCase()
            .replaceAll("[^a-z0-9]+", "-")
            .replaceAll("^-|-$", "");

    if (slug.isBlank()) {
        throw new IllegalArgumentException("Invalid organization name");
    }

    String uniqueSlug = slug;
    int counter = 1;

    while (organizationRepository.existsBySlug(uniqueSlug)) {
        uniqueSlug = slug + "-" + counter++;
    }
    Organization organization = new Organization();
    organization.setOrganizationName(organizationName);
    organization.setSlug(uniqueSlug);
    Organization savedOrganization = organizationRepository.save(organization);

    return OrganizationResponseDto.builder()
            .id(savedOrganization.getId())
            .organizationName(savedOrganization.getOrganizationName())
            .slug(savedOrganization.getSlug())
            .status(savedOrganization.getStatus())
            .build();


}
}
