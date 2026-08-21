package ru.diasoft.library.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;
import ru.diasoft.library.enums.Role;
import ru.diasoft.library.repository.UserRepository;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class UserRolesHealthIndicator implements HealthIndicator {

    private final UserRepository userRepository;

    public UserRolesHealthIndicator(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Health health() {
        Map<String, Object> details = new LinkedHashMap<>();
        boolean isHealthy = true;

        for (Role role : Role.values()) {
            long count = userRepository.countByRoleAndEnabledTrue(role);
            boolean roleExists = count > 0;
            details.put(role.name().toLowerCase() + "_exists", roleExists);
            details.put(role.name().toLowerCase() + "_count", count);

            if (!roleExists) {
                isHealthy = false;
            }
        }

        if (isHealthy) {
            return Health.up()
                    .withDetail("message", "All required user roles are present in the database")
                    .withDetails(details)
                    .build();
        } else {
            return Health.down()
                    .withDetail("message", "Missing required user roles in the database")
                    .withDetails(details)
                    .build();
        }
    }
}