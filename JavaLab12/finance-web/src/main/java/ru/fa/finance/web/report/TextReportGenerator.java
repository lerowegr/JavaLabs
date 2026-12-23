package ru.fa.finance.web.report;

public class TextReportGenerator extends ReportGenerator {
    @Override
    protected ReportFormatter createFormatter() {
        return new TextReportFormatter();
    }
}
