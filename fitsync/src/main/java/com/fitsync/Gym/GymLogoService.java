
package com.fitsync.Gym;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@Service
public class GymLogoService {

    private final Cloudinary cloudinary;

    public GymLogoService(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    public String uploadLogo(MultipartFile file) {

        try {

            if (file == null || file.isEmpty()) {
                throw new RuntimeException("Please select a logo");
            }

            if (file.getSize() > 100 * 1024) {
                throw new RuntimeException("Logo size must be below 100 Kb");
            }

            String contentType = file.getContentType();

            if (contentType == null ||
                    !(contentType.equals("image/png") ||
                            contentType.equals("image/jpeg") ||
                            contentType.equals("image/webp"))) {

                throw new RuntimeException(
                        "Only PNG, JPG and WebP images are allowed"
                );
            }

            Map uploadResult = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", "fitsync/gym-logos",
                            "resource_type", "image"
                    )
            );

            return uploadResult.get("secure_url").toString();

        } catch (Exception e) {

            throw new RuntimeException(
                    "Failed to upload gym logo: " + e.getMessage(), e
            );
        }
    }
}
