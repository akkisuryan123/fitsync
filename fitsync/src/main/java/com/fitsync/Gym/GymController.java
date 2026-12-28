package com.fitsync.Gym;

import com.fitsync.organization.service.GymService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/gyms")
public class GymController {

    private final GymService gymService;

    public GymController(GymService gymService) {
        this.gymService = gymService;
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

}
