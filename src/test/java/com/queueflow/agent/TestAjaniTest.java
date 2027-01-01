package com.queueflow.agent;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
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
    }
    @Test void tumTemelSinirSenaryolariKatalogdaBulunur() {
        var ids = TestAjani.catalog().stream().map(TestAjani.Case::id).toList();
        assertEquals(ids.size(),ids.stream().distinct().count());
        assertTrue(ids.containsAll(java.util.List.of("NORMAL","PAST","OVERLAP","LEAVE","AT_CLOSE","PARTIAL_OVERLAP")));
    }
}
