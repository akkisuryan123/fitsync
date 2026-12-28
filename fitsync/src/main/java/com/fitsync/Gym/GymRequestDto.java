package com.fitsync.Gym;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GymRequestDto {

    @NotBlank(message = "Gym name is required")
    @Size(max = 50)
    private String gymName;

    @Size(max = 200)
    private String address;

    @Size(max = 50)
    private String city;

    @Size(max = 10)
    private String phone;
}
