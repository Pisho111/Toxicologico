package br.com.occupational.exams.auth;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    @GetMapping("/users")
    public List<AuthDtos.UserView> listUsers() {
        return adminUserService.listUsers();
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthDtos.TemporaryPasswordResponse createUser(
            @AuthenticationPrincipal AuthenticatedUser actor,
            @Valid @RequestBody AuthDtos.CreateUserRequest request) {
        return adminUserService.createUser(actor, request);
    }

    @PutMapping("/users/{id}")
    public AuthDtos.UserView updateUser(@AuthenticationPrincipal AuthenticatedUser actor,
                                        @PathVariable Long id,
                                        @Valid @RequestBody AuthDtos.UpdateUserRequest request) {
        return adminUserService.updateUser(actor, id, request);
    }

    @PatchMapping("/users/{id}/reset-password")
    public AuthDtos.TemporaryPasswordResponse resetPassword(@AuthenticationPrincipal AuthenticatedUser actor,
                                                            @PathVariable Long id) {
        return adminUserService.resetPassword(actor, id);
    }

    @GetMapping("/audit")
    public Page<AuthDtos.AuditEventView> audit(Pageable pageable) {
        return adminUserService.listAudit(pageable);
    }
}