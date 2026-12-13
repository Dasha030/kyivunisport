package ua.kpi.kyivunisport.reporting;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/** FR-10: завантаження офіційних документів у форматі PDF. */
@RestController
public class ReportController {
    private final ReportGenerator reports;

    public ReportController(ReportGenerator reports) { this.reports = reports; }

    @GetMapping("/api/public/reports/standings/{tournamentId}")
    public ResponseEntity<byte[]> standings(@PathVariable Long tournamentId) {
        return pdf(reports.standingsPdf(tournamentId), "standings-" + tournamentId + ".pdf");
    }

    @GetMapping("/api/reports/matches/{matchId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<byte[]> protocol(@PathVariable Long matchId) {
        return pdf(reports.protocolPdf(matchId), "protocol-" + matchId + ".pdf");
    }

    @GetMapping("/api/reports/applications/{applicationId}")
    @PreAuthorize("hasAnyRole('COACH','ADMIN')")
    public ResponseEntity<byte[]> application(@PathVariable Long applicationId) {
        return pdf(reports.applicationPdf(applicationId), "application-" + applicationId + ".pdf");
    }

    private ResponseEntity<byte[]> pdf(byte[] content, String filename) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(filename).build().toString())
                .body(content);
    }
}
