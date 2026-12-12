package ua.kpi.kyivunisport.match;

import java.time.LocalDateTime;

public record MatchDto(Long id, String stage, String homeTeam, String awayTeam,
                       String venue, LocalDateTime startsAt, MatchStatus status) {
    public static MatchDto from(Match m) {
        return new MatchDto(m.getId(), m.getStage(), m.getHomeTeam().getName(), m.getAwayTeam().getName(),
                m.getVenue().getName(), m.getStartsAt(), m.getStatus());
    }
}
