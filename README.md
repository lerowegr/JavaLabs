# Finance Tracker

Лабораторные работы № 9–12 продолжают исходный проект Finance Tracker. Каждая папка содержит самостоятельный Maven-реактор.

| Работа | Назначение | Основной результат проверки |
| --- | --- | --- |
| [JavaLab09](JavaLab09/) | JPMS, модульные границы и jlink | Получена ошибка импорта закрытого пакета, выполнены оба опыта с Reflection API, использован автоматический модуль, запущен runtime image. Прошли 7 проверок из ЛР № 8 |
| [JavaLab10](JavaLab10/) | Spring Boot, REST и два адаптера хранилища | Шесть маршрутов проверены на репозитории в памяти и на JPA с H2 |
| [JavaLab11](JavaLab11/) | Strategy, Observer, Factory Method, Singleton и SOLID | Проверены три тарифа, три формата отчёта, уведомления и экземпляр настроек. Повторены REST-проверки с обоими хранилищами |
| [JavaLab12](JavaLab12/) | JUnit, Mockito, TDD и JaCoCo | 18 тестов, 0 падений, ошибок и пропусков. Оба HTTP-профиля отклоняют превышение дневного лимита |

Отчёты Word хранятся рядом с проектами, оригиналы снимков IntelliJ IDEA — в локальных каталогах `Screenshots/Lab09`–`Screenshots/Lab12`.

## Окружение и сборка

Нужны JDK 25 с `jmods` и Maven. Проверено на Microsoft OpenJDK 25.0.4.1 и Maven 3.9.11. В IntelliJ IDEA откройте `pom.xml` нужной лабораторной и выберите JDK 25. Для проектов № 10–12 Maven упаковывает сервер как исполняемый Spring Boot JAR. Консольные программы из предыдущих работ остаются в модулях JPMS.

Запускайте команду из папки нужной лабораторной.

```powershell
mvn clean package
```

Если Maven отсутствует в PATH на этом Windows-компьютере, его можно вызвать через установленную IntelliJ IDEA.

```powershell
$env:JAVA_HOME = 'C:/Users/Public/Java/ms-25'
& 'C:/Program Files/JetBrains/IntelliJIdea2025.3/plugins/maven/lib/maven3/bin/mvn.cmd' clean package
```

## № 9 — JPMS

`finance-cli` и `finance-reflect` зависят от `finance-core`. Основные классы — `Main`, `ReflectionDemo` и `InternalCalculator`. Ошибочный импорт и автоматический модуль `legacy.utils` проверяются в изолированных каталогах под `target`. Скрипт также запускает контроли экспортера отчётов из № 8.

```powershell
./experiments/run.ps1
./target/jpms/runtime/bin/finance.bat
```

Если Maven запускается по полному пути, передайте этот путь как `-Maven`. Скрипт пересобирает `target/jpms/runtime`. Обычный JDK и образ вывели 12 транзакций, расходы 11 800,00 и влияние на баланс 35 350,00. В образе 8 модулей. Размер зафиксирован в Word-отчёте по сумме размеров файлов.

## № 10 — Spring Boot и H2

`TransactionController` и `ReportController` используют `TransactionService`. Сервис получает `TransactionRepository`. Профиль по умолчанию использует оперативную память, профиль `jpa` использует `JpaTransactionRepository`, Spring Data JPA и файловую H2 в `target/finance-h2.mv.db`.

```powershell
java -jar finance-web/target/finance-web-1.0-SNAPSHOT.jar
java -jar finance-web/target/finance-web-1.0-SNAPSHOT.jar --spring.profiles.active=jpa
```

Выполняйте варианты запуска по очереди. Сервер слушает `127.0.0.1:8080`. Запросы для IntelliJ HTTP Client находятся в `finance-web/requests.http`. Скрипт `./verify-http.ps1` запускает консольную сборку зависимостей без Spring и повторяет HTTP-проверки на двух профилях. Для HTTP-скрипта нужен PowerShell 7.

## № 11 — Паттерны

`PatternDemo` сопоставляет новый код с исходными ветвлениями в `BeforePatterns`. `FeeService` делегирует расчёт комиссии стратегии. `TransactionService` уведомляет `TransactionListener` после сохранения. Подклассы `ReportGenerator` создают свои форматтеры. `ReportSettings.INSTANCE` содержит порог крупного расхода.

```powershell
java '-Dloader.main=ru.fa.finance.web.manual.PatternDemo' -cp finance-web/target/finance-web-1.0-SNAPSHOT.jar org.springframework.boot.loader.launch.PropertiesLauncher
./verify-http.ps1
```

## № 12 — JUnit, Mockito, TDD и JaCoCo

```powershell
mvn test
mvn clean verify
./verify-http.ps1
```

- Surefire пишет XML и текст в `finance-web/target/surefire-reports`.
- JaCoCo создаёт [отчёт веб-модуля](JavaLab12/finance-web/target/site/jacoco/index.html) и [сводку по finance-web и finance-core](JavaLab12/finance-web/target/site/jacoco-aggregate/index.html).
- Для `DailyExpenseLimit` покрытие ветвей улучшилось с 3 из 4 до 4 из 4. Сводное покрытие двух модулей составило 175 из 717 строк и 60 из 282 ветвей. HTTP-прогоны выполняются отдельно от юнит-тестов и не входят в покрытие.
- Значение `finance.daily-expense-limit` по умолчанию равно `3000.00`. Лимит считается по дате операции, расходы ровно на остаток лимита разрешены. Синхронизация рассчитана на один экземпляр сервиса.
- История RED → GREEN → REFACTOR сохранена в `experiments/tdd.bundle`. Из каталога `JavaLab12` её можно просмотреть, распаковав отдельный репозиторий командой `git clone -b codex/tdd experiments/tdd.bundle tdd-history`.

## Методички

[Лабораторная № 9](https://webprogr.ru/news/sovremennye_tekhnologii_obektno_orientirovannogo_programmirovaniya/laboratornaya_rabota_ix_modulnaya_sistema_java/) · [Лабораторная № 10](https://webprogr.ru/news/sovremennye_tekhnologii_obektno_orientirovannogo_programmirovaniya/laboratornaya_rabota_x_sovremennye_tekhnologii_korporativnoy_razrabotki_na_java_java_ee_i_spring/) · [Лабораторная № 11](https://webprogr.ru/news/sovremennye_tekhnologii_obektno_orientirovannogo_programmirovaniya/laboratornaya_rabota_xi_shablony_proektirovaniya_v_obektno_orientirovannykh_sistemakh/) · [Лабораторная № 12](https://webprogr.ru/news/sovremennye_tekhnologii_obektno_orientirovannogo_programmirovaniya/laboratornaya_rabota_xii_yunit_testirovanie_i_obespechenie_kachestva_koda/)
