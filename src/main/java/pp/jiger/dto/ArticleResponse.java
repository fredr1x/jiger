package pp.jiger.dto;

import lombok.Builder;
import lombok.Data;
import pp.jiger.entity.ArticleType;

import java.time.LocalDateTime;

@Data
@Builder
public class ArticleResponse {
    private Long id;
    private String title;
    private String content;
    private ArticleType type;
    private String authorUsername;
    private Long authorId;
    private LocalDateTime createdAt;
    private boolean saved;
}