package New_Project.Crud_Operations.modules.user.controller;

import New_Project.Crud_Operations.modules.user.model.User;
import New_Project.Crud_Operations.modules.user.service.UserService;
import New_Project.Crud_Operations.modules.user.model.AddMemberRequest;
import New_Project.Crud_Operations.modules.user.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final UserRepository userRepository;

    public UserController(UserService userService, UserRepository userRepository) {
        this.userService = userService;
        this.userRepository = userRepository;
    }

    @GetMapping("/users-under-role")
    public ResponseEntity<?> getUsersBasedOnRole() {

        // Get authenticated user from SecurityContext
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        String email = auth.getName();
        User requester = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        List<User> usersToReturn = new ArrayList<>();

        switch (requester.getRole()) {
            case ADMIN:
                // Admin sees all MANAGERs + TEAM_MEMBERs
                usersToReturn.addAll(userRepository.findByRole(User.Role.MANAGER));
                usersToReturn.addAll(userRepository.findByRole(User.Role.TEAM_MEMBER));
                break;

            case MANAGER:
                // Manager sees only TEAM_MEMBERs reporting to them
                usersToReturn.addAll(
                        userRepository.findByRoleAndReportingManagerId(User.Role.TEAM_MEMBER, requester.getId()));
                break;

            default:
                return ResponseEntity.status(403).body(Map.of("error", "Access denied"));
        }

        List<UserResponse> dtoList = usersToReturn.stream()
                .map(UserResponse::new)
                .toList();
        return ResponseEntity.ok(dtoList);

    }

    // ✅ DTO class inside controller (no need for extra file)
    public static class UserResponse {
        public Long id;
        public String firstName;
        public String lastName;
        public String email;
        public String mobileNo;
        public String role;
        public Long reportingManagerId;

        public UserResponse(User user) {
            this.id = user.getId();
            this.firstName = user.getFirstName();
            this.lastName = user.getLastName();
            this.email = user.getEmail();
            this.mobileNo = user.getMobileNo();
            this.role = user.getRole().name();
            this.reportingManagerId = user.getReportingManager() != null ? user.getReportingManager().getId() : null;
        }
    }

    @PostMapping("/{userId}/add-member")
    public ResponseEntity<UserResponse> addMember(@PathVariable Long userId,
            @Valid @RequestBody AddMemberRequest request) {
        User loggedInUser = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Logged in user not found"));

        User newUser = userService.addMember(loggedInUser, request);
        return ResponseEntity.ok(new UserResponse(newUser));
    }

    @GetMapping("/dashboard-stats")
    public ResponseEntity<Map<String, Long>> getDashboardStats() {
        // Get count of all users
        long totalUsers = userRepository.count();

        // Get count of ADMINs
        long adminCount = userRepository.countByRole(User.Role.ADMIN);

        // Get count of MANAGERs
        long managerCount = userRepository.countByRole(User.Role.MANAGER);

        // Get count of TEAM_MEMBERs
        long teamMemberCount = userRepository.countByRole(User.Role.TEAM_MEMBER);

        // Prepare the response
        Map<String, Long> stats = new HashMap<>();
        stats.put("totalUsers", totalUsers);
        stats.put("adminCount", adminCount); // Adding admin count
        stats.put("managerCount", managerCount);
        stats.put("teamMemberCount", teamMemberCount);

        return ResponseEntity.ok(stats);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserProfile(@PathVariable Long id) {
        // Fetch the user by ID
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // Return user data as a response DTO
        return ResponseEntity.ok(new UserResponse(user));
    }

    // ✅ Error Handlers
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("error", "Bad Request");
        body.put("message", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleException(Exception ex) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now());
        body.put("error", "Internal Server Error");
        body.put("message", ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}
