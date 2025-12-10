package pp.jiger.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserProfileResponse {
    private Long id;
    private String username;
    private String profileImageUrl;
    private Long workoutPlansCount;
    private Long nutritionPlansCount;
    private Long subscriptionsCount;
    private Long subscribersCount;
}