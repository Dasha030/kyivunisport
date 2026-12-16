package ua.kpi.kyivunisport.match;

import java.time.LocalDateTime;
import java.util.List;

public record MatchDto(Long id, Long tournamentId, String stage, String homeTeam, String awayTeam,
                       String venue, LocalDateTime startsAt, MatchStatus status, List<SetDto> sets) {

    public record SetDto(int setNo, int homePoints, int awayPoints) {}

    public static MatchDto from(Match m) {
        return new MatchDto(m.getId(), m.getTournamentId(), m.getStage(), m.getHomeTeam().getName(),
                m.getAwayTeam().getName(), m.getVenue().getName(), m.getStartsAt(), m.getStatus(),
                m.getSets().stream()
                        .map(s -> new SetDto(s.getSetNo(), s.getHomePoints(), s.getAwayPoints()))
                        .toList());
    }
}
