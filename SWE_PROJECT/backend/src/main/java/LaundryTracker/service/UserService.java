package LaundryTracker.service;

import LaundryTracker.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private UserRepository userRepository;
    private BCryptPasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    public String registerUser(String name, String email, String password) {

        if (userRepository.emailExists(email)) {
            return "Email is already registered";
        }

        String passwordHash = passwordEncoder.encode(password);

        userRepository.addUser(name, email, passwordHash);

        return "User registered successfully";
    }

    public String loginUser(String email, String password) {

        String passwordHash = userRepository.getPasswordHash(email);

        if (passwordHash == null) {
            return "Email not found";
        }

        if (passwordEncoder.matches(password, passwordHash)) {
            return "Login successful";
        }

        return "Incorrect password";
    }

    public int getUserId(String email) {
        return userRepository.getUserId(email);
    }
}
