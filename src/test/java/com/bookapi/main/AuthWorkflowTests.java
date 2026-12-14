package com.bookapi.main;

import com.bookapi.main.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Integration tests covering registration, login, token use, and access control. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthWorkflowTests {

    private static final AtomicLong EMAIL_SEQUENCE = new AtomicLong();

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    /** Verifies registration, password hashing, login, and authenticated profile lookup and updates. */
    @Test
    void registrationLoginAndCurrentUserWorkflow() throws Exception {
        String email = "reader" + EMAIL_SEQUENCE.incrementAndGet() + "@example.com";
        MvcResult registration = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Reader","email":"%s","password":"correct-horse"}
                                """.formatted(email)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(3600))
                .andExpect(jsonPath("$.user.email").value(email))
                .andExpect(jsonPath("$.user.passwordHash").doesNotExist())
                .andReturn();

        String token = responseJsonString(registration, "accessToken");
        var storedUser = userRepository.findByEmail(email).orElseThrow();
        assertNotEquals("correct-horse", storedUser.getPasswordHash());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"correct-horse"}
                                """.formatted(email.toUpperCase())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.email").value(email));

        mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(storedUser.getId()))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        mockMvc.perform(patch("/api/users/me")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":" Updated Reader "}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Reader"))
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated Reader"));

        mockMvc.perform(patch("/api/users/me/password")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"currentPassword":"incorrect","newPassword":"correct-stallion"}
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/users/me/password")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"currentPassword":"correct-horse","newPassword":"correct-stallion"}
                                """))
                .andExpect(status().isNoContent());

        assertNotEquals("correct-stallion", userRepository.findById(storedUser.getId())
                .orElseThrow().getPasswordHash());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"correct-horse"}
                                """.formatted(email)))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"correct-stallion"}
                                """.formatted(email)))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/users/me/password")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"currentPassword":"correct-stallion","newPassword":"short"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.newPassword").exists());

        mockMvc.perform(patch("/api/users/me")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":" "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").value("Name is required"));
    }

    /** Verifies duplicate email registration and incorrect passwords are rejected. */
    @Test
    void rejectsDuplicateRegistrationAndInvalidCredentials() throws Exception {
        String email = "duplicate" + EMAIL_SEQUENCE.incrementAndGet() + "@example.com";
        String registration = """
                {"name":"Reader","email":"%s","password":"correct-horse"}
                """.formatted(email);
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registration))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registration))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"wrong-password"}
                                """.formatted(email)))
                .andExpect(status().isUnauthorized());
    }

    /** Verifies registration input validation and authentication requirements. */
    @Test
    void validatesRegistrationAndProtectsCurrentUser() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","email":"invalid","password":"short"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").exists());

        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(patch("/api/users/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Updated Reader"}
                                """))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(patch("/api/users/me/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"currentPassword":"correct-horse","newPassword":"correct-stallion"}
                                """))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isUnauthorized());
    }

    /** Verifies OpenAPI documents the authenticated profile and password endpoints. */
    @Test
    void openApiDocumentsBearerAuthorization() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.type").value("http"))
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
                .andExpect(jsonPath("$.paths['/api/users/me'].get.security[0].bearerAuth").exists())
                .andExpect(jsonPath("$.paths['/api/users/me'].patch.security[0].bearerAuth").exists())
                .andExpect(jsonPath("$.paths['/api/users/me'].patch.parameters").doesNotExist())
                .andExpect(jsonPath("$.paths['/api/users/me'].patch.requestBody.content."
                        + "application/json.schema.$ref").value("#/components/schemas/UserUpdateDto"))
                .andExpect(jsonPath("$.paths['/api/users/me/password'].patch.security[0].bearerAuth").exists())
                .andExpect(jsonPath("$.paths['/api/users/me/password'].patch.parameters").doesNotExist())
                .andExpect(jsonPath("$.paths['/api/users/me/password'].patch.requestBody.content."
                        + "application/json.schema.$ref").value("#/components/schemas/PasswordChangeRequest"))
                .andExpect(jsonPath("$.paths['/api/users/me/password'].patch.responses.204").exists());
    }

    /** Extracts a string property from an MVC response's JSON body. */
    private String responseJsonString(MvcResult result, String property) throws Exception {
        return new com.fasterxml.jackson.databind.ObjectMapper()
                .readTree(result.getResponse().getContentAsString())
                .get(property)
                .asText();
    }
}
