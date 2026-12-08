package com.vetstore.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vetstore.VetStoreApiApplication;
import com.vetstore.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.core.userdetails.User;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = VetStoreApiApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class AuthFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtService jwtService;

    @Test
    void registrationReportsReadableFieldErrors() throws Exception {
        String response = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"abc","password":"short","fullName":"Test User","email":"test@example.com"}
                                """))
                .andExpect(status().isBadRequest())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        JsonNode json = objectMapper.readTree(response);
        assertEquals("Dữ liệu không hợp lệ", json.path("message").asText());
        assertEquals("Username phải từ 4 đến 50 ký tự", json.path("errors").path("username").asText());
        assertEquals("Password phải có ít nhất 8 ký tự", json.path("errors").path("password").asText());
    }

    @Test
    void registeredUserCanLogIn() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"newuser123","password":"password123","fullName":"Test User","email":"newuser123@example.com"}
                                """))
                .andExpect(status().isCreated());

        assertLoginSucceeds("newuser123", "password123", null);
    }

    @ParameterizedTest
    @CsvSource({"customer, customer123", "vet, vet123", "admin, admin123"})
    void demoUsersCanLogIn(String username, String password) throws Exception {
        assertLoginSucceeds(username, password, null);
    }

    @Test
    void staleTokenForDeletedUserDoesNotBlockLogin() throws Exception {
        var deletedUser = User.withUsername("deleteduser").password("unused").authorities("ROLE_USER").build();
        String token = jwtService.generateToken(deletedUser, 123L, "deleted@example.com");

        assertLoginSucceeds("customer", "customer123", token);
    }

    @Test
    @WithMockUser(authorities = "VIEW_USERS")
    void adminEndpointResolvesVetStorePermissionClass() throws Exception {
        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isOk());
    }

    private void assertLoginSucceeds(String username, String password, String bearerToken) throws Exception {
        var request = post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new LoginBody(username, password)));
        if (bearerToken != null) {
            request.header("Authorization", "Bearer " + bearerToken);
        }

        String response = mockMvc.perform(request)
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        JsonNode json = objectMapper.readTree(response);
        assertEquals(username, json.path("username").asText());
        assertFalse(json.path("accessToken").asText().isBlank());
    }

    private record LoginBody(String username, String password) {}
}
