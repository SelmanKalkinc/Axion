package com.axion.user.service;

import com.axion.common.dto.OrganizationDTO;
import com.axion.common.enums.UserRole;
import com.axion.common.enums.UserStatus;
import com.axion.user.integration.OrganizationClient;
import com.axion.user.model.User;
import com.axion.user.repository.UserRepository;
import com.axion.user.util.RequestUserProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

// Mostly AI Generated

@SpringBootTest
@Transactional
public class UserServiceTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @MockBean
    private RequestUserProvider requestUserProvider;

    @MockBean
    private OrganizationClient organizationClient;

    @MockBean
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    public void setup() {
        UUID adminId = UUID.randomUUID();
        when(requestUserProvider.getCurrentUserId()).thenReturn(adminId);
        when(requestUserProvider.getCurrentUserRole()).thenReturn(UserRole.ADMIN);
        when(passwordEncoder.encode(Mockito.anyString())).thenAnswer(invocation -> invocation.getArgument(0));
        when(passwordEncoder.matches(Mockito.anyString(), Mockito.anyString())).thenReturn(true);
    }

    @Test
    public void testCreateUserViaService() {
        User user = new User();
        user.setEmail("service@test.com");
        user.setFullName("Ayse Yilmaz");
        user.setNormalizedName("ayseyilmaz");
        user.setStatus(UserStatus.ACTIVE);
        user.setPassword("123456");

        User saved = userService.createUser(user);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getEmail()).isEqualTo("service@test.com");

        User fromDb = userRepository.findById(saved.getId()).orElse(null);
        assertThat(fromDb).isNotNull();
        assertThat(fromDb.getNormalizedName()).isEqualTo("ayseyilmaz");
    }

    @Test
    public void testUpdateUser() {
        User user = new User();
        user.setEmail("jane.doe@test.com");
        user.setFullName("Jane Doe");
        user.setStatus(UserStatus.PENDING);
        user.setPassword("123456");

        User saved = userService.createUser(user);

        saved.setFullName("Jane Smith");
        saved.setStatus(UserStatus.ACTIVE);

        User updated = userService.updateUser(saved.getId(), saved);

        assertThat(updated.getFullName()).isEqualTo("Jane Smith");
        assertThat(updated.getStatus()).isEqualTo(UserStatus.ACTIVE);
        assertThat(updated.getNormalizedName()).isEqualTo("janesmith");
    }

    @Test
    public void testDeleteUserAsAdmin() {
        User user = new User();
        user.setEmail("delete@test.com");
        user.setFullName("Delete Me");
        user.setPassword("123456");

        User saved = userService.createUser(user);
        userService.deleteUser(saved.getId());

        assertThat(userRepository.findById(saved.getId())).isEmpty();
    }

    @Test
    public void testAddOrganizationToUser() {
        User user = new User();
        user.setEmail("org@test.com");
        user.setFullName("Org User");
        user.setPassword("123456");

        User saved = userService.createUser(user);
        UUID orgId = UUID.randomUUID();
        userService.addOrganizationToUser(saved.getId(), orgId);

        User updated = userRepository.findById(saved.getId()).orElseThrow();
        assertThat(updated.getOrganizationIds()).contains(orgId);
        assertThat(updated.getUpdatedBy()).isEqualTo(UserService.SYSTEM_USER_ID);
    }

    @Test
    public void testGetUserOrganizations() {
        User user = new User();
        user.setEmail("orgs@test.com");
        user.setFullName("Org List");
        user.setOrganizationIds(List.of(UUID.randomUUID(), UUID.randomUUID()));
        user.setPassword("123456");

        User saved = userService.createUser(user);
        List<OrganizationDTO> mockOrgs = Arrays.asList(new OrganizationDTO(), new OrganizationDTO());
        when(organizationClient.getOrganizationsByIds(anyList())).thenReturn(mockOrgs);

        List<OrganizationDTO> orgs = userService.getUserOrganizations(saved.getId());
        assertThat(orgs).hasSize(2);
    }

    @Test
    public void testSearchByEmail() {
        User user = new User();
        user.setEmail("search@test.com");
        user.setFullName("Search User");
        user.setPassword("12345");

        userService.createUser(user);
        User found = userService.searchByEmail("search@test.com");

        assertThat(found).isNotNull();
        assertThat(found.getFullName()).isEqualTo("Search User");
    }

    @Test
    public void testCheckPassword() {
        User user = new User();
        user.setEmail("pass@test.com");
        user.setFullName("Password User");
        user.setPassword("mypassword");

        User saved = userService.createUser(user);

        boolean matches = userService.checkPassword(saved, "mypassword");
        assertThat(matches).isTrue();
    }

    @Test
    public void testInvalidFullNameThrowsException() {
        User user = new User();
        user.setEmail("invalid@test.com");
        user.setFullName("Invalid123");

        assertThatThrownBy(() -> userService.createUser(user))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Full name must contain only letters and spaces.");
    }
}
