package com.vaadinfreecomponentskit.kit.grid;

import com.vaadin.flow.server.StreamResource;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Enterprise CSV & Data Exporter for FreeGridPro and standard Vaadin Grid.
 * Delivers zero-dependency CSV and XLSX export capabilities comparable to spreadsheet tools.
 */
public final class FreeGridExporter {

    private static final byte[] RELS_BYTES = (
            "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
            "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">\n" +
            "  <Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>\n" +
            "</Relationships>").getBytes(StandardCharsets.UTF_8);

    private static final byte[] CONTENT_TYPES_BYTES = (
            "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
            "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">\n" +
            "  <Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>\n" +
            "  <Default Extension=\"xml\" ContentType=\"application/xml\"/>\n" +
            "  <Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>\n" +
            "  <Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>\n" +
            "</Types>").getBytes(StandardCharsets.UTF_8);

    private static final byte[] WORKBOOK_RELS_BYTES = (
            "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
            "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">\n" +
            "  <Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/>\n" +
            "</Relationships>").getBytes(StandardCharsets.UTF_8);

    private static final byte[] WORKBOOK_BYTES = (
            "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
            "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">\n" +
            "  <sheets>\n" +
            "    <sheet name=\"Export\" sheetId=\"1\" r:id=\"rId1\"/>\n" +
            "  </sheets>\n" +
            "</workbook>").getBytes(StandardCharsets.UTF_8);

    private FreeGridExporter() {}

    public static <T> StreamResource createCsvStreamResource(
            String filename,
            List<T> items,
            List<String> headers,
            List<Function<T, String>> valueExtractors
    ) {
        validateArgs(filename, items, headers, valueExtractors);

        List<T> itemsSnapshot = new ArrayList<>(items);
        List<String> headersSnapshot = new ArrayList<>(headers);
        List<Function<T, String>> extractorsSnapshot = new ArrayList<>(valueExtractors);
        String finalFilename = filename.endsWith(".csv") ? filename : filename + ".csv";

        StreamResource resource = new StreamResource(finalFilename, (outputStream, session) -> {
            // Do not close the writer; servlet containers manage the underlying OutputStream lifecycle.
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(outputStream, StandardCharsets.UTF_8));

            for (int i = 0; i < headersSnapshot.size(); i++) {
                if (i > 0) {
                    writer.write(',');
                }
                writeCsvCell(writer, headersSnapshot.get(i));
            }
            writer.write('\n');

            for (T item : itemsSnapshot) {
                for (int i = 0; i < extractorsSnapshot.size(); i++) {
                    if (i > 0) {
                        writer.write(',');
                    }
                    writeCsvCell(writer, extractorsSnapshot.get(i).apply(item));
                }
                writer.write('\n');
            }
            writer.flush();
        });
        resource.setContentType("text/csv; charset=UTF-8");
        resource.setCacheTime(0);
        return resource;
    }

    public static <T> StreamResource createXlsxStreamResource(
            String filename,
            List<T> items,
            List<String> headers,
            List<Function<T, String>> valueExtractors
    ) {
        validateArgs(filename, items, headers, valueExtractors);

        List<T> itemsSnapshot = new ArrayList<>(items);
        List<String> headersSnapshot = new ArrayList<>(headers);
        List<Function<T, String>> extractorsSnapshot = new ArrayList<>(valueExtractors);
        String finalFilename = filename.endsWith(".xlsx") ? filename : filename + ".xlsx";

        StreamResource resource = new StreamResource(finalFilename, (outputStream, session) -> {
            // Finish ZIP entries without closing outputStream so the servlet container retains control.
            ZipOutputStream zos = new ZipOutputStream(outputStream);
            addZipEntry(zos, "_rels/.rels", RELS_BYTES);
            addZipEntry(zos, "[Content_Types].xml", CONTENT_TYPES_BYTES);
            addZipEntry(zos, "xl/_rels/workbook.xml.rels", WORKBOOK_RELS_BYTES);
            addZipEntry(zos, "xl/workbook.xml", WORKBOOK_BYTES);

            zos.putNextEntry(new ZipEntry("xl/worksheets/sheet1.xml"));
            BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(zos, StandardCharsets.UTF_8));
            writer.write("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n");
            writer.write("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">\n");
            writer.write("  <sheetData>\n");

            writer.write("    <row>\n");
            for (String header : headersSnapshot) {
                writer.write("      <c t=\"inlineStr\"><is><t>");
                writeXmlCell(writer, header);
                writer.write("</t></is></c>\n");
            }
            writer.write("    </row>\n");

            for (T item : itemsSnapshot) {
                writer.write("    <row>\n");
                for (Function<T, String> extractor : extractorsSnapshot) {
                    writer.write("      <c t=\"inlineStr\"><is><t>");
                    writeXmlCell(writer, extractor.apply(item));
                    writer.write("</t></is></c>\n");
                }
                writer.write("    </row>\n");
            }

            writer.write("  </sheetData>\n");
            writer.write("</worksheet>");
            writer.flush();
            zos.closeEntry();
            zos.finish();
            zos.flush();
        });
        resource.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        resource.setCacheTime(0);
        return resource;
    }

    private static <T> void validateArgs(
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
    }

    private static void addZipEntry(ZipOutputStream zos, String name, byte[] content) throws IOException {
        zos.putNextEntry(new ZipEntry(name));
        zos.write(content);
        zos.closeEntry();
    }

    private static boolean isFormulaTrigger(char firstChar) {
        return firstChar == '=' || firstChar == '+' || firstChar == '-' || firstChar == '@' || firstChar == '\t' || firstChar == '\r';
    }

    private static void writeCsvCell(Writer writer, String value) throws IOException {
        if (value == null || value.isEmpty()) {
            return;
        }
        boolean needsFormulaPrefix = isFormulaTrigger(value.charAt(0));
        boolean needsQuoting = false;
        int len = value.length();
        for (int i = 0; i < len; i++) {
            char c = value.charAt(i);
            if (c == ',' || c == '\n' || c == '"') {
                needsQuoting = true;
                break;
            }
        }
        if (!needsQuoting) {
            if (needsFormulaPrefix) {
                writer.write('\'');
            }
            writer.write(value);
            return;
        }
        writer.write('"');
        if (needsFormulaPrefix) {
            writer.write('\'');
        }
        int start = 0;
        for (int i = 0; i < len; i++) {
            if (value.charAt(i) == '"') {
                if (i > start) {
                    writer.write(value, start, i - start);
                }
                writer.write("\"\"");
                start = i + 1;
            }
        }
        if (start < len) {
            writer.write(value, start, len - start);
        }
        writer.write('"');
    }

    private static void writeXmlCell(Writer writer, String value) throws IOException {
        if (value == null || value.isEmpty()) {
            return;
        }
        if (isFormulaTrigger(value.charAt(0))) {
            writer.write("&apos;");
        }
        int len = value.length();
        int start = 0;
        for (int i = 0; i < len; i++) {
            String escaped;
            switch (value.charAt(i)) {
                case '&' -> escaped = "&amp;";
                case '<' -> escaped = "&lt;";
                case '>' -> escaped = "&gt;";
                case '"' -> escaped = "&quot;";
                case '\'' -> escaped = "&apos;";
                default -> {
                    continue;
                }
            }
            if (i > start) {
                writer.write(value, start, i - start);
            }
            writer.write(escaped);
            start = i + 1;
        }
        if (start < len) {
            writer.write(value, start, len - start);
        }
    }
}
