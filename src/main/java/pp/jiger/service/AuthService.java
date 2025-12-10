package pp.jiger.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import pp.jiger.dto.AuthRequest;
import pp.jiger.dto.UserProfileResponse;
import pp.jiger.entity.Role;
import pp.jiger.entity.User;
import pp.jiger.repository.UserRepository;

import java.util.Collections;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserService userService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserProfileResponse register(AuthRequest request) {
        validateAuthRequest(request);

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.ROLE_USER)
                .build();

        User saved = userRepository.save(user);
        return userService.getUserProfile(saved.getId());
    }

    public UserProfileResponse login(AuthRequest request) {
        validateAuthRequest(request);

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid password");
        }

        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(user.getUsername(), null, Collections.emptyList());
        SecurityContextHolder.getContext().setAuthentication(authToken);

        return userService.getUserProfile(user.getId());
    }

    private void validateAuthRequest(AuthRequest request) {
        if (request == null
            || request.getUsername() == null
            || request.getPassword() == null
            || request.getUsername().isBlank()
            || request.getPassword().isBlank()) {
            throw new IllegalArgumentException("Username and password must not be empty");
        }
    }
}
