package br.com.occupational.exams.auth;

import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.test.web.servlet.MvcResult;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AuthWorkflowTests {

    private static final String TEMP_PASSWORD = "TempPassword-1234";

    @Autowired
    private UserRepository users;

    @Autowired
    private AuthAuditEventRepository auditEvents;

    @Autowired
    private AuthService authService;

    @Autowired
    private AdminUserService adminUserService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private UserEntity admin;
    private UserEntity single;
    private UserEntity sharedOne;
    private UserEntity sharedTwo;
    private UserEntity registrationLogin;
    private UserEntity incorrectPassword;
    private UserEntity inactive;
    private UserEntity locked;
    private UserEntity firstLogin;
    private UserEntity passwordChange;
    private UserEntity resetTarget;

    @BeforeAll
    void seedUsers() {
        auditEvents.deleteAll();
        users.deleteAll();
        admin = save("Admin Tester", "admin@example.test", "ADM001", UserRole.ADMIN, "admin-password");
        single = save("Single Email", "single@example.test", "MED001", UserRole.MEDICO, TEMP_PASSWORD);
        sharedOne = save("Shared One", "shared@example.test", "MED002", UserRole.MEDICO, TEMP_PASSWORD);
        sharedTwo = save("Shared Two", "shared@example.test", "MED003", UserRole.MEDICO, TEMP_PASSWORD);
        registrationLogin = save("Registration Login", "registration@example.test", "ENF001",
                UserRole.ENFERMEIRO, TEMP_PASSWORD);
        incorrectPassword = save("Incorrect Password", "bad@example.test", "MED004", UserRole.MEDICO, TEMP_PASSWORD);
        inactive = save("Inactive", "inactive@example.test", "MED005", UserRole.MEDICO, TEMP_PASSWORD);
        locked = save("Locked", "locked@example.test", "MED006", UserRole.MEDICO, TEMP_PASSWORD);
        firstLogin = save("First Login", "first@example.test", "MED007", UserRole.MEDICO, TEMP_PASSWORD);
        firstLogin.setMustChangePassword(true);
        users.saveAndFlush(firstLogin);
        passwordChange = save("Password Change", "change@example.test", "ENF002",
                UserRole.ENFERMEIRO, "OldPassword-1234");
        resetTarget = save("Reset Target", "reset@example.test", "ENF003",
                UserRole.ENFERMEIRO, "OldPassword-5678");
        inactive.setStatus(UserStatus.INACTIVE);
        users.saveAndFlush(inactive);
    }

    @Test
    @Order(1)
    void emailWithOneActiveIdentityGoesDirectlyToPassword() {
        AuthDtos.IdentifyResponse response = authService.identify("  SINGLE@example.test  ", new MockHttpSession());

        assertThat(response.selectionRequired()).isFalse();
        assertThat(response.users()).singleElement().extracting(AuthDtos.IdentityCandidate::id).isEqualTo(single.getId());
    }

    @ParameterizedTest
    @ValueSource(strings = {"single@example.test", "Single@Example.Test", "SINGLE@EXAMPLE.TEST"})
    @Order(1)
    void emailIdentificationIsCaseInsensitive(String identifier) {
        AuthDtos.IdentifyResponse response = authService.identify(identifier, new MockHttpSession());

        assertThat(response.selectionRequired()).isFalse();
        assertThat(response.users()).singleElement().extracting(AuthDtos.IdentityCandidate::id).isEqualTo(single.getId());
    }

    @Test
    @Order(1)
    void emailIdentificationFindsLegacyRowsWithIncorrectNormalizedValue() {
        jdbcTemplate.update("update app_users set email_normalized = ? where id = ?", "legacy-value", single.getId());

        AuthDtos.IdentifyResponse response = authService.identify("single@example.test", new MockHttpSession());

        assertThat(response.users()).singleElement().extracting(AuthDtos.IdentityCandidate::id).isEqualTo(single.getId());
    }

    @Test
    @Order(2)
    void sharedEmailReturnsAllActiveIdentities() {
        AuthDtos.IdentifyResponse response = authService.identify(" SHARED@EXAMPLE.TEST ", new MockHttpSession());

        assertThat(response.selectionRequired()).isTrue();
        assertThat(response.users()).extracting(AuthDtos.IdentityCandidate::id)
                .containsExactly(sharedOne.getId(), sharedTwo.getId());
    }

    @Test
    @Order(3)
    void selectedIdentityForSharedEmailDeterminesTheAuthenticatedUser() {
        HttpSession session = new MockHttpSession();
        AuthDtos.IdentifyResponse challenge = authService.identify("shared@example.test", session);

        AuthenticatedUser principal = authService.login(
                new AuthDtos.LoginRequest(challenge.challengeId(), sharedTwo.getId(), TEMP_PASSWORD), session);

        assertThat(principal.id()).isEqualTo(sharedTwo.getId());
        assertThat(principal.accessRegistration()).isEqualTo("MED003");
    }

    @Test
    @Order(4)
    void accessRegistrationCanBeUsedToLogin() {
        HttpSession session = new MockHttpSession();
        AuthDtos.IdentifyResponse challenge = authService.identify(" enf001 ", session);

        AuthenticatedUser principal = authService.login(
                new AuthDtos.LoginRequest(challenge.challengeId(), registrationLogin.getId(), TEMP_PASSWORD), session);

        assertThat(principal.role()).isEqualTo(UserRole.ENFERMEIRO);
    }

    @Test
    @Order(5)
    void incorrectPasswordIsRejectedAndCounted() {
        HttpSession session = new MockHttpSession();
        AuthDtos.IdentifyResponse challenge = authService.identify("MED004", session);

        assertThatThrownBy(() -> authService.login(
                new AuthDtos.LoginRequest(challenge.challengeId(), incorrectPassword.getId(), "bad-password"), session))
                .isInstanceOf(ResponseStatusException.class);
        assertThat(users.findById(incorrectPassword.getId()).orElseThrow().getFailedLoginAttempts()).isEqualTo(1);
        assertThat(auditEvents.findAll()).anyMatch(event -> event.getEventType() == AuthAuditEventType.LOGIN_FAILURE);
    }

    @Test
    @Order(6)
    void inactiveUserCannotStartLogin() {
        assertThatThrownBy(() -> authService.identify("inactive@example.test", new MockHttpSession()))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    @Order(6)
    void unknownEmailAndRegistrationCannotStartLogin() {
        assertThatThrownBy(() -> authService.identify("missing@example.test", new MockHttpSession()))
                .isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> authService.identify("missing-registration", new MockHttpSession()))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    @Order(7)
    void fifthInvalidPasswordLocksTheAccountTemporarily() {
        for (int attempt = 0; attempt < 5; attempt++) {
            HttpSession session = new MockHttpSession();
            AuthDtos.IdentifyResponse challenge = authService.identify("locked@example.test", session);
            assertThatThrownBy(() -> authService.login(
                    new AuthDtos.LoginRequest(challenge.challengeId(), locked.getId(), "wrong"), session))
                    .isInstanceOf(ResponseStatusException.class);
        }

        HttpSession session = new MockHttpSession();
        AuthDtos.IdentifyResponse challenge = authService.identify("locked@example.test", session);
        assertThatThrownBy(() -> authService.login(
                new AuthDtos.LoginRequest(challenge.challengeId(), locked.getId(), TEMP_PASSWORD), session))
                .isInstanceOf(ResponseStatusException.class);
        assertThat(users.findById(locked.getId()).orElseThrow().getLockedUntil()).isNotNull();
    }

    @Test
    @Order(8)
    void firstLoginPrincipalRequiresPasswordChange() {
        HttpSession session = new MockHttpSession();
        AuthDtos.IdentifyResponse challenge = authService.identify("MED007", session);

        AuthenticatedUser principal = authService.login(
                new AuthDtos.LoginRequest(challenge.challengeId(), firstLogin.getId(), TEMP_PASSWORD), session);

        assertThat(principal.mustChangePassword()).isTrue();
        assertThat(principal.getAuthorities()).extracting("authority").containsExactly("ROLE_PASSWORD_CHANGE_REQUIRED");
    }

    @Test
    @Order(9)
    void userCanChangeTheirPassword() {
        AuthenticatedUser principal = AuthenticatedUser.from(passwordChange);

        AuthenticatedUser changed = authService.changePassword(principal, "OldPassword-1234", "NewPassword-12345");

        UserEntity updated = users.findById(passwordChange.getId()).orElseThrow();
        assertThat(changed.mustChangePassword()).isFalse();
        assertThat(updated.isMustChangePassword()).isFalse();
        assertThat(passwordEncoder.matches("NewPassword-12345", updated.getPasswordHash())).isTrue();
        assertThat(passwordEncoder.matches("OldPassword-1234", updated.getPasswordHash())).isFalse();
    }

    @Test
    @Order(10)
    void adminPasswordResetReturnsTemporaryPasswordAndRequiresChange() {
        AuthDtos.TemporaryPasswordResponse reset = adminUserService.resetPassword(
                AuthenticatedUser.from(admin), resetTarget.getId());
        UserEntity updated = users.findById(resetTarget.getId()).orElseThrow();

        assertThat(updated.isMustChangePassword()).isTrue();
        assertThat(passwordEncoder.matches(reset.temporaryPassword(), updated.getPasswordHash())).isTrue();
        assertThat(passwordEncoder.matches("OldPassword-5678", updated.getPasswordHash())).isFalse();
        assertThat(auditEvents.findAll()).anyMatch(event -> event.getEventType() == AuthAuditEventType.PASSWORD_RESET_BY_ADMIN);
    }

    @Test
    @Order(11)
    void adminCanCreateDoctor() {
        AuthDtos.TemporaryPasswordResponse created = adminUserService.createUser(AuthenticatedUser.from(admin),
                createRequest("Doctor Created", "created-doctor@example.test", "MED020", UserRole.MEDICO,
                        ProfessionalType.MEDICO));

        assertThat(created.user().role()).isEqualTo(UserRole.MEDICO);
        assertThat(created.user().mustChangePassword()).isTrue();
        assertThat(passwordEncoder.matches(created.temporaryPassword(),
                users.findById(created.user().id()).orElseThrow().getPasswordHash())).isTrue();
    }

    @Test
    @Order(12)
    void adminCanCreateNurse() {
        AuthDtos.TemporaryPasswordResponse created = adminUserService.createUser(AuthenticatedUser.from(admin),
                createRequest("Nurse Created", "created-nurse@example.test", "ENF020", UserRole.ENFERMEIRO,
                        ProfessionalType.TECNICO_ENFERMAGEM));

        assertThat(created.user().role()).isEqualTo(UserRole.ENFERMEIRO);
        assertThat(created.user().professionalType()).isEqualTo(ProfessionalType.TECNICO_ENFERMAGEM);
    }

    @Test
    @Order(13)
    @WithMockUser(roles = "MEDICO")
    void doctorCannotAdministerUsers() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/admin/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(14)
    @WithMockUser(roles = "ENFERMEIRO")
    void nurseCannotAdministerUsers() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/admin/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(15)
    @WithMockUser(roles = "ADMIN")
    void adminCanAccessAllCurrentModules() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/admin/users"))
                .andExpect(status().isOk());
        mockMvc.perform(MockMvcRequestBuilders.get("/api/admin/audit"))
                .andExpect(status().isOk());
        mockMvc.perform(MockMvcRequestBuilders.get("/api/exams"))
                .andExpect(status().isOk());
        mockMvc.perform(MockMvcRequestBuilders.get("/api/attendances"))
                .andExpect(status().isOk());
    }

    @Test
    @Order(16)
    void duplicateEmailIsAllowedAcrossDistinctUsers() {
        AuthDtos.TemporaryPasswordResponse created = adminUserService.createUser(AuthenticatedUser.from(admin),
                createRequest("Shared Email Nurse", "shared@example.test", "ENF021", UserRole.ENFERMEIRO,
                        ProfessionalType.ENFERMEIRO));

        assertThat(users.findAllByEmailIdentifier("shared@example.test"))
                .filteredOn(user -> user.getStatus() == UserStatus.ACTIVE)
                .hasSize(3);
        assertThat(created.user().accessRegistration()).isEqualTo("ENF021");
    }

    @Test
    @Order(17)
    void duplicateAccessRegistrationIsRejected() {
        assertThatThrownBy(() -> adminUserService.createUser(AuthenticatedUser.from(admin),
                createRequest("Duplicate Registration", "another@example.test", "MED001", UserRole.MEDICO,
                        ProfessionalType.MEDICO)))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    @Order(18)
    void loginEndpointRequiresCsrfAndIsPublicToUnauthenticatedUsers() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/auth/identify")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identifier\":\"single@example.test\"}"))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.selectionRequired").value(false));
    }

    @Test
    @Order(18)
    void csrfIdentifyLoginAndCurrentUserFlowWorksWithEmail() throws Exception {
        MvcResult csrfResult = mockMvc.perform(MockMvcRequestBuilders.get("/api/auth/csrf"))
                .andExpect(status().isOk())
                .andReturn();
        MockHttpSession session = (MockHttpSession) csrfResult.getRequest().getSession(false);
        String csrfToken = JsonPath.read(csrfResult.getResponse().getContentAsString(), "$.token");

        MvcResult identifyResult = mockMvc.perform(MockMvcRequestBuilders.post("/api/auth/identify")
                        .session(session)
                        .header("X-CSRF-TOKEN", csrfToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identifier\":\" single@example.test \"}"))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.selectionRequired").value(false))
                .andReturn();

        String challengeId = JsonPath.read(identifyResult.getResponse().getContentAsString(), "$.challengeId");
        mockMvc.perform(MockMvcRequestBuilders.post("/api/auth/login")
                        .session(session)
                        .header("X-CSRF-TOKEN", csrfToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"challengeId\":\"" + challengeId + "\",\"userId\":" + single.getId()
                                + ",\"password\":\"" + TEMP_PASSWORD + "\"}"))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.user.accessRegistration").value("MED001"));

        mockMvc.perform(MockMvcRequestBuilders.get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.accessRegistration").value("MED001"));
    }

    @Test
    @Order(18)
    void corsPreflightAllowsTheCsrfHeaderUsedByTheFrontend() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.options("/api/auth/identify")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "content-type,x-csrf-token"))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.header().exists("Access-Control-Allow-Headers"));
    }

    @Test
    @Order(19)
    void examEndpointsRejectAnonymousRequests() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/api/exams"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @Order(20)
    @WithMockUser(roles = "MEDICO")
    void doctorCannotWriteNursingAttendanceData() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.patch("/api/attendances/1/nursing")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(21)
    @WithMockUser(roles = "ENFERMEIRO")
    void nurseCannotWriteMedicalAttendanceData() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.patch("/api/attendances/1/medical")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(22)
    void firstLoginSessionCannotAccessExamsBeforePasswordChange() throws Exception {
        AuthenticatedUser principal = AuthenticatedUser.from(firstLogin);
        UsernamePasswordAuthenticationToken authentication = UsernamePasswordAuthenticationToken.authenticated(
                principal, null, principal.getAuthorities());

        mockMvc.perform(MockMvcRequestBuilders.get("/api/exams").with(authentication(authentication)))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(23)
    void csrfIsRequiredForPublicLoginMutation() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/api/auth/identify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"identifier\":\"single@example.test\"}"))
                .andExpect(status().isForbidden());
    }

    private UserEntity save(String name, String email, String registration, UserRole role, String password) {
        UserEntity user = new UserEntity(name, email, email.toLowerCase(), registration, role,
                role == UserRole.ADMIN ? ProfessionalType.ADMIN
                        : role == UserRole.MEDICO ? ProfessionalType.MEDICO : ProfessionalType.ENFERMEIRO,
                null, null, passwordEncoder.encode(password), "TEST");
        user.setMustChangePassword(false);
        return users.saveAndFlush(user);
    }

    private AuthDtos.CreateUserRequest createRequest(String name, String email, String registration,
                                                     UserRole role, ProfessionalType professionalType) {
        return new AuthDtos.CreateUserRequest(name, email, registration, role, professionalType, null, null);
    }
}
