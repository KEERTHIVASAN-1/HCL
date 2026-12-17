package com.hostelhub.controller;

import com.hostelhub.dto.CreateAccountRequest;
import com.hostelhub.entity.AccountRole;
import com.hostelhub.entity.Student;
import com.hostelhub.service.AuthService;
import com.hostelhub.service.StudentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:hostelhub-auth-tests;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false",
        "hostelhub.bootstrap-admin.email=",
        "hostelhub.bootstrap-admin.password="
})
@AutoConfigureMockMvc
@Transactional
class AuthenticationIntegrationTests {

    private static final String PASSWORD = "correct horse battery";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuthService authService;

    @Autowired
    private StudentService studentService;

    @Test
    void openApiAndSwaggerUiArePublicWhileApplicationApisRemainProtected() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("HostelHub API"))
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
                .andExpect(jsonPath("$.paths['/api/students'].get.security[0].bearerAuth").isArray())
                .andExpect(jsonPath("$.paths['/api/auth/login'].post.security").doesNotExist());

        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/students"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginRequiresValidCredentialsAndProtectedEndpointsRequireToken() throws Exception {
        authService.createAccount(new CreateAccountRequest(
                "admin@example.edu",
                "Hostel Administrator",
                PASSWORD,
                AccountRole.ADMIN,
                null
        ));

        mockMvc.perform(get("/api/students"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@example.edu\",\"password\":\"wrong password\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("The email or password is incorrect."));

        String token = loginToken();
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("admin@example.edu"))
                .andExpect(jsonPath("$.role").value("ADMIN"));
        mockMvc.perform(get("/api/students")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void administratorCanProvisionAccountsButOtherRolesCannot() throws Exception {
        authService.createAccount(new CreateAccountRequest(
                "warden@example.edu",
                "Hostel Warden",
                PASSWORD,
                AccountRole.WARDEN,
                null
        ));
        authService.createAccount(new CreateAccountRequest(
                "admin@example.edu",
                "Hostel Administrator",
                PASSWORD,
                AccountRole.ADMIN,
                null
        ));

        String wardenToken = loginToken("warden@example.edu");
        mockMvc.perform(post("/api/auth/accounts")
                        .header("Authorization", "Bearer " + wardenToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"new@example.edu\",\"displayName\":\"New User\","
                                + "\"password\":\"correct horse battery\",\"role\":\"WARDEN\"}"))
                .andExpect(status().isForbidden());

        String adminToken = loginToken("admin@example.edu");
        mockMvc.perform(post("/api/auth/accounts")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"new@example.edu\",\"displayName\":\"New User\","
                                + "\"password\":\"correct horse battery\",\"role\":\"WARDEN\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("new@example.edu"))
                .andExpect(jsonPath("$.role").value("WARDEN"));
    }

    @Test
    void studentAccountCanUseCorrectedLoginEmailAndRemainsLinkedToTheExistingStudent() throws Exception {
        authService.createAccount(new CreateAccountRequest(
                "admin@example.edu",
                "Hostel Administrator",
                PASSWORD,
                AccountRole.ADMIN,
                null
        ));
        Student student = new Student();
        student.setStudentNumber("STU-ACCOUNT-1");
        student.setFullName("Student Account");
        student.setEmail("registered@student.edu");
        Student savedStudent = studentService.create(student, null);
        String adminToken = loginToken();

        mockMvc.perform(post("/api/auth/accounts")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"corrected-login@student.edu\","
                                + "\"displayName\":\"Student Account\","
                                + "\"password\":\"correct horse battery\","
                                + "\"role\":\"STUDENT\",\"studentId\":" + savedStudent.getId() + "}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("corrected-login@student.edu"))
                .andExpect(jsonPath("$.studentId").value(savedStudent.getId()));

        String studentToken = loginToken("corrected-login@student.edu");
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("corrected-login@student.edu"))
                .andExpect(jsonPath("$.studentId").value(savedStudent.getId()));
        mockMvc.perform(get("/api/students/" + savedStudent.getId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("registered@student.edu"));
    }

    @Test
    void passwordResetRevokesExistingSessions() throws Exception {
        authService.createAccount(new CreateAccountRequest(
                "admin@example.edu",
                "Hostel Administrator",
                PASSWORD,
                AccountRole.ADMIN,
                null
        ));
        String token = loginToken();

        mockMvc.perform(put("/api/auth/accounts/1/password")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"password\":\"a different secure password\"}"))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    private String loginToken() throws Exception {
        return loginToken("admin@example.edu");
    }

    private String loginToken(String email) throws Exception {
        String body = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + PASSWORD + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return new tools.jackson.databind.ObjectMapper().readTree(body).get("token").asString();
    }
}
