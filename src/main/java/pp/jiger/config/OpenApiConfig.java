package pp.jiger.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Jiger API",
                version = "1.0.0",
                description = """
            Backend API for Jiger - Health and Fitness Platform
            
            ## Features:
            - Workout and nutrition plans management (Admin only)
            - Forum with posts, likes, and comments
            - User subscriptions and feed
            - Profile management with image upload
    
            ## Roles:
            - ROLE_USER: Can create posts, like, comment, save articles
            - ROLE_ADMIN: Can create articles (workout/nutrition plans)
            """,
                contact = @Contact(
                        name = "Jiger Support",
                        email = "support@jiger.com"
                )
        ),
        servers = {
                @Server(url = "http://localhost:8080", description = "Local Development Server"),
                @Server(url = "http://jiger-app:8080", description = "Docker Container Server")
        }
)
public class OpenApiConfig {
}