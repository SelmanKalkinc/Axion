package com.axion.user.repository;

import com.axion.user.model.User;
import com.axion.common.enums.UserStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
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

        savedUser = repository.save(user);
    }

    @Test
    public void testFindByNormalizedNameContainingIgnoreCase() {
        List<User> users = repository.findByNormalizedNameContainingIgnoreCase("ali");
        assertThat(users).hasSize(1);
        assertThat(users.get(0).getEmail()).isEqualTo(savedUser.getEmail());
    }

    @Test
    public void testFindByEmail() {
        User found = repository.findByEmail(savedUser.getEmail()).orElse(null);
        assertThat(found).isNotNull();
        assertThat(found.getNormalizedName()).isEqualTo(savedUser.getNormalizedName());
    }

    @Test
    public void testSaveMultipleUsers() {
        User user2 = new User();
        user2.setEmail("ayse@example.com");
        user2.setFullName("Ayse Yilmaz");
        user2.setNormalizedName("ayseyilmaz");
        user2.setStatus(UserStatus.ACTIVE);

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
