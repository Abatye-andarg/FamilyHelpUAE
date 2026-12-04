package com.abatye.family_help_uae.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.abatye.family_help_uae.model.Family;
import com.abatye.family_help_uae.repository.FamilyRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/**
 * End-to-end checks of registration, login and JWT-protected access,
 * running against an in-memory H2 database.
 */
@SpringBootTest
@AutoConfigureMockMvc
class AuthFlowIntegrationTest {

    private static final String EMAIL = "almansoori@example.com";
    private static final String PASSWORD = "s3cret-pass";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FamilyRepository familyRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void cleanDatabase() {
        familyRepository.deleteAll();
    }

    @Test
    @DisplayName("Sign-up stores the family with a BCrypt hash, never the plain password")
    void signupHashesPassword() throws Exception {
        signup(EMAIL, PASSWORD).andExpect(status().isOk());

        Family saved = familyRepository.findByEmail(EMAIL).orElseThrow();
        assertThat(saved.getPasswordHash()).isNotEqualTo(PASSWORD);
        assertThat(passwordEncoder.matches(PASSWORD, saved.getPasswordHash())).isTrue();
        assertThat(saved.getRole()).isEqualTo("ROLE_USER");
    }

    @Test
    @DisplayName("Signing up twice with the same email is rejected")
    void duplicateEmailIsRejected() throws Exception {
        signup(EMAIL, PASSWORD).andExpect(status().isOk());
        signup(EMAIL, "another-pass").andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Invalid sign-up input (bad email, short password) is rejected")
    void invalidSignupIsRejected() throws Exception {
        signup("not-an-email", PASSWORD).andExpect(status().isBadRequest());
        signup(EMAIL, "123").andExpect(status().isBadRequest());
        assertThat(familyRepository.count()).isZero();
    }

    @Test
    @DisplayName("Sign-in returns a JWT and the family's details")
    void signinReturnsToken() throws Exception {
        signup(EMAIL, PASSWORD);

        signin(EMAIL, PASSWORD)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.familyName").value("Al Mansoori"));
    }

    @Test
    @DisplayName("Sign-in with a wrong password is refused with 401")
    void wrongPasswordIsUnauthorized() throws Exception {
        signup(EMAIL, PASSWORD);

        signin(EMAIL, "wrong-password").andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Protected endpoints return 401 without a token")
    void protectedEndpointRequiresToken() throws Exception {
        mockMvc.perform(get("/api/categories")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Protected endpoints return 401 with a tampered token")
    void tamperedTokenIsRejected() throws Exception {
        String token = obtainToken();
        String tampered = token.substring(0, token.length() - 2) + "xx";

        mockMvc.perform(get("/api/categories").header("Authorization", "Bearer " + tampered))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Protected endpoints succeed with a valid token")
    void protectedEndpointAcceptsValidToken() throws Exception {
        String token = obtainToken();

        mockMvc.perform(get("/api/categories").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Swagger UI and the OpenAPI spec are public")
    void apiDocsArePublic() throws Exception {
        mockMvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
    }

    private String obtainToken() throws Exception {
        signup(EMAIL, PASSWORD);
        String body = signin(EMAIL, PASSWORD).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    private ResultActions signup(String email, String password) throws Exception {
        String json = """
                {"familyName": "Al Mansoori", "email": "%s", "password": "%s",
                 "address": "Abu Dhabi", "phone": "0500000000"}
                """.formatted(email, password);
        return mockMvc.perform(post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    private ResultActions signin(String email, String password) throws Exception {
        String json = """
                {"email": "%s", "password": "%s"}
                """.formatted(email, password);
        return mockMvc.perform(post("/api/auth/signin")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }
}
