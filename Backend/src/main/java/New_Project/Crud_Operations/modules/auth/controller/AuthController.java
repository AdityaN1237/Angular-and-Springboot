package New_Project.Crud_Operations.modules.auth.controller;

import New_Project.Crud_Operations.modules.auth.service.AuthService;
import New_Project.Crud_Operations.modules.user.model.User;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Validated
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    public static record SignupRequest(
            @NotBlank @Pattern(regexp = "^[A-Za-z]+$", message = "First name must contain only letters") String firstName,
            @NotBlank @Pattern(regexp = "^[A-Za-z]+$", message = "Last name must contain only letters") String lastName,
            @NotBlank @Email(message = "Email must be valid") String email,
            @NotBlank @Pattern(regexp = "^[0-9]{10}$", message = "Mobile number must be 10 digits") String mobileNo,
            @NotBlank @Pattern(regexp = "^(?=.*[A-Z])(?=.*\\d)(?=.*\\W).{8,}$",
                    message = "Password must be min 8 chars, have one uppercase, one number and one special char") String password,
            @NotBlank String confirmPassword
    ) {}

    @PostMapping("/signup")
public ResponseEntity<?> signup(@Valid @RequestBody SignupRequest req) {
    try {
        User u = authService.signup(
                req.firstName(), req.lastName(),
                req.email(), req.mobileNo(),
                req.password(), req.confirmPassword()
        );

        // ✅ Only return user info, no tokens
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "id", u.getId(),
                "firstName", u.getFirstName(),
                "lastName", u.getLastName(),
                "email", u.getEmail(),
                "mobileNo", u.getMobileNo(),
                "role", u.getRole(),
                "message", "User registered successfully"
        ));

    } catch (IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", ex.getMessage()));
    } catch (Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Something went wrong", "details", ex.getMessage()));
    }
}


    public static record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {}

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        try {
            var resp = authService.login(req.email(), req.password());
            return ResponseEntity.ok(resp);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Something went wrong", "details", ex.getMessage()));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Missing Bearer token"));
        }
        String token = authHeader.substring(7);
        try {
            authService.logout(token);
            return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Something went wrong", "details", ex.getMessage()));
        }
    }
}
