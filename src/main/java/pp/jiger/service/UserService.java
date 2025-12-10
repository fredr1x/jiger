package pp.jiger.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import pp.jiger.dto.UserProfileResponse;
import pp.jiger.entity.Article;
import pp.jiger.entity.ArticleType;
import pp.jiger.entity.User;
import pp.jiger.repository.UserRepository;

import java.util.Collections;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final MinioService minioService;

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public UserProfileResponse getUserProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Set<Article> saved = user.getSavedArticles() != null
                ? user.getSavedArticles()
                : Collections.emptySet();

        long workoutPlansCount = saved.stream()
                .filter(a -> a.getType() == ArticleType.WORKOUT_PLAN)
                .count();

        long nutritionPlansCount = saved.stream()
                .filter(a -> a.getType() == ArticleType.NUTRITION_PLAN)
                .count();

        return UserProfileResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .profileImageUrl(
                        user.getProfileImageUrl() != null
                                ? "/api/minio/profile/" + user.getId()
                                : null
                )
                .workoutPlansCount(workoutPlansCount)
                .nutritionPlansCount(nutritionPlansCount)
                .subscriptionsCount(userRepository.countSubscriptions(userId))
                .subscribersCount(userRepository.countSubscribers(userId))
                .build();
    }

    @Transactional
    public String uploadProfileImage(Long currentUserId, MultipartFile file) {
        User user = getUserById(currentUserId);

        if (user.getProfileImageUrl() != null) {
            minioService.deleteFile(user.getProfileImageUrl());
        }

        String objectPath = minioService.uploadProfileImage(file, user.getId());

        user.setProfileImageUrl(objectPath);
        userRepository.save(user);

        return "/api/minio/profile/" + user.getId();
    }

    @Transactional
    public void subscribe(Long currentUserId, Long userId) {
        User currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        User targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        currentUser.getSubscriptions().add(targetUser);
        userRepository.save(currentUser);
    }

    @Transactional
    public void unsubscribe(Long currentUserId, Long userId) {
        User currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        User targetUser = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        currentUser.getSubscriptions().remove(targetUser);
        userRepository.save(currentUser);
    }
}
