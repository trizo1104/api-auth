package clonetrello.apiauth.auth.usecase;

import clonetrello.apiauth.auth.entity.UserEntity;
import clonetrello.apiauth.auth.repository.UserRepository;
import clonetrello.apiauth.auth.service.JwtService;
import com.trizo1104.auth.proto.LoginResponse;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class LoginUseCase {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public LoginUseCase(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResponse login(String email, String password) {
        UserEntity user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("Email or password is incorrect"));



        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new BadCredentialsException("Email or password is incorrect");
        }

        if (!"ACTIVE".equals(user.getStatus())) {
            throw new DisabledException("User is not active");
        }

        String token = jwtService.generateToken(user);

        return LoginResponse.newBuilder()
                .setSuccess(true)
                .setMessage("Login success")
                .setAccessToken(token)
                .build();
    }
}