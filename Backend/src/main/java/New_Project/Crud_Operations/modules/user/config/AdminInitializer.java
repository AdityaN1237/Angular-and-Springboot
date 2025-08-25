package New_Project.Crud_Operations.modules.user.config;

import New_Project.Crud_Operations.modules.user.model.User;
import New_Project.Crud_Operations.modules.user.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminInitializer {

    @Bean
    CommandLineRunner init(UserRepository userRepo, PasswordEncoder encoder) {
        return args -> {
            // If no Admin exists, create one
            if (userRepo.findByEmail("aditya17103@gmail.com").isEmpty()) {
                String hash = encoder.encode("Aditya@123");
                User admin = new User(
                        "Aditya",
                        "Nikam",
                        "aditya17103@gmail.com",
                        "7040001132",
                        hash,
                        hash,
                        User.Role.ADMIN
                );
                userRepo.save(admin);
                System.out.println("✅ Super Admin created: email=aaditya17103@gmail.com, password=Aditya@123");
            }
        };
    }
}
