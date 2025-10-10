package com.axion.user.controller;

import com.axion.common.enums.UserRole;
import com.axion.common.enums.UserStatus;
import com.axion.user.model.User;
import com.axion.user.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Mostly AI generated

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private KafkaTemplate<?, ?> kafkaTemplate;

    @MockBean
    private KafkaListenerEndpointRegistry kafkaListenerEndpointRegistry;

    private User testUser;

    private static Authentication adminAuth;

    @BeforeAll
    static void setupAdmin() {
        UUID adminId = UUID.randomUUID();
        adminAuth = mock(Authentication.class);
        when(adminAuth.getPrincipal()).thenReturn(adminId.toString());
        when(adminAuth.getAuthorities()).thenAnswer(invocation ->
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );
    }

    @BeforeEach
    void setup() {
        userRepository.deleteAll();

        User user = new User();
        user.setEmail("test@example.com");
        user.setFullName("Ali Demir");
        user.setNormalizedName("alidemir");
        user.setStatus(UserStatus.ACTIVE);
        user.setUserRole(UserRole.USER);
        user.setPassword("123456");

        testUser = userRepository.save(user);

        // Set security context to admin
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(adminAuth);
        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    public void testGetAllUsers() throws Exception {
        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].email").value("test@example.com"));
    }

    @Test
    public void testGetUserById() throws Exception {
        mockMvc.perform(get("/users/" + testUser.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test@example.com"));
    }

    @Test
    public void testCreateUser() throws Exception {
        User newUser = new User();
        newUser.setEmail("new@example.com");
        newUser.setFullName("Ayse Yilmaz");
        newUser.setPassword("123456");
        newUser.setStatus(UserStatus.ACTIVE);
        newUser.setNormalizedName("ayseyilmaz");

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("new@example.com"));
    }

    @Test
    public void testUpdateUser() throws Exception {
        testUser.setFullName("Ali Updated");
        testUser.setEmail("updated@example.com");

        mockMvc.perform(put("/users/" + testUser.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testUser)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Ali Updated"))
                .andExpect(jsonPath("$.email").value("updated@example.com"));
    }

    @Test
    public void testDeleteUser() throws Exception {
        mockMvc.perform(delete("/users/" + testUser.getId()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/users/" + testUser.getId()))
                .andExpect(status().isNotFound()); // 404 dönecek
    }

    @Test
    public void testSearchByEmail() throws Exception {
        mockMvc.perform(get("/users/search/email")
                        .param("email", "test@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test@example.com"));
    }

    @Test
    public void testSearchByNormalizedName() throws Exception {
        mockMvc.perform(get("/users/search/name")
                        .param("query", "ali")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].email").value("test@example.com"));
    }
}
