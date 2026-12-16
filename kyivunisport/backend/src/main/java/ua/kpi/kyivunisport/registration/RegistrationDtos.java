package ua.kpi.kyivunisport.registration;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** DTO модуля Registration. Публічні DTO не містять номерів студентських квитків і медичних даних (NFR-04). */
public final class RegistrationDtos {
    private RegistrationDtos() {}

    public record CreateTeamRequest(@NotBlank String name, @NotBlank String university, String coachName) {}

    public record TeamDto(Long id, String name, String university, String coachName) {
        public static TeamDto from(Team t) {
            return new TeamDto(t.getId(), t.getName(), t.getUniversity(), t.getCoachName());
        }
    }

    public record CreatePlayerRequest(@NotBlank String fullName, String faculty, @NotBlank String studentCardNo,
                                      @Min(1) @Max(99) int shirtNumber, String playingPosition) {}

    /** Повна картка: лише для тренера та організатора. */
    public record PlayerDto(Long id, String fullName, String faculty, String studentCardNo, int shirtNumber,
                            String playingPosition, boolean hasStudentCardScan, boolean hasMedicalCertificate,
                            boolean medicalCleared) {
        public static PlayerDto from(Player p) {
            return new PlayerDto(p.getId(), p.getFullName(), p.getFaculty(), p.getStudentCardNo(),
                    p.getShirtNumber(), p.getPlayingPosition(), p.getStudentCardScan() != null,
                    p.getMedicalCertificate() != null, p.isMedicalCleared());
        }
    }

    /** Публічна картка для гостей. */
    public record PlayerPublicDto(Long id, String fullName, int shirtNumber, String playingPosition) {
        public static PlayerPublicDto from(Player p) {
            return new PlayerPublicDto(p.getId(), p.getFullName(), p.getShirtNumber(), p.getPlayingPosition());
        }
    }

    public record CreateApplicationRequest(@NotNull Long teamId, @NotNull Long tournamentId) {}

    public record ApplicationDto(Long id, Long teamId, String teamName, Long tournamentId,
                                 ApplicationStatus status, String moderatorComment) {
        public static ApplicationDto from(TeamApplication a) {
            return new ApplicationDto(a.getId(), a.getTeam().getId(), a.getTeam().getName(),
                    a.getTournamentId(), a.getStatus(), a.getModeratorComment());
        }
    }
}
