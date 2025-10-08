package com.axion.user.service;

import com.axion.user.model.User;
import com.axion.common.enums.UserStatus;
import com.axion.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
public class UserServiceTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Test
    public void testCreateUserViaService() {
        User user = new User();
        user.setEmail("service@test.com");
        user.setFullName("Ayse Yilmaz");
        user.setNormalizedName("ayseyilmaz");
        user.setStatus(UserStatus.ACTIVE);

        User saved = userService.createUser(user);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getEmail()).isEqualTo("service@test.com");

        User fromDb = userRepository.findById(saved.getId()).orElse(null);
        assertThat(fromDb).isNotNull();
        assertThat(fromDb.getNormalizedName()).isEqualTo("ayseyilmaz");
    }
}
