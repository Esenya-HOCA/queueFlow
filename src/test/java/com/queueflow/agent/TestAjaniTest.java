package com.queueflow.agent;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class TestAjaniTest {
    @TempDir Path temp;
    @Test void testRaporlariHatalariVeAtlamalariOzetler() throws Exception {
        Files.writeString(temp.resolve("passing.txt"),"Tests run: 4, Failures: 0, Errors: 0, Skipped: 1");
        Files.writeString(temp.resolve("failing.txt"),"Tests run: 2, Failures: 1, Errors: 0, Skipped: 0\nAssertionFailedError");
        var summary = TestAjani.raporlariIncele(temp);
        assertEquals(2,summary.files());
        assertEquals(6,summary.tests());
        assertEquals(1,summary.failures());
        assertEquals(1,summary.skipped());
        assertEquals(1,summary.observations().size());
    }
    private String yanit(int status, String body, boolean expectFailure) throws Exception {
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
        server.createContext("/api/generate", exchange -> {
            exchange.getRequestBody().readAllBytes();
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status,bytes.length);
            try (var out = exchange.getResponseBody()) { out.write(bytes); }
        });
        server.start();
        try {
            String url = "http://127.0.0.1:"+server.getAddress().getPort();
            if (expectFailure) {
                assertThrows(Exception.class,() -> TestAjani.askModel(url,"local-model",TestAjani.catalog()));
                return "";
            }
            return TestAjani.askModel(url,"local-model",TestAjani.catalog());
        } finally { server.stop(0); }
    }
    @Test void modelYanitiBilinenSenaryoyuOnceliklendirir() throws Exception {
        String answer = yanit(200,"{\"response\":\"{\\\"priority\\\":\\\"OVERLAP\\\"}\"}",false);
        assertTrue(answer.contains("\"OVERLAP\""));
    }
    @Test void eksikVeHataliModelYanitiReddedilir() throws Exception {
        yanit(500,"{}",true);
        yanit(200,"{}",true);
        yanit(200,"{\"response\":\"unknown\"}",true);
        yanit(200,"{\"response\":null}",true);
    }
    @Test void tumTemelSinirSenaryolariKatalogdaBulunur() {
        var ids = TestAjani.catalog().stream().map(TestAjani.Case::id).toList();
        assertEquals(ids.size(),ids.stream().distinct().count());
        assertTrue(ids.containsAll(java.util.List.of("NORMAL","PAST","OVERLAP","LEAVE","AT_CLOSE","PARTIAL_OVERLAP")));
    }
    @Test void yerelKatalogVeZorunluModelSonuclari() throws Exception {
        Path output = temp.resolve("out/report.md"), reports = temp.resolve("reports");
        assertEquals(0,TestAjani.run(new String[]{output.toString()},Map.of(),reports));
        assertTrue(Files.readString(output).contains("Yerel senaryo kataloğu"));
        assertEquals(1,TestAjani.run(new String[]{output.toString()},Map.of("REQUIRE_LLM","true"),reports));
        assertTrue(Files.readString(output).contains("Ollama adresi eksik"));
        Files.createDirectories(reports);
        Files.writeString(reports.resolve("failed.txt"),"Tests run: 1, Failures: 1, Errors: 0, Skipped: 0\nTimeoutException");
        assertEquals(1,TestAjani.run(new String[]{output.toString()},Map.of(),reports));
        assertTrue(Files.readString(output).contains("Zaman aşımı"));
    }
    @Test void modelHatasiZorunlulukAyarinaGoreDegerlendirilir() throws Exception {
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
        server.createContext("/api/generate",e -> { e.sendResponseHeaders(500,-1); e.close(); });
        server.start();
        try {
            String url = "http://127.0.0.1:"+server.getAddress().getPort();
            String[] args = {temp.resolve("report.md").toString()};
            assertEquals(0,TestAjani.run(args,Map.of("OLLAMA_URL",url),temp.resolve("none")));
            assertEquals(1,TestAjani.run(args,Map.of("OLLAMA_URL",url,"REQUIRE_LLM","true"),temp.resolve("none")));
        } finally { server.stop(0); }
    }
    @Test void modelOnceligiRaporSirasinaYansir() throws Exception {
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
        server.createContext("/api/generate",e -> {
            byte[] body = "{\"response\":\"{\\\"priority\\\":\\\"OVERLAP\\\"}\"}".getBytes(StandardCharsets.UTF_8);
            e.sendResponseHeaders(200,body.length);
            try (var out = e.getResponseBody()) { out.write(body); }
        });
        server.start();
        try {
            Path output = temp.resolve("report.md");
            assertEquals(0,TestAjani.run(new String[]{output.toString()},
                Map.of("OLLAMA_URL","http://127.0.0.1:"+server.getAddress().getPort(),"REQUIRE_LLM","true"),temp.resolve("none")));
            String report = Files.readString(output);
            assertTrue(report.contains("Ollama destekli"));
            assertTrue(report.indexOf("| OVERLAP |") < report.indexOf("| NORMAL |"));
        } finally { server.stop(0); }
    }
    @Test void jsonKacisKarakterleriVeUnicodeCozulur() {
        String slash = "\\";
        String encoded = slash+"n"+slash+"r"+slash+"t"+slash+"b"+slash+"f"
            +slash+"/"+slash+slash+slash+"\""+slash+"u00d6";
        assertEquals("\n\r\t\b\f/\\\"Ö",TestAjani.unescapeJson(encoded));
    }
    @Test void eksikUnicodeVeBosMetinIslenir() {
        String slash = "\\";
        assertEquals("",TestAjani.unescapeJson(""));
        assertEquals(slash+"u12",TestAjani.unescapeJson(slash+"u12"));
        assertEquals(slash+"uZZZZ",TestAjani.unescapeJson(slash+"uZZZZ"));
        assertEquals("a",TestAjani.unescapeJson(slash+"a"));
        assertEquals("son"+slash,TestAjani.unescapeJson("son"+slash));
    }
}
