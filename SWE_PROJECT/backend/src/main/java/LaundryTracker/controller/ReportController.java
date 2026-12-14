package LaundryTracker.controller;

import LaundryTracker.service.ReportService;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "http://localhost")
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping("/create")
    public String createReport(@RequestBody ReportRequest request) {

        return reportService.reportIssue(
            request.getUserId(),
            request.getMachineId(),
            request.getIssueType(),
            request.getDetails()
        );
    }

    // Get all machine reports
    @GetMapping("/all")
    public java.util.List<java.util.Map<String, Object>> getAllReports() {
        return reportService.getAllReports();
    }

    // Update a machine's status
    @PutMapping("/machine-status/{machineId}/{status}")
    public String updateMachineStatus(
            @PathVariable int machineId,
            @PathVariable String status) {

        return reportService.updateMachineStatus(machineId, status);
    }

    // Mark a report as resolved
    @PutMapping("/resolve/{reportId}")
    public String resolveReport(@PathVariable int reportId) {

        return reportService.resolveReport(reportId);
    }

    public static class ReportRequest {

        private int userId;
        private int machineId;
        private String issueType;
        private String details;

        public int getUserId() {
            return userId;
        }

        public int getMachineId() {
            return machineId;
        }

        public String getIssueType() {
            return issueType;
        }

        public String getDetails() {
            return details;
        }

        public void setUserId(int userId) {
            this.userId = userId;
        }

        public void setMachineId(int machineId) {
            this.machineId = machineId;
        }

        public void setIssueType(String issueType) {
            this.issueType = issueType;
        }

        public void setDetails(String details) {
            this.details = details;
        }
    }
}
