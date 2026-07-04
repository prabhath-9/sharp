package com.sharp;

import static org.assertj.core.api.Assertions.assertThat;

import com.sharp.modules.user.RoleRepository;
import com.sharp.modules.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/** Verifies the full application context loads and the seeder populates roles/users. */
@SpringBootTest
@ActiveProfiles("test")
class SharpApplicationTests {

    @Autowired private RoleRepository roleRepository;
    @Autowired private UserRepository userRepository;

    @Test
    void contextLoadsAndSeedsData() {
        assertThat(roleRepository.count()).isEqualTo(6);
        assertThat(userRepository.count()).isGreaterThanOrEqualTo(6);
        assertThat(userRepository.findByUsername("admin")).isPresent();
    }
}
