module ru.fa.finance.cli {
    requires ru.fa.finance.core;
    requires java.desktop;
    requires java.logging;

    exports ru.fa.finance.app to ru.fa.finance.core;
}
