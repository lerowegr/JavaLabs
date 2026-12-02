package edu.course.lab01;

public class HelloJava {

    public static void main(String[] args) {
        String name = args.length == 0 ? "студент" : args[0];

        System.out.printf(
                "Привет, %s! Java: %s, JVM: %s, ОС: %s%n",
                name,
                Runtime.version(),
                System.getProperty("java.vm.name"),
                System.getProperty("os.name")
        );
    }
}