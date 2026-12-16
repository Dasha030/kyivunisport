package ua.kpi.kyivunisport.auth;

public record LoginResponse(String token, Role role) {}
