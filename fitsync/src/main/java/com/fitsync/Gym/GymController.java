package com.fitsync.Gym;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/gyms")
public class GymController {

    private final GymService gymService;
    private  final  GymLogoService gymLogoService;
    private final GymRepository gymRepository;

    public GymController(GymService gymService,
                         GymLogoService gymLogoService,
                         GymRepository gymRepository) {
        this.gymService = gymService;
        this.gymLogoService=gymLogoService;
        this.gymRepository=gymRepository;
    }

    @PostMapping("/organization/{organizationId}")
    public ResponseEntity<GymResponseDto> createGym(
            @PathVariable Long organizationId,
            @Valid @RequestBody GymRequestDto requestDto) {

        GymResponseDto response =
                gymService.createGym(organizationId, requestDto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
    @GetMapping("/organization/{organizationId}")
    public ResponseEntity<List<GymResponseDto>> getGymsByOrganization(
            @PathVariable Long organizationId) {

        return ResponseEntity.ok(
                gymService.getGymsByOrganization(organizationId)
        );
    }

    @GetMapping("/{gymId}/organization/{organizationId}")
    public ResponseEntity<GymResponseDto> getGymById(
            @PathVariable Long gymId,
            @PathVariable Long organizationId) {

        return ResponseEntity.ok(
                gymService.getGymById(gymId, organizationId)
        );
    }

    @PutMapping("/{gymId}/organization/{organizationId}")
    public ResponseEntity<GymResponseDto> updateGym(
            @PathVariable Long gymId,
            @PathVariable Long organizationId,
            @Valid @RequestBody GymRequestDto requestDto) {

        return ResponseEntity.ok(
                gymService.updateGym(
                        gymId,
                        organizationId,
                        requestDto
                )
        );
    }

    @PatchMapping("/{gymId}/organization/{organizationId}/deactivate")
    public ResponseEntity<String> deactivateGym(
            @PathVariable Long gymId,
            @PathVariable Long organizationId) {

        gymService.deactivateGym(gymId, organizationId);

        return ResponseEntity.ok("Gym deactivated successfully");
    }

    @PostMapping(
            value = "/{gymId}/logo",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<String> uploadGymLogo(
            @PathVariable Long gymId,
            @RequestParam("file") MultipartFile file) {

        Gym gym = gymRepository.findById(gymId)
                .orElseThrow(() ->
                        new RuntimeException("Gym not found"));

        String logoUrl = gymLogoService.uploadLogo(file);

        gym.setLogoUrl(logoUrl);
        gymRepository.save(gym);

        return ResponseEntity.ok(
                "Gym logo uploaded successfully: " + logoUrl
        );
    }


}
