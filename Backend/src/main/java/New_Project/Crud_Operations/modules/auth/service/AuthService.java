package New_Project.Crud_Operations.modules.auth.service;

import New_Project.Crud_Operations.modules.auth.model.BlacklistedAccessToken;
import New_Project.Crud_Operations.modules.auth.model.RefreshToken;
import New_Project.Crud_Operations.modules.auth.repository.BlacklistedAccessTokenRepository;
import New_Project.Crud_Operations.modules.auth.repository.RefreshTokenRepository;
import New_Project.Crud_Operations.modules.auth.security.JwtUtil;
import New_Project.Crud_Operations.modules.user.model.User;
import New_Project.Crud_Operations.modules.user.repository.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
public class AuthService {
    private final UserRepository userRepo;
    private final RefreshTokenRepository refreshTokenRepo;
    private final BlacklistedAccessTokenRepository blacklistRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    public AuthService(UserRepository userRepo,
            RefreshTokenRepository refreshTokenRepo,
            BlacklistedAccessTokenRepository blacklistRepo,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil,
            AuthenticationManager authenticationManager) {
        this.userRepo = userRepo;
        this.refreshTokenRepo = refreshTokenRepo;
        this.blacklistRepo = blacklistRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.authenticationManager = authenticationManager;
    }

    @Transactional
    public User signup(String firstName, String lastName, String email, String mobileNo, String rawPassword,
            String rawConfirmPassword) {
        if (userRepo.existsByEmail(email.toLowerCase())) {
            throw new IllegalArgumentException("Email already in use");
        }
        if (userRepo.existsByMobileNo(mobileNo)) {
            throw new IllegalArgumentException("Mobile number already in use");
        }
        if (!rawPassword.equals(rawConfirmPassword)) {
            throw new IllegalArgumentException("Passwords do not match");
        }

        String hash = passwordEncoder.encode(rawPassword);
        User u = new User(firstName, lastName, email.toLowerCase(), mobileNo, hash, hash, User.Role.TEAM_MEMBER);
        return userRepo.save(u);
    }

    public AuthResponse login(String email, String password) {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        User user = userRepo.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return generateTokens(user);
    }

    public AuthResponse generateTokens(User user) {
        String access = jwtUtil.generateAccessToken(user.getEmail(), user.getId());
        String refresh = jwtUtil.generateRefreshToken(user.getEmail(), user.getId());

        // Save refresh token
        Date refreshExp = jwtUtil.getExpiryDateFromToken(refresh);
        RefreshToken r = new RefreshToken(refresh, user.getId(), refreshExp.toInstant());
        refreshTokenRepo.deleteByUserId(user.getId());
        refreshTokenRepo.save(r);

        // ❌ Do NOT add access token to blacklist on login
        // Access token is valid by default. It only gets blacklisted on logout.

        return new AuthResponse(user.getId(), user.getRole(), access, refresh);
    }

    @Transactional
    public void logout(String accessToken) {
        try {
            Jws<Claims> claims = jwtUtil.parseClaims(accessToken);
            Date exp = claims.getBody().getExpiration();
            Long uid = claims.getBody().get("uid", Long.class);

            if (uid != null) {
                refreshTokenRepo.deleteByUserId(uid);
            }

            // Only insert if the token is not already blacklisted
            if (!blacklistRepo.findByToken(accessToken).isPresent()) {
                BlacklistedAccessToken black = new BlacklistedAccessToken(accessToken, exp.toInstant());
                blacklistRepo.save(black);
            }

        } catch (JwtException e) {
            throw new IllegalArgumentException("Invalid access token");
        }
    }

    public boolean isAccessTokenBlacklisted(String token) {
        return blacklistRepo.findByToken(token).isPresent();
    }

    public static class AuthResponse {
        private Long id;
        private User.Role role;
        private String accessToken;
        private String refreshToken;

        public AuthResponse(Long id, User.Role role, String accessToken, String refreshToken) {
            this.id = id;
            this.role = role;
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
        }

        public Long getId() {
            return id;
        }

        public User.Role getRole() {
            return role;
        }

        public String getAccessToken() {
            return accessToken;
        }

        public String getRefreshToken() {
            return refreshToken;
        }
    }
}
