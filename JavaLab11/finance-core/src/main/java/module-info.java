module ru.fa.finance.core {
    exports ru.fa.finance.model;
    exports ru.fa.finance.service;
    exports ru.fa.finance.repository;
    exports ru.fa.finance.exception;
    exports ru.fa.finance.annotation to ru.fa.finance.cli;
    exports ru.fa.finance.dto to ru.fa.finance.cli;

    opens ru.fa.finance.model to ru.fa.finance.reflect;
}
