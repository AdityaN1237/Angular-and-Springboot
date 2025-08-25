package New_Project.Crud_Operations.modules.auth.repository;

import New_Project.Crud_Operations.modules.auth.model.BlacklistedAccessToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BlacklistedAccessTokenRepository extends JpaRepository<BlacklistedAccessToken, Long> {
    Optional<BlacklistedAccessToken> findByToken(String token);
}
