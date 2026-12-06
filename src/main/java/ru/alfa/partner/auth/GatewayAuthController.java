package ru.alfa.partner.auth;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;

/**
 * Demonstrates the BFF (Backend-for-Frontend) OAuth2 cookie flow:
 * browser receives only an HttpOnly + Secure + SameSite=Lax SESSION_ID cookie, never the raw JWT.
 */
@RestController
@RequestMapping("/auth")
public class GatewayAuthController {

    private static final String COOKIE_NAME = "SESSION_ID";

    private final OAuthSessionService sessionService;

    public GatewayAuthController(OAuthSessionService sessionService) {
        this.sessionService = sessionService;
    }

    @PostMapping("/callback")
    public ResponseEntity<String> oauthCallback(@RequestParam String code) {
        String sessionId = sessionService.loginWithOAuthCode(code);

        ResponseCookie cookie = ResponseCookie.from(COOKIE_NAME, sessionId)
                .httpOnly(true)
                .secure(true)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofMinutes(30))
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body("Login successful. Opaque SESSION_ID issued in HttpOnly Secure cookie.");
    }

    @GetMapping("/me")
    public String currentUser(@CookieValue(name = COOKIE_NAME, required = false) String sessionId) {
        String jwt = sessionService.resolveJwt(sessionId);
        if (jwt == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Missing or expired session");
        }
        return "Authenticated! Resolved hidden bank JWT from Redis: " + jwt;
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(@CookieValue(name = COOKIE_NAME, required = false) String sessionId) {
        sessionService.logout(sessionId);

        ResponseCookie expiredCookie = ResponseCookie.from(COOKIE_NAME, "")
                .httpOnly(true)
                .secure(true)
                .sameSite("Lax")
                .path("/")
                .maxAge(0)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, expiredCookie.toString())
                .body("Logged out. Session removed from Redis.");
    }
}
