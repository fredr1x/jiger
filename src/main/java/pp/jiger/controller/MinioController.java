package pp.jiger.controller;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pp.jiger.entity.User;
import pp.jiger.repository.UserRepository;
import pp.jiger.service.MinioService;

@RestController
@RequestMapping("/api/minio")
@RequiredArgsConstructor
public class MinioController {

    private final MinioService minioService;
    private final UserRepository userRepository;

    @GetMapping("/profile/{userId}")
    @Operation(summary = "Get profile image", description = "Returns profile image from MinIO for given user")
    public ResponseEntity<byte[]> getProfileImage(@PathVariable Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getProfileImageUrl() == null) {
            return ResponseEntity.notFound().build();
        }

        try (var stream = minioService.getFile(user.getProfileImageUrl())) {
            byte[] bytes = stream.readAllBytes();
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.IMAGE_JPEG_VALUE)
                    .body(bytes);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
