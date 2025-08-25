package New_Project.Crud_Operations.modules.auth.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "blacklisted_access_tokens", indexes = {
        @Index(columnList = "token", name = "idx_blacklisted_access_token", unique = true)
})
public class BlacklistedAccessToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 512)
    private String token;

    @Column(nullable = false)
    private Instant expiryDate;

    public BlacklistedAccessToken() {}
    public BlacklistedAccessToken(String token, Instant expiryDate) {
        this.token = token;
        this.expiryDate = expiryDate;
    }

    public Long getId() { return id; }
    public String getToken() { return token; }
    public Instant getExpiryDate() { return expiryDate; }
}
