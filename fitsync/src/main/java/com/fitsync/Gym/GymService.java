package com.fitsync.Gym;


import com.fitsync.Payment.GymReceiptSequence;
import com.fitsync.Payment.GymReceiptSequenceRepository;
import com.fitsync.common.enums.GymStatus;
import com.fitsync.organization.entity.Organization;
import com.fitsync.organization.repository.OrganizationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GymService {

    private final GymRepository gymRepository;
    private final OrganizationRepository organizationRepository;
    private final GymReceiptSequenceRepository gymReceiptSequenceRepository;

    public GymService(
            GymRepository gymRepository,
            OrganizationRepository organizationRepository,
            GymReceiptSequenceRepository gymReceiptSequenceRepository ) {

        this.gymRepository = gymRepository;
        this.organizationRepository = organizationRepository;
        this.gymReceiptSequenceRepository=gymReceiptSequenceRepository;

    }

    @Transactional
    public GymResponseDto createGym(
            Long organizationId,
            GymRequestDto requestDto) {

        // 1. Check organization exists
        Organization organization = organizationRepository
                .findById(organizationId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Organization not found"
                ));

        // 2. Check duplicate gym name
        String gymName = requestDto.getGymName().trim();

        if (gymRepository.existsByOrganizationIdAndGymName(
                organizationId, gymName)) {

            throw new IllegalArgumentException(
                    "Gym already exists in this organization"
            );
        }

        // 3. Create Gym
        Gym gym = new Gym();

        gym.setOrganization(organization);
        gym.setGymName(gymName);
        gym.setAddress(requestDto.getAddress());
        gym.setCity(requestDto.getCity());
        gym.setPhone(requestDto.getPhone());
        gym.setReceiptPrefix(generateReceiptPrefix(gymName));

        Gym savedGym = gymRepository.save(gym);


        GymReceiptSequence sequence = new GymReceiptSequence();
        sequence.setGym(savedGym);
        sequence.setLastReceiptNumber(0L);

        gymReceiptSequenceRepository.save(sequence);

        // 4. Return Response DTO
        return GymResponseDto.builder()
                .id(savedGym.getId())
                .organizationId(organization.getId())
                .gymName(savedGym.getGymName())
                .address(savedGym.getAddress())
                .city(savedGym.getCity())
                .phone(savedGym.getPhone())
                .status(savedGym.getStatus())
                .receiptPrefix(savedGym.getReceiptPrefix())
                .build();
    }

    public List<GymResponseDto> getGymsByOrganization(Long organizationId) {

        List<Gym> gyms =
                gymRepository.findByOrganizationId(organizationId);

        return gyms.stream()
                .map(gym -> GymResponseDto.builder()
                        .id(gym.getId())
                        .organizationId(gym.getOrganization().getId())
                        .gymName(gym.getGymName())
                        .address(gym.getAddress())
                        .city(gym.getCity())
                        .phone(gym.getPhone())
                        .status(gym.getStatus())
                        .receiptPrefix(gym.getReceiptPrefix())
                        .build())
                .toList();
    }

    public GymResponseDto getGymById(
            Long gymId,
            Long organizationId) {

        Gym gym = gymRepository
                .findByIdAndOrganizationId(gymId, organizationId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Gym not found in this organization"
                ));

        return GymResponseDto.builder()
                .id(gym.getId())
                .organizationId(gym.getOrganization().getId())
                .gymName(gym.getGymName())
                .address(gym.getAddress())
                .city(gym.getCity())
                .phone(gym.getPhone())
                .status(gym.getStatus())
                .build();
    }

    @Transactional
    public GymResponseDto updateGym(
            Long gymId,
            Long organizationId,
            GymRequestDto requestDto) {

        Gym gym = gymRepository
                .findByIdAndOrganizationId(gymId, organizationId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Gym not found in this organization"
                ));

        String gymName = requestDto.getGymName().trim();

        boolean duplicateName =
                gymRepository.existsByOrganizationIdAndGymName(
                        organizationId, gymName
                );

        if (duplicateName &&
                !gym.getGymName().equalsIgnoreCase(gymName)) {

            throw new IllegalArgumentException(
                    "Gym name already exists in this organization"
            );
        }

        gym.setGymName(gymName);
        gym.setAddress(requestDto.getAddress());
        gym.setCity(requestDto.getCity());
        gym.setPhone(requestDto.getPhone());

        Gym updatedGym = gymRepository.save(gym);

        return GymResponseDto.builder()
                .id(updatedGym.getId())
                .organizationId(organizationId)
                .gymName(updatedGym.getGymName())
                .address(updatedGym.getAddress())
                .city(updatedGym.getCity())
                .phone(updatedGym.getPhone())
                .status(updatedGym.getStatus())
                .receiptPrefix(updatedGym.getReceiptPrefix())
                .build();
    }

    @Transactional
    public void deactivateGym(Long gymId, Long organizationId) {

        Gym gym = gymRepository
                .findByIdAndOrganizationId(gymId, organizationId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Gym not found in this organization"
                ));

        gym.setStatus(GymStatus.INACTIVE);

        gymRepository.save(gym);
    }

    private String generateReceiptPrefix(String gymName) {

        String cleanName = gymName
                .toUpperCase()
                .replaceAll("[^A-Z0-9 ]", " ")
                .trim()
                .replaceAll("\\s+", " ");

        String[] words = cleanName.split(" ");

        String basePrefix;

        // First word: maximum 4 characters
        basePrefix = words[0].substring(
                0, Math.min(4, words[0].length())
        );

        // Append first numeric version only
        java.util.regex.Matcher matcher =
                java.util.regex.Pattern.compile("\\b\\d+\\b")
                        .matcher(cleanName);

        if (matcher.find()) {
            basePrefix += matcher.group();
        }

        String uniquePrefix = basePrefix;
        int counter = 2;

        while (gymRepository.existsByReceiptPrefix(uniquePrefix)) {
            uniquePrefix = basePrefix + counter;
            counter++;
        }

        return uniquePrefix;
    }

}
