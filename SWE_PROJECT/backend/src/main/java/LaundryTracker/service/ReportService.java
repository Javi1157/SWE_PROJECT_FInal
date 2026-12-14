package LaundryTracker.service;

import LaundryTracker.repository.ReportRepository;
import org.springframework.stereotype.Service;

@Service
public class ReportService {

    private ReportRepository reportRepository;

    public ReportService(ReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    public String reportIssue(int userId, int machineId, String issueType, String details) {

        reportRepository.addReport(userId, machineId, issueType, details);

        return "Report submitted successfully";
    }

    // Get all submitted reports
    public java.util.List<java.util.Map<String, Object>> getAllReports() {

        return reportRepository.getAllReports();
    }

    // Update a machine's status
    public String updateMachineStatus(int machineId, String status) {

        if (!status.equals("available") && !status.equals("maintenance")) {
            return "Invalid machine status";
        }

        reportRepository.updateMachineStatus(machineId, status);
        return "Machine status updated successfully";
    }


    // Mark a report as resolved
    public String resolveReport(int reportId) {

        reportRepository.resolveReport(reportId);
        return "Report marked as resolved";
    }

}