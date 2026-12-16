package ua.kpi.kyivunisport.reporting;

import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.kpi.kyivunisport.match.Match;
import ua.kpi.kyivunisport.match.MatchRepository;
import ua.kpi.kyivunisport.match.MatchStatus;
import ua.kpi.kyivunisport.registration.Player;
import ua.kpi.kyivunisport.registration.PlayerRepository;
import ua.kpi.kyivunisport.registration.TeamApplication;
import ua.kpi.kyivunisport.registration.TeamApplicationRepository;
import ua.kpi.kyivunisport.standings.StandingRowDto;
import ua.kpi.kyivunisport.standings.StandingsService;

import java.io.ByteArrayOutputStream;
import java.util.List;

/** FR-10: PDF-документи українською мовою (CON-02). Шрифт DejaVu Sans вбудовується, тож кирилиця відображається коректно. */
@Service
public class OpenPdfReportGenerator implements ReportGenerator {
    private static final String FONT = "/fonts/DejaVuSans.ttf";
    private static final String FONT_BOLD = "/fonts/DejaVuSans-Bold.ttf";

    private final StandingsService standings;
    private final MatchRepository matches;
    private final TeamApplicationRepository applications;
    private final PlayerRepository players;

    public OpenPdfReportGenerator(StandingsService standings, MatchRepository matches,
                                  TeamApplicationRepository applications, PlayerRepository players) {
        this.standings = standings;
        this.matches = matches;
        this.applications = applications;
        this.players = players;
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] standingsPdf(Long tournamentId) {
        List<StandingRowDto> rows = standings.table(tournamentId);
        return render("Турнірна таблиця", (doc, f) -> {
            PdfPTable table = new PdfPTable(new float[]{1, 5, 1.5f, 1.5f, 1.5f, 2, 1.5f});
            table.setWidthPercentage(100);
            for (String h : new String[]{"№", "Команда", "І", "В", "П", "Сети", "Очки"}) {
                table.addCell(new Phrase(h, f.bold()));
            }
            int place = 1;
            for (StandingRowDto r : rows) {
                table.addCell(new Phrase(String.valueOf(place++), f.text()));
                table.addCell(new Phrase(r.teamName(), f.text()));
                table.addCell(new Phrase(String.valueOf(r.played()), f.text()));
                table.addCell(new Phrase(String.valueOf(r.wins()), f.text()));
                table.addCell(new Phrase(String.valueOf(r.losses()), f.text()));
                table.addCell(new Phrase(r.setsWon() + ":" + r.setsLost(), f.text()));
                table.addCell(new Phrase(String.valueOf(r.points()), f.bold()));
            }
            doc.add(table);
        });
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] protocolPdf(Long matchId) {
        Match m = matches.findById(matchId)
                .orElseThrow(() -> new IllegalArgumentException("Матч не знайдено: " + matchId));
        return render("Протокол матчу", (doc, f) -> {
            doc.add(new Paragraph(m.getHomeTeam().getName() + " — " + m.getAwayTeam().getName(), f.bold()));
            doc.add(new Paragraph("Зал: " + m.getVenue().getName() + ", " + m.getVenue().getAddress(), f.text()));
            doc.add(new Paragraph("Початок: " + m.getStartsAt() + ", стадія: " + m.getStage(), f.text()));
            doc.add(new Paragraph("Статус: " + (m.getStatus() == MatchStatus.LOCKED ? "затверджено" : "чернетка"), f.text()));
            doc.add(new Paragraph(" ", f.text()));
            PdfPTable table = new PdfPTable(3);
            table.setWidthPercentage(60);
            for (String h : new String[]{"Партія", m.getHomeTeam().getName(), m.getAwayTeam().getName()}) {
                table.addCell(new Phrase(h, f.bold()));
            }
            m.getSets().forEach(s -> {
                table.addCell(new Phrase(String.valueOf(s.getSetNo()), f.text()));
                table.addCell(new Phrase(String.valueOf(s.getHomePoints()), f.text()));
                table.addCell(new Phrase(String.valueOf(s.getAwayPoints()), f.text()));
            });
            doc.add(table);
        });
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] applicationPdf(Long applicationId) {
        TeamApplication app = applications.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("Заявку не знайдено: " + applicationId));
        List<Player> roster = players.findByTeamId(app.getTeam().getId());
        return render("Заявка команди на турнір", (doc, f) -> {
            doc.add(new Paragraph(app.getTeam().getName() + " (" + app.getTeam().getUniversity() + ")", f.bold()));
            doc.add(new Paragraph("Тренер: " + app.getTeam().getCoachName(), f.text()));
            doc.add(new Paragraph("Статус заявки: " + app.getStatus(), f.text()));
            doc.add(new Paragraph(" ", f.text()));
            PdfPTable table = new PdfPTable(new float[]{1, 5, 3, 3, 2});
            table.setWidthPercentage(100);
            for (String h : new String[]{"№", "ПІБ", "Студентський квиток", "Факультет", "Допуск"}) {
                table.addCell(new Phrase(h, f.bold()));
            }
            for (Player p : roster) {
                table.addCell(new Phrase(String.valueOf(p.getShirtNumber()), f.text()));
                table.addCell(new Phrase(p.getFullName(), f.text()));
                table.addCell(new Phrase(p.getStudentCardNo(), f.text()));
                table.addCell(new Phrase(p.getFaculty() == null ? "" : p.getFaculty(), f.text()));
                table.addCell(new Phrase(p.isMedicalCleared() ? "так" : "ні", f.text()));
            }
            doc.add(table);
        });
    }

    private byte[] render(String title, PdfBody body) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(doc, out);
            doc.open();
            BaseFont regular = BaseFont.createFont(FONT, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            BaseFont bold = BaseFont.createFont(FONT_BOLD, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            Fonts fonts = new Fonts(new Font(regular, 10), new Font(bold, 10));
            doc.add(new Paragraph("KyivUniSport: " + title, new Font(bold, 16)));
            doc.add(new Paragraph(" ", fonts.text()));
            body.write(doc, fonts);
            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Не вдалося сформувати PDF", e);
        }
    }

    private record Fonts(Font text, Font bold) {}

    @FunctionalInterface
    private interface PdfBody {
        void write(Document doc, Fonts fonts) throws Exception;
    }
}
