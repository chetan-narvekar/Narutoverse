package com.shinobiverse.auth_service.security;

import com.shinobiverse.auth_service.entity.Role;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RoleScopeMapper {

    public List<String> getScopes(Role role) {

        return switch (role) {

            case USER -> List.of(
                    "shinobi:read",
                    "mission:read"
            );

            case MISSION_MANAGER -> List.of(
                    "shinobi:read",
                    "mission:read",
                    "mission:write"
            );

            case ADMIN -> List.of(
                    "shinobi:read",
                    "shinobi:write",
                    "mission:read",
                    "mission:write"
            );
        };
    }
}