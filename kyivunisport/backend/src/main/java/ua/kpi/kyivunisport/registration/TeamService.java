package ua.kpi.kyivunisport.registration;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ua.kpi.kyivunisport.registration.RegistrationDtos.*;

import java.util.List;

/** FR-03, FR-04: команди та картки гравців, завантаження документів. */
@Service
public class TeamService {
    private final TeamRepository teams;
    private final PlayerRepository players;
    private final DocumentStorage storage;

    public TeamService(TeamRepository teams, PlayerRepository players, DocumentStorage storage) {
        this.teams = teams;
        this.players = players;
        this.storage = storage;
    }

    @Transactional
    public TeamDto createTeam(CreateTeamRequest r) {
        return TeamDto.from(teams.save(new Team(r.name(), r.university(), r.coachName())));
    }

    @Transactional(readOnly = true)
    public List<TeamDto> listTeams() {
        return teams.findAll().stream().map(TeamDto::from).toList();
    }

    @Transactional
    public PlayerDto addPlayer(Long teamId, CreatePlayerRequest r) {
        Team team = loadTeam(teamId);
        if (players.countByTeamId(teamId) >= TeamApplication.MAX_PLAYERS) {
            throw new IllegalStateException("У команді не може бути більше " + TeamApplication.MAX_PLAYERS + " гравців");
        }
        Player player = new Player(team, r.fullName(), r.studentCardNo(), r.shirtNumber());
        player.describe(r.faculty(), r.playingPosition());
        return PlayerDto.from(players.save(player));
    }

    @Transactional(readOnly = true)
    public List<PlayerDto> listPlayers(Long teamId) {
        return players.findByTeamId(teamId).stream().map(PlayerDto::from).toList();
    }

    @Transactional(readOnly = true)
    public List<PlayerPublicDto> listPublicPlayers(Long teamId) {
        return players.findByTeamId(teamId).stream().map(PlayerPublicDto::from).toList();
    }

    @Transactional
    public PlayerDto uploadDocuments(Long playerId, MultipartFile studentCard, MultipartFile medical) {
        Player player = loadPlayer(playerId);
        if (studentCard != null && !studentCard.isEmpty()) {
            player.attachStudentCardScan(storage.store(studentCard, "student-cards"));
        }
        if (medical != null && !medical.isEmpty()) {
            player.attachMedicalCertificate(storage.store(medical, "medical"));
        }
        return PlayerDto.from(player);
    }

    @Transactional
    public PlayerDto confirmMedicalClearance(Long playerId) {
        Player player = loadPlayer(playerId);
        player.confirmMedicalClearance();
        return PlayerDto.from(player);
    }

    private Team loadTeam(Long id) {
        return teams.findById(id).orElseThrow(() -> new IllegalArgumentException("Команду не знайдено: " + id));
    }

    private Player loadPlayer(Long id) {
        return players.findById(id).orElseThrow(() -> new IllegalArgumentException("Гравця не знайдено: " + id));
    }
}
