package com.vaadinfreecomponentskit.kit.grid;

import com.vaadin.flow.server.StreamResource;
import com.vaadin.flow.server.StreamResourceWriter;
import com.vaadin.flow.server.VaadinSession;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FreeGridExporterTest {

    static class Person {
        String name;
        String bio;
        Person(String name, String bio) { this.name = name; this.bio = bio; }
    }

    @Test
    void shouldEscapeCsvFormulas() throws Exception {
        List<Person> items = Arrays.asList(new Person("John", "=cmd|'/C calc'!A0"));
        List<String> headers = Arrays.asList("Name", "Bio");
        List<Function<Person, String>> extractors = Arrays.asList(p -> p.name, p -> p.bio);

        StreamResource resource = FreeGridExporter.createCsvStreamResource("export", items, headers, extractors);

        String csvContent = readResourceViaReflection(resource);

        assertThat(csvContent).contains("John,'=cmd|'/C calc'!A0");
    }

    @Test
    void shouldEscapeXlsxFormulas() throws Exception {
        List<Person> items = Arrays.asList(new Person("John", "+1+1"));
        List<String> headers = Arrays.asList("Name", "@Bio");
        List<Function<Person, String>> extractors = Arrays.asList(p -> p.name, p -> p.bio);

        StreamResource resource = FreeGridExporter.createXlsxStreamResource("export", items, headers, extractors);

        byte[] bytes = readResourceBytesViaReflection(resource);

        String xlsxContent = extractSheetXml(bytes);

        assertThat(xlsxContent).contains("<t>&apos;@Bio</t>");
        assertThat(xlsxContent).contains("<t>&apos;+1+1</t>");
    }

    @Test
    void shouldValidateArgumentsEagerly() {
        List<Person> items = List.of(new Person("Alice", "Dev"));
        List<String> headers = List.of("Name", "Bio");
        List<Function<Person, String>> extractors = List.of(p -> p.name, p -> p.bio);

        assertThatThrownBy(() -> FreeGridExporter.createCsvStreamResource(null, items, headers, extractors))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> FreeGridExporter.createCsvStreamResource("export", null, headers, extractors))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> FreeGridExporter.createCsvStreamResource("export", items, null, extractors))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> FreeGridExporter.createCsvStreamResource("export", items, headers, null))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> FreeGridExporter.createCsvStreamResource("export", items, List.of("OnlyOne"), extractors))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> FreeGridExporter.createXlsxStreamResource(null, items, headers, extractors))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> FreeGridExporter.createXlsxStreamResource("export", null, headers, extractors))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> FreeGridExporter.createXlsxStreamResource("export", items, null, extractors))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> FreeGridExporter.createXlsxStreamResource("export", items, headers, null))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> FreeGridExporter.createXlsxStreamResource("export", items, List.of("OnlyOne"), extractors))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldExecuteValueExtractorsLazilyForCsvAndXlsx() throws Exception {
        List<Person> items = List.of(new Person("Alice", "Engineer"), new Person("Bob", "Designer"));
        List<String> headers = List.of("Name", "Bio");

        AtomicInteger csvInvocations = new AtomicInteger();
        StreamResource csvResource = FreeGridExporter.createCsvStreamResource(
                "lazy",
                items,
                headers,
                List.of(
                        p -> {
                            csvInvocations.incrementAndGet();
                            return p.name;
                        },
                        p -> {
                            csvInvocations.incrementAndGet();
                            return p.bio;
                        }
                )
        );
        assertThat(csvInvocations.get()).isZero();
        String csv = readResourceViaReflection(csvResource);
        assertThat(csvInvocations.get()).isEqualTo(4);
        assertThat(csv).isEqualTo("Name,Bio\nAlice,Engineer\nBob,Designer\n");

        AtomicInteger xlsxInvocations = new AtomicInteger();
        StreamResource xlsxResource = FreeGridExporter.createXlsxStreamResource(
                "lazy",
                items,
                headers,
                List.of(
                        p -> {
                            xlsxInvocations.incrementAndGet();
                            return p.name;
                        },
                        p -> {
                            xlsxInvocations.incrementAndGet();
                            return p.bio;
                        }
                )
        );
        assertThat(xlsxInvocations.get()).isZero();
        byte[] xlsxBytes = readResourceBytesViaReflection(xlsxResource);
        assertThat(xlsxInvocations.get()).isEqualTo(4);
        assertThat(extractSheetXml(xlsxBytes)).contains("<t>Alice</t>").contains("<t>Designer</t>");
    }

    @Test
    void shouldUseDefensiveShallowSnapshotsAgainstCallerListMutations() throws Exception {
        List<Person> items = new ArrayList<>(List.of(new Person("Alice", "One")));
        List<String> headers = new ArrayList<>(List.of("Name", "Bio"));
        List<Function<Person, String>> extractors = new ArrayList<>(List.of(p -> p.name, p -> p.bio));

        StreamResource csvResource = FreeGridExporter.createCsvStreamResource("snapshot", items, headers, extractors);
        StreamResource xlsxResource = FreeGridExporter.createXlsxStreamResource("snapshot", items, headers, extractors);

        // Mutate caller lists after resource creation
        items.add(new Person("Mutated", "Extra"));
        headers.set(0, "ChangedHeader");
        extractors.clear();

        String csv = readResourceViaReflection(csvResource);
        assertThat(csv).isEqualTo("Name,Bio\nAlice,One\n");

        String sheetXml = extractSheetXml(readResourceBytesViaReflection(xlsxResource));
        assertThat(sheetXml).contains("<t>Name</t>").contains("<t>Alice</t>").doesNotContain("Mutated").doesNotContain("ChangedHeader");
    }

    @Test
    void shouldHandleCsvSpecialCharactersNullsFormulasAndMetadata() throws Exception {
        List<Person> items = Arrays.asList(
                new Person("Simple", null),
                new Person("Comma, Inc.", "Line1\nLine2"),
                new Person("Quote \"Here\"", "=SUM(A1:A2),\"quoted\""),
                new Person("-100", "+200"),
                new Person("\tTabStart", "\rCrStart")
        );
        List<String> headers = Arrays.asList("Col,1", null);
        List<Function<Person, String>> extractors = Arrays.asList(p -> p.name, p -> p.bio);

        StreamResource resource = FreeGridExporter.createCsvStreamResource("report", items, headers, extractors);
        assertThat(resource.getName()).isEqualTo("report.csv");
        assertThat(resource.getContentTypeResolver().apply(resource, null)).isEqualTo("text/csv; charset=UTF-8");
        assertThat(resource.getCacheTime()).isZero();

        StreamResource alreadySuffixed = FreeGridExporter.createCsvStreamResource("report.csv", items, headers, extractors);
        assertThat(alreadySuffixed.getName()).isEqualTo("report.csv");

        String csv = readResourceViaReflection(resource);
        assertThat(csv).isEqualTo(
                "\"Col,1\",\n" +
                "Simple,\n" +
                "\"Comma, Inc.\",\"Line1\nLine2\"\n" +
                "\"Quote \"\"Here\"\"\",\"'=SUM(A1:A2),\"\"quoted\"\"\"\n" +
                "'-100,'+200\n" +
                "'\tTabStart,'\rCrStart\n"
        );
    }

    @Test
    void shouldHandleXlsxSpecialCharactersNullsFormulasEntriesAndMetadata() throws Exception {
        List<Person> items = Arrays.asList(
                new Person("Plain", null),
                new Person("A&B <C> \"D\" 'E'", "=1+2&<tag>\"x\"'y'"),
                new Person("-minus", "\t\rcontrol")
        );
        List<String> headers = Arrays.asList("H&1", null);
        List<Function<Person, String>> extractors = Arrays.asList(p -> p.name, p -> p.bio);

        StreamResource resource = FreeGridExporter.createXlsxStreamResource("report", items, headers, extractors);
        assertThat(resource.getName()).isEqualTo("report.xlsx");
        assertThat(resource.getContentTypeResolver().apply(resource, null))
                .isEqualTo("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        assertThat(resource.getCacheTime()).isZero();

        StreamResource alreadySuffixed = FreeGridExporter.createXlsxStreamResource("report.xlsx", items, headers, extractors);
        assertThat(alreadySuffixed.getName()).isEqualTo("report.xlsx");

        Map<String, String> entries = extractAllZipEntries(readResourceBytesViaReflection(resource));
        assertThat(entries.keySet()).containsExactlyInAnyOrder(
                "_rels/.rels",
                "[Content_Types].xml",
                "xl/_rels/workbook.xml.rels",
                "xl/workbook.xml",
                "xl/worksheets/sheet1.xml"
        );

        String sheetXml = entries.get("xl/worksheets/sheet1.xml");
        assertThat(sheetXml).contains("<t>H&amp;1</t>");
        assertThat(sheetXml).contains("<t></t>");
        assertThat(sheetXml).contains("<t>Plain</t>");
        assertThat(sheetXml).contains("<t>A&amp;B &lt;C&gt; &quot;D&quot; &apos;E&apos;</t>");
        assertThat(sheetXml).contains("<t>&apos;=1+2&amp;&lt;tag&gt;&quot;x&quot;&apos;y&apos;</t>");
        assertThat(sheetXml).contains("<t>&apos;-minus</t>");
        assertThat(sheetXml).contains("<t>&apos;\t\rcontrol</t>");
    }

    @Test
    void shouldSupportRepeatedWriterInvocationsWithoutClosingOutputStream() throws Exception {
        List<Person> items = List.of(new Person("Alice", "A&B"), new Person("Bob", "C,D"));
        List<String> headers = List.of("Name", "Bio");
        List<Function<Person, String>> extractors = List.of(p -> p.name, p -> p.bio);

        StreamResource csvResource = FreeGridExporter.createCsvStreamResource("repeat", items, headers, extractors);
        byte[] csvRun1 = writeTrackingStreamClose(csvResource);
        byte[] csvRun2 = writeTrackingStreamClose(csvResource);
        assertThat(csvRun1).isEqualTo(csvRun2);
        assertThat(new String(csvRun1, StandardCharsets.UTF_8)).isEqualTo("Name,Bio\nAlice,A&B\nBob,\"C,D\"\n");

        StreamResource xlsxResource = FreeGridExporter.createXlsxStreamResource("repeat", items, headers, extractors);
        byte[] xlsxRun1 = writeTrackingStreamClose(xlsxResource);
        byte[] xlsxRun2 = writeTrackingStreamClose(xlsxResource);
        assertThat(extractAllZipEntries(xlsxRun1)).isEqualTo(extractAllZipEntries(xlsxRun2));
    }

    @Test
    void shouldStreamLargeMultiThousandRowCsvAndXlsxExports() throws Exception {
        int rowCount = 5_000;
        List<Person> items = new ArrayList<>(rowCount);
        for (int i = 0; i < rowCount; i++) {
            items.add(new Person("User-" + i, "Bio & \"note\", row=" + i));
        }
        List<String> headers = List.of("Name", "Bio");
        List<Function<Person, String>> extractors = List.of(p -> p.name, p -> p.bio);

        StreamResource csvResource = FreeGridExporter.createCsvStreamResource("large", items, headers, extractors);
        String csv = readResourceViaReflection(csvResource);
        String[] lines = csv.split("\n", -1);
        // Header + 5000 rows + trailing newline
        assertThat(lines).hasSize(rowCount + 2);
        assertThat(lines[0]).isEqualTo("Name,Bio");
        assertThat(lines[1]).isEqualTo("User-0,\"Bio & \"\"note\"\", row=0\"");
        assertThat(lines[rowCount]).isEqualTo("User-4999,\"Bio & \"\"note\"\", row=4999\"");

        StreamResource xlsxResource = FreeGridExporter.createXlsxStreamResource("large", items, headers, extractors);
        byte[] xlsxBytes = readResourceBytesViaReflection(xlsxResource);
        String sheetXml = extractSheetXml(xlsxBytes);
        assertThat(sheetXml).contains("<t>User-0</t>");
        assertThat(sheetXml).contains("<t>Bio &amp; &quot;note&quot;, row=4999</t>");
        assertThat(sheetXml).endsWith("</worksheet>");
    }

    private byte[] writeTrackingStreamClose(StreamResource resource) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        AtomicBoolean closed = new AtomicBoolean(false);
        OutputStream uncloseableTracker = new FilterOutputStream(baos) {
            @Override
            public void write(byte[] b, int off, int len) throws IOException {
                out.write(b, off, len);
            }

            @Override
            public void close() {
                closed.set(true);
            }
        };
        VaadinSession sessionMock = Mockito.mock(VaadinSession.class);
        resource.getWriter().accept(uncloseableTracker, sessionMock);
        assertThat(closed.get()).isFalse();
        return baos.toByteArray();
    }

    private String readResourceViaReflection(StreamResource resource) throws Exception {
        return new String(readResourceBytesViaReflection(resource), StandardCharsets.UTF_8);
    }

    private byte[] readResourceBytesViaReflection(StreamResource resource) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        // Mocking VaadinSession with Mockito
        VaadinSession sessionMock = Mockito.mock(VaadinSession.class);

        StreamResourceWriter writer = resource.getWriter();
        writer.accept(baos, sessionMock);

        return baos.toByteArray();
    }

    private String extractSheetXml(byte[] zipBytes) throws Exception {
        return extractAllZipEntries(zipBytes).getOrDefault("xl/worksheets/sheet1.xml", "");
    }

    private Map<String, String> extractAllZipEntries(byte[] zipBytes) throws Exception {
        Map<String, String> entries = new LinkedHashMap<>();
        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(zipBytes))) {
            ZipEntry entry;
            byte[] buffer = new byte[4096];
            while ((entry = zis.getNextEntry()) != null) {
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                int len;
                while ((len = zis.read(buffer)) > 0) {
                    baos.write(buffer, 0, len);
                }
                entries.put(entry.getName(), baos.toString(StandardCharsets.UTF_8));
            }
        }
        return entries;
    }
}
