package com.vaadinfreecomponentskit.kit.grid;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.server.StreamResource;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Enterprise CSV & Data Exporter for FreeGridPro and standard Vaadin Grid.
 * Delivers zero-dependency CSV export capabilities comparable to spreadsheet tools.
 */
public final class FreeGridExporter {

    private FreeGridExporter() {}

    public static <T> StreamResource createCsvStreamResource(
            String filename,
            List<T> items,
            List<String> headers,
            List<Function<T, String>> valueExtractors
    ) {
        Objects.requireNonNull(filename, "filename must not be null");
        Objects.requireNonNull(items, "items must not be null");
        Objects.requireNonNull(headers, "headers must not be null");
        Objects.requireNonNull(valueExtractors, "valueExtractors must not be null");

        if (headers.size() != valueExtractors.size()) {
            throw new IllegalArgumentException("Headers and value extractors count must match.");
        }

        StringBuilder csv = new StringBuilder();

        // Header line
        for (int i = 0; i < headers.size(); i++) {
            if (i > 0) {
                csv.append(",");
            }
            csv.append(escapeCsv(headers.get(i)));
        }
        csv.append("\n");

        // Data rows
        for (T item : items) {
            for (int i = 0; i < valueExtractors.size(); i++) {
                if (i > 0) {
                    csv.append(",");
                }
                csv.append(escapeCsv(valueExtractors.get(i).apply(item)));
            }
            csv.append("\n");
        }

        byte[] bytes = csv.toString().getBytes(StandardCharsets.UTF_8);

        StreamResource resource = new StreamResource(filename.endsWith(".csv") ? filename : filename + ".csv",
                () -> new ByteArrayInputStream(bytes));
        resource.setContentType("text/csv; charset=UTF-8");
        resource.setCacheTime(0);
        return resource;
    }

    private static String escapeCsv(String value) {
        if (value == null) return "";
        String text = value.replace("\"", "\"\"");

        // Prevent CSV Injection (Formula Injection) by neutralizing formulas
        if (text.startsWith("=") || text.startsWith("+") || text.startsWith("-") || text.startsWith("@") || text.startsWith("\t") || text.startsWith("\r")) {
            text = "'" + text;
        }

        if (text.contains(",") || text.contains("\n") || text.contains("\"")) {
            return "\"" + text + "\"";
        }
        return text;
    }
}
