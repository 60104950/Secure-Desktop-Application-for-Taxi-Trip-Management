public class Report {
    private String customerUsername;
    private String reportType;
    private String reportContent;

    public Report(String customerUsername, String reportType, String reportContent) {
        this.customerUsername = customerUsername;
        this.reportType = reportType;
        this.reportContent = reportContent;
    }

    public String getCustomerUsername() {
        return customerUsername;
    }

    public String getReportType() {
        return reportType;
    }

    public String getReportContent() {
        return reportContent;
    }
}
