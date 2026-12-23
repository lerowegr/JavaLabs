package ru.fa.finance.service;

import ru.fa.finance.annotation.ReportColumn;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.StringJoiner;

public class AnnotationReportExporter {

    public String export(List<?> objects) {
        if (objects.isEmpty()) {
            return "";
        }

        Class<?> clazz = objects.get(0).getClass();
        List<Method> methods = new ArrayList<>();

        for (Method method : clazz.getDeclaredMethods()) {
            if (method.isAnnotationPresent(ReportColumn.class)) {
                if (!Modifier.isPublic(method.getModifiers())
                        || Modifier.isStatic(method.getModifiers())
                        || method.getParameterCount() != 0
                        || method.getReturnType() == void.class) {
                    throw new IllegalArgumentException(
                            "Некорректный метод: " + method.getName());
                }

                methods.add(method);
            }
        }

        if (methods.isEmpty()) {
            throw new IllegalArgumentException("Нет методов с ReportColumn");
        }

        methods.sort(Comparator.comparingInt(
                method -> method.getAnnotation(ReportColumn.class).order()
        ));

        StringBuilder report = new StringBuilder();
        StringJoiner header = new StringJoiner(" | ");

        for (Method method : methods) {
            ReportColumn column = method.getAnnotation(ReportColumn.class);
            header.add(column.name());
        }

        report.append(header).append("\n");

        for (Object object : objects) {
            if (object == null || object.getClass() != clazz) {
                throw new IllegalArgumentException(
                        "Объекты должны принадлежать одному классу");
            }

            StringJoiner row = new StringJoiner(" | ");

            for (Method method : methods) {
                try {
                    Object value = method.invoke(object);
                    row.add(String.valueOf(value));
                } catch (IllegalAccessException | InvocationTargetException e) {
                    throw new IllegalStateException(
                            "Ошибка вызова метода " + method.getName(), e);
                }
            }

            report.append(row).append("\n");
        }

        return report.toString();
    }
}