package br.com.occupational.exams.auth;

import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/csrf")
    public AuthDtos.CsrfResponse csrf(CsrfToken csrfToken) {
        return new AuthDtos.CsrfResponse(csrfToken.getToken());
    }

    @PostMapping("/identify")
    public AuthDtos.IdentifyResponse identify(@Valid @RequestBody AuthDtos.IdentifyRequest request,
                                              HttpSession session) {
        return authService.identify(request.identifier(), session);
    }

    @PostMapping("/login")
    public AuthDtos.LoginResponse login(@Valid @RequestBody AuthDtos.LoginRequest request,
                                        HttpSession session, HttpServletRequest httpRequest) {
        AuthenticatedUser principal = authService.login(request, session);
        httpRequest.changeSessionId();
        authenticateSession(principal, session);
        return new AuthDtos.LoginResponse(authService.currentUser(principal));
    }

    @GetMapping("/me")
    public AuthDtos.UserView currentUser(@AuthenticationPrincipal AuthenticatedUser principal) {
        return authService.currentUser(requirePrincipal(principal));
    }

    @PostMapping("/password")
    public AuthDtos.UserView changePassword(@AuthenticationPrincipal AuthenticatedUser principal,
                                            @Valid @RequestBody AuthDtos.ChangePasswordRequest request,
                                            HttpSession session) {
        AuthenticatedUser updated = authService.changePassword(requirePrincipal(principal),
                request.currentPassword(), request.newPassword());
        authenticateSession(updated, session);
        return authService.currentUser(updated);
    }

    private void authenticateSession(AuthenticatedUser principal, HttpSession session) {
        Authentication authentication = UsernamePasswordAuthenticationToken.authenticated(
                principal, null, principal.getAuthorities());
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);
    }

    private AuthenticatedUser requirePrincipal(AuthenticatedUser principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return principal;
    }
}