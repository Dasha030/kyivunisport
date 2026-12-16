package ua.kpi.kyivunisport.auth;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Реєстрація користувачів організатором (тренери, судді, гравці). Пароль зберігається як BCrypt-хеш (NFR-04). */
@Service
public class UserService {
    private final AppUserRepository users;
    private final PasswordEncoder encoder;

    public UserService(AppUserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    @Transactional
    public UserDto create(CreateUserRequest request) {
        if (users.findByEmail(request.email()).isPresent()) {
            throw new IllegalArgumentException("Користувач із такою поштою вже існує");
        }
        AppUser saved = users.save(new AppUser(request.email(), encoder.encode(request.password()), request.role()));
        return new UserDto(saved.getId(), saved.getEmail(), saved.getRole());
    }
}
