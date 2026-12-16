package ua.kpi.kyivunisport.auth;

/** Абстракція видачі та перевірки токенів (DIP): решта коду не знає, що саме використовується, JWT чи щось інше. */
public interface TokenService {
    String issue(String subject, Role role);

    /** @throws RuntimeException якщо токен недійсний або прострочений */
    TokenClaims parse(String token);
}
