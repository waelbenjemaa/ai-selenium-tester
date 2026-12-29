package com.qaplatform.aiscenario.domain.port.out;

import com.qaplatform.aiscenario.domain.model.AppUser;
import java.util.Optional;

public interface UserRepositoryPort {
    Optional<AppUser> findByEmail(String email);
    AppUser save(AppUser user);
}
