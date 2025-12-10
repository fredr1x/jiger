package pp.jiger.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import pp.jiger.dto.UserProfileResponse;
import pp.jiger.service.UserService;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Users", description = "Endpoints for user profile management and subscriptions")
public class UserController {

    private final UserService userService;

    @GetMapping("/{userId}/profile")
    @Operation(summary = "Get user profile",
            description = "Retrieves user profile including workout plans, nutrition plans, and subscription counts.")
    public ResponseEntity<UserProfileResponse> getUserProfile(@PathVariable Long userId) {
        return ResponseEntity.ok(userService.getUserProfile(userId));
    }

    @PostMapping("/profile-image")
    @Operation(summary = "Upload profile image",
            description = "Uploads profile image to MinIO storage. Previous image is deleted if exists.")
    public ResponseEntity<String> uploadProfileImage(@RequestParam("file") MultipartFile file,
                                                     @RequestParam Long currentUserId) {
        return ResponseEntity.ok(userService.uploadProfileImage(currentUserId, file));
    }

    @PostMapping("/{userId}/subscribe")
    @Operation(summary = "Subscribe to user",
            description = "Adds the specified user to current user's subscriptions.")
    public ResponseEntity<Void> subscribe(
            @RequestParam Long currentUserId,
            @PathVariable Long userId) {
        userService.subscribe(currentUserId, userId);
        return ResponseEntity.ok().build();
    }


    @DeleteMapping("/{userId}/subscribe")
    @Operation(summary = "Unsubscribe from user",
            description = "Removes the specified user from current user's subscriptions.")
    public ResponseEntity<Void> unsubscribe(@PathVariable Long userId,
                                            @RequestParam Long currentUserId) {
        userService.unsubscribe(currentUserId, userId);
        return ResponseEntity.ok().build();
    }
}