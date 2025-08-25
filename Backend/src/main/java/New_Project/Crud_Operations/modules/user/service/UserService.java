package New_Project.Crud_Operations.modules.user.service;

import New_Project.Crud_Operations.modules.user.model.User;
import New_Project.Crud_Operations.modules.user.model.AddMemberRequest;
import New_Project.Crud_Operations.modules.user.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
public User addMember(User loggedInUser, AddMemberRequest request) {
    // role-based restrictions
    if (loggedInUser.getRole() == User.Role.ADMIN) {
        if (request.getRole() != User.Role.MANAGER && request.getRole() != User.Role.TEAM_MEMBER) {
            throw new IllegalArgumentException("Admin can only add MANAGER or TEAM_MEMBER");
        }
    } else if (loggedInUser.getRole() == User.Role.MANAGER) {
        if (request.getRole() != User.Role.TEAM_MEMBER) {
            throw new IllegalArgumentException("Manager can only add TEAM_MEMBER");
        }
    } else {
        throw new IllegalArgumentException("Team members cannot add users");
    }

    // check password match
    if (!request.getPassword().equals(request.getConfirmPassword())) {
        throw new IllegalArgumentException("Passwords do not match");
    }

    // check duplicate email/mobile
    if (userRepository.existsByEmail(request.getEmail())) {
        throw new IllegalArgumentException("Email already exists");
    }
    if (userRepository.existsByMobileNo(request.getMobileNo())) {
        throw new IllegalArgumentException("Mobile number already exists");
    }

    // create new user
    User newUser = new User();
    newUser.setFirstName(request.getFirstName());
    newUser.setLastName(request.getLastName());
    newUser.setEmail(request.getEmail());
    newUser.setMobileNo(request.getMobileNo());
    newUser.setPassword(passwordEncoder.encode(request.getPassword()));
    newUser.setConfirmPassword(passwordEncoder.encode(request.getConfirmPassword()));
    newUser.setRole(request.getRole());

    // ✅ Reporting manager logic
    if (request.getReportingManagerId() != null) {
        User reportingManager = userRepository.findById(request.getReportingManagerId())
                .orElseThrow(() -> new IllegalArgumentException("Reporting manager not found"));

        if (loggedInUser.getRole() == User.Role.ADMIN) {
            // Admin can assign ANY reporting manager (including himself)
            newUser.setReportingManager(reportingManager);

        } else if (loggedInUser.getRole() == User.Role.MANAGER) {
            // Manager can only assign Admin or himself
            if (!(reportingManager.getId().equals(loggedInUser.getId())
                    || reportingManager.getRole() == User.Role.ADMIN)) {
                throw new IllegalArgumentException("Manager can only assign Admin or himself as reporting manager");
            }
            newUser.setReportingManager(reportingManager);
        }
    } else {
        // If no reportingManagerId provided
        if (loggedInUser.getRole() == User.Role.MANAGER) {
            newUser.setReportingManager(loggedInUser); // default to himself
        } else if (loggedInUser.getRole() == User.Role.ADMIN) {
            newUser.setReportingManager(null); // Admin may leave blank
        }
    }

    return userRepository.save(newUser);
}

}
