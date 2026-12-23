package ru.fa.finance.web.report;

public class CsvReportGenerator extends ReportGenerator {
    @Override
    protected ReportFormatter createFormatter() {
        return new CsvReportFormatter();
    }
}
