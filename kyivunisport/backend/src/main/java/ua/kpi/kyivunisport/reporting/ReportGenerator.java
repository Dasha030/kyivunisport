package ua.kpi.kyivunisport.reporting;

/** FR-10: контракт генерації PDF-документів (ISP: окремий вузький інтерфейс для звітів). */
public interface ReportGenerator {
    byte[] applicationPdf(Long applicationId);
    byte[] protocolPdf(Long matchId);
    byte[] standingsPdf(Long tournamentId);
}
