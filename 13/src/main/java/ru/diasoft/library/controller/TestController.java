package ru.diasoft.library.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.diasoft.library.repository.UserRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/test")
public class TestController {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    public TestController(PasswordEncoder passwordEncoder, UserRepository userRepository) {
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
    }

    @GetMapping("/info")
    public Map<String, Object> getJwtInfo(Authentication authentication) {
        Map<String, Object> info = new HashMap<>();
        if (authentication != null) {
            info.put("authenticated", true);
            info.put("username", authentication.getName());
            info.put(
                    "authorities",
                    authentication.getAuthorities().stream()
                            .map(GrantedAuthority::getAuthority)
                            .collect(Collectors.toList())
            );
        } else {
            info.put("authenticated", false);
        }

        return info;
    }

    @GetMapping("/check-password")
    public Map<String, Object> checkPassword() {
        Map<String, Object> result = new HashMap<>();

        userRepository.findByUsername("admin").ifPresent(user -> {
            result.put("username", user.getUsername());
            result.put("storedPassword", user.getPassword());
            result.put("passwordLength", user.getPassword().length());
            result.put("isBcrypt", user.getPassword().startsWith("$2a$"));
            result.put("admin123 matches", passwordEncoder.matches("admin123", user.getPassword()));
        });

        return result;
    }
}
