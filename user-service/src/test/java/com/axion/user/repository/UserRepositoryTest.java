package com.axion.user.repository;

import com.axion.user.model.User;
import com.axion.common.enums.UserStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.TestPropertySource;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

// Mostly AI generated

@DataJpaTest
@TestPropertySource(locations = "classpath:application-test.yml")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@ImportAutoConfiguration(exclude = FlywayAutoConfiguration.class)
public class UserRepositoryTest {

    @Autowired
    private UserRepository repository;

    private User savedUser;

    @BeforeEach
    void setup() {
        repository.deleteAll();

        User user = new User();
        user.setEmail("test@example.com");
        user.setFullName("Ali Demir");
        user.setNormalizedName("alidemir");
        user.setStatus(UserStatus.ACTIVE);
        user.setPassword("12345");

        savedUser = repository.save(user);
    }

    @Test
    public void testFindByNormalizedNameContainingIgnoreCase() {
        Page<User> users = repository.findByNormalizedNameContainingIgnoreCase("ALI", PageRequest.of(0, 10));
        assertThat(users.getContent()).hasSize(1);
        assertThat(users.getContent().get(0).getEmail()).isEqualTo("test@example.com");
    }

    @Test
    public void testFindByEmail() {
        User found = repository.findByEmail("test@example.com").orElse(null);
        assertThat(found).isNotNull();
        assertThat(found.getFullName()).isEqualTo("Ali Demir");
    }

    @Test
    public void testExistsByEmail() {
        assertThat(repository.existsByEmail("test@example.com")).isTrue();
        assertThat(repository.existsByEmail("nonexistent@example.com")).isFalse();
    }

    @Test
    public void testExistsByEmailAndIdNot() {
        UUID anotherId = UUID.randomUUID();

        assertThat(repository.existsByEmailAndIdNot("test@example.com", savedUser.getId())).isFalse();

        assertThat(repository.existsByEmailAndIdNot("test@example.com", anotherId)).isTrue();
    }

    @Test
    public void testSaveMultipleUsers() {
        User user2 = new User();
        user2.setEmail("ayse@example.com");
        user2.setFullName("Ayse Yilmaz");
        user2.setNormalizedName("ayseyilmaz");
        user2.setStatus(UserStatus.ACTIVE);
        user2.setPassword("12345");
        repository.save(user2);

        List<User> allUsers = repository.findAll();
        assertThat(allUsers).hasSize(2);
    }

    @Test
    public void testDeleteUser() {
        repository.delete(savedUser);
        assertThat(repository.findAll()).isEmpty();
    }
}
