package com.queueflow.agent;

import com.queueflow.scheduling.RezervasyonKurallari;
import com.queueflow.scheduling.RezervasyonKurallari.*;
import java.net.URI;
import java.net.http.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import java.util.regex.Pattern;

/** Executes a bounded catalog of functional scenarios. Ollama may prioritize extra cases. */
public class TestAjani {
    private static final Instant NOW = Instant.parse("2030-01-07T05:00:00Z");
    private static final ZoneId ZONE = ZoneId.of("Europe/Istanbul");
    private static final List<Mesai> HOURS = List.of(new Mesai(DayOfWeek.MONDAY, LocalTime.of(9,0), LocalTime.of(17,0)));
    private static final Instant START = Instant.parse("2030-01-07T06:00:00Z");
    record Case(String id, Instant start, List<Aralik> leaves, List<Aralik> booked, String expected) {}
    private static List<Case> catalog() {
        var slot = new Aralik(START, START.plusSeconds(1800));
        return List.of(
            new Case("NORMAL", START, List.of(), List.of(), "UYGUN"),
            new Case("PAST", NOW, List.of(), List.of(), "GECERSIZ_ZAMAN"),
            new Case("OVERLAP", START, List.of(), List.of(slot), "SAAT_DOLU"),
            new Case("LEAVE", START, List.of(slot), List.of(), "IZIN"),
            new Case("CLOSED", START.minusSeconds(60), List.of(), List.of(), "MESAI_DISI"),
            new Case("ADJACENT", START.plusSeconds(1800), List.of(), List.of(slot), "UYGUN"),
            new Case("CLOSING", START.plusSeconds(8 * 3600 - 1800), List.of(), List.of(), "UYGUN"),
            new Case("AFTER_CLOSE", START.plusSeconds(8 * 3600 - 60), List.of(), List.of(), "MESAI_DISI")
        );
    }
    private static String unescapeJson(String s) {
        StringBuilder out = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch == '\\' && i + 1 < s.length()) {
                char next = s.charAt(++i);
                switch (next) {
                    case '"' -> out.append('"');
                    case '\\' -> out.append('\\');
                    case '/' -> out.append('/');
                    case 'n' -> out.append('\n');
                    case 'r' -> out.append('\r');
                    case 't' -> out.append('\t');
                    case 'b' -> out.append('\b');
                    case 'f' -> out.append('\f');
                    case 'u' -> {
                        if (i + 4 < s.length()) {
                            String hex = s.substring(i + 1, i + 5);
                            try {
                                out.append((char) Integer.parseInt(hex, 16));
                                i += 4;
                            } catch (NumberFormatException e) {
                                out.append("\\u").append(hex);
                                i += 4;
                            }
                        } else {
                            out.append("\\u");
                        }
                    }
                    default -> out.append(next);
                }
            } else {
                out.append(ch);
            }
        }
        return out.toString();
    }
    private static String askModel(String url, String model) throws Exception {
        if (!model.matches("[a-zA-Z0-9._:/-]+")) throw new IllegalArgumentException("Model adı geçersiz");
        String schema = "{\"type\":\"object\",\"properties\":{" +
            "\"priority\":{\"type\":\"string\",\"enum\":[\"ADJACENT\",\"CLOSING\",\"AFTER_CLOSE\"]}," +
            "\"additional\":{\"type\":\"array\",\"items\":{\"type\":\"string\",\"enum\":[\"ADJACENT\",\"CLOSING\",\"AFTER_CLOSE\"]}}" +
            "},\"required\":[\"priority\"]}";
        String body = "{\"model\":\"" + model + "\",\"stream\":false," +
            "\"format\":" + schema + "," +
            "\"options\":{\"temperature\":0,\"num_predict\":128},\"prompt\":\"" +
            "Select appointment boundary test cases to prioritize from: ADJACENT, CLOSING, AFTER_CLOSE. " +
            "Return JSON with required priority and optional additional array.\"}";
        var request = HttpRequest.newBuilder(URI.create(url + "/api/generate"))
            .timeout(Duration.ofSeconds(180)).header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(body)).build();
        var response = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build()
            .send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) throw new IllegalStateException("Ollama HTTP " + response.statusCode());
        // Only known scenario identifiers can affect execution.
        if (!response.body().contains("\"response\"")) throw new IllegalStateException("Ollama yanıtı geçersiz");
        var match = Pattern.compile("\"response\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"").matcher(response.body());
        if (!match.find()) throw new IllegalStateException("Ollama yanıtı eksik");
        String selected = unescapeJson(match.group(1)).toUpperCase(Locale.ROOT);
        if (List.of("ADJACENT", "CLOSING", "AFTER_CLOSE").stream().noneMatch(selected::contains)) {
            String preview = selected.replaceAll("\\s+", " ").trim();
            if (preview.length() > 160) preview = preview.substring(0, 160) + "...";
            throw new IllegalStateException("Geçerli senaryo seçilmedi (yanıt: " + preview + ")");
        }
        return selected;
    }
    public static void main(String[] args) throws Exception {
        var cases = new ArrayList<>(catalog());
        String url = System.getenv("OLLAMA_URL");
        String mode = "Yerel senaryo kataloğu";
        boolean modelFailure = false;
        if (url != null && !url.isBlank()) {
            try {
                String answer = askModel(url, System.getenv().getOrDefault("OLLAMA_MODEL", "qwen2.5:0.5b"));
                var selected = new ArrayList<>(cases.subList(5, cases.size()).stream()
                    .filter(c -> answer.contains(c.id())).toList());
                cases.subList(5, cases.size()).clear();
                cases.addAll(selected);
                mode = "Ollama destekli ek senaryo seçimi";
            } catch (Exception e) {
                System.err.println("Ollama isteği başarısız: " + e.getClass().getSimpleName() + ": " + e.getMessage());
                mode = "Ollama kullanılamadı, yerel katalog çalıştırıldı";
                modelFailure = Boolean.parseBoolean(System.getenv("REQUIRE_LLM"));
            }
        } else if (Boolean.parseBoolean(System.getenv("REQUIRE_LLM"))) {
            modelFailure = true;
            mode = "Ollama adresi eksik";
        }
        int failed = 0;
        StringBuilder report = new StringBuilder("# AI test raporu\n\nÇalışma biçimi: " + mode + "\n\n| Senaryo | Sonuç | Beklenen | Gerçek |\n|---|---|---|---|\n");
        for (Case c : cases) {
            String actual;
            try {
                actual = RezervasyonKurallari.kontrol(NOW, c.start(), 30, ZONE, HOURS, c.leaves(), c.booked());
            } catch (RuntimeException e) { actual = "HATA"; }
            boolean pass = c.expected().equals(actual);
            if (!pass) failed++;
            report.append("| ").append(c.id()).append(" | ").append(pass ? "PASS" : "FAIL")
                .append(" | ").append(c.expected()).append(" | ").append(actual).append(" |\n");
        }
        report.append("\nBaşarısız senaryo: ").append(failed).append("\n");
        if (modelFailure) report.append("\nZorunlu LLM bağlantısı başarısız.\n");
        Path out = Path.of(args.length > 0 ? args[0] : "target/ai-report.md");
        if (out.getParent() != null) Files.createDirectories(out.getParent());
        Files.writeString(out, report.toString());
        System.out.println(report);
        if (failed > 0 || modelFailure) System.exit(1);
    }
}
