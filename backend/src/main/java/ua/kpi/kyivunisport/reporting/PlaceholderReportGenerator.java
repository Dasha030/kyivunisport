package ua.kpi.kyivunisport.reporting;

import org.springframework.stereotype.Service;

/** Заглушка. TODO (Спринт 4, FR-10): реалізація на OpenPDF / JasperReports. */
@Service
public class PlaceholderReportGenerator implements ReportGenerator {
    @Override
    public byte[] applicationPdf(Long applicationId) { throw notImplemented(); }

    @Override
    public byte[] protocolPdf(Long matchId) { throw notImplemented(); }

    @Override
    public byte[] standingsPdf(Long tournamentId) { throw notImplemented(); }

    private UnsupportedOperationException notImplemented() {
        return new UnsupportedOperationException("PDF-звіти буде реалізовано у Спринті 4");
    }
}
