package New_Project.Crud_Operations.modules.user.repository;

import New_Project.Crud_Operations.modules.user.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findById(Long id);

    boolean existsByEmail(String email);
    boolean existsByMobileNo(String mobileNo);

    List<User> findByRole(User.Role role);
    List<User> findByRoleAndReportingManagerId(User.Role role, Long reportingManagerId);
    long countByRole(User.Role role);

}
