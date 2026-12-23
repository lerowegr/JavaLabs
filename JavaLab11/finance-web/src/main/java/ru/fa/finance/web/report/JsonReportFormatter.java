package ru.fa.finance.web.report;

import java.util.List;
import ru.fa.finance.model.Transaction;
import ru.fa.finance.web.dto.TransactionResponse;
import tools.jackson.databind.json.JsonMapper;

public class JsonReportFormatter implements ReportFormatter {
    private final JsonMapper mapper = JsonMapper.builder().build();

    @Override
    public String format(List<Transaction> transactions) {
        var rows = transactions.stream().map(TransactionResponse::from).toList();
        return mapper.writeValueAsString(rows);
    }
}
