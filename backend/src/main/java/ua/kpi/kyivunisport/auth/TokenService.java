package ua.kpi.kyivunisport.auth;

/** Абстракція видачі токенів (DIP): AuthService не знає, що саме використовується, JWT чи щось інше. */
public interface TokenService {
    String issue(String subject, Role role);
    String subjectOf(String token);
}
