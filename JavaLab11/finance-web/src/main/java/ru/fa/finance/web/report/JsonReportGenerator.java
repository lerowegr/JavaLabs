package ru.fa.finance.web.report;

public class JsonReportGenerator extends ReportGenerator {
    @Override
    protected ReportFormatter createFormatter() {
        return new JsonReportFormatter();
    }
}
