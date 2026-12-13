package ua.kpi.kyivunisport.standings;

/** Подія «таблицю турніру змінено»: після коміту транзакції скидає кеш. */
public record StandingsChangedEvent(Long tournamentId) {}
