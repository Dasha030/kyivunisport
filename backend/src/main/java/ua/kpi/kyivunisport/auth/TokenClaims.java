package ua.kpi.kyivunisport.auth;

public record TokenClaims(String subject, Role role) {}
