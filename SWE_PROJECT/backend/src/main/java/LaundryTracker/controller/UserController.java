package LaundryTracker.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import LaundryTracker.service.UserService;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost")
@RestController
@RequestMapping("/api/users")
public class UserController {

    private UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public String registerUser(@RequestBody UserRequest request) {

        return userService.registerUser(
            request.getName(),
            request.getEmail(),
            request.getPassword()
        );
    }

    @PostMapping("/login")
    public LoginResponse loginUser(@RequestBody UserRequest request) {

        String result = userService.loginUser(
            request.getEmail(),
            request.getPassword()
        );

        if (result.equals("Login successful")) {
            int userId = userService.getUserId(request.getEmail());
            return new LoginResponse(result, userId);
        }

        return new LoginResponse(result, -1);
    }

    public static class UserRequest {

        private String name;
        private String email;
        private String password;

        public String getName() {
            return name;
        }

        public String getEmail() {
            return email;
        }

        public String getPassword() {
            return password;
        }

        public void setName(String name) {
            this.name = name;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }

    public static class LoginResponse {
        private String message;
        private int userId;

        public LoginResponse(String message, int userId) {
            this.message = message;
            this.userId = userId;
        }

        public String getMessage() {
            return message;
        }

        public int getUserId() {
            return userId;
        }
    }
}
