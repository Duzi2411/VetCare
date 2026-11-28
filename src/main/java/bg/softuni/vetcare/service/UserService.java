package bg.softuni.vetcare.service;

import bg.softuni.vetcare.dto.ChangePasswordDTO;
import bg.softuni.vetcare.dto.UpdateProfileDTO;
import bg.softuni.vetcare.entity.User;
import bg.softuni.vetcare.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UserService {

    private static final Logger logger =
            LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User register(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new IllegalArgumentException("Имейлът вече е регистриран.");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));

        User savedUser = userRepository.save(user);
        logger.info("New user registered: {}", savedUser.getEmail());

        return savedUser;
    }

    @Transactional
    public void updateProfile(UUID userId, UpdateProfileDTO dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Потребителят не е намерен."));

        if (!user.getEmail().equalsIgnoreCase(dto.email())
                && userRepository.existsByEmail(dto.email())) {
            throw new IllegalArgumentException("Този имейл вече се използва.");
        }

        user.setFirstName(dto.firstName());
        user.setLastName(dto.lastName());
        user.setEmail(dto.email());

        userRepository.save(user);
        logger.info("Profile updated for user ID: {}", userId);
    }

    @Transactional
    public void changePassword(UUID userId, ChangePasswordDTO dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Потребителят не е намерен."));

        if (!passwordEncoder.matches(dto.oldPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Старата парола е неправилна.");
        }

        if (!dto.newPassword().equals(dto.confirmPassword())) {
            throw new IllegalArgumentException("Новите пароли не съвпадат.");
        }

        if (passwordEncoder.matches(dto.newPassword(), user.getPassword())) {
            throw new IllegalArgumentException(
                    "Новата парола трябва да е различна от старата.");
        }

        user.setPassword(passwordEncoder.encode(dto.newPassword()));
        userRepository.save(user);

        logger.info("Password changed for user ID: {}", userId);
    }

}