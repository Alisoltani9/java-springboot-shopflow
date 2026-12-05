package soltani.code.shopflow.service;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import soltani.code.shopflow.dto.LoginRequest;
import soltani.code.shopflow.dto.RegisterRequest;
import soltani.code.shopflow.entity.User;
import soltani.code.shopflow.repository.UserRepository;
import soltani.code.shopflow.security.JwtUtil;

import java.util.Map;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public UserService(UserRepository userRepository,
                       BCryptPasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil)
    {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public Long findUserIdByUsername(String username)
    {
        return userRepository.findByUsername(username).orElseThrow().getId();
    }


    public ResponseEntity<Map<String, String>> login(LoginRequest request) {
        Optional<User> selectedUser = userRepository.findByUsername(request.getUsername());

        // Same message for "unknown user" and "wrong password" so attackers can't find valid usernames
        if (selectedUser.isEmpty()
                || !passwordEncoder.matches(request.getPassword(), selectedUser.get().getPassword()))
        {
            return ResponseEntity.status(401).body(Map.of("error", "invalid username or password"));
        }

        String token = jwtUtil.generateToken(
                selectedUser.get().getUsername()
                ,selectedUser.get().getRole());
        return ResponseEntity.ok(Map.of("token", token));
    }

    public User register(RegisterRequest request) {
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        // Never trust a role sent by the client: self-registered users are always USER.
        // Admins are created by hand in the database.
        user.setRole("USER");
        return userRepository.save(user);
    }
}
