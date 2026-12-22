# QueueFlow — Gereksinim Analizi ve Sistem Tasarımı

**Sürüm:** 0.1 (Gün 1 tasarım taslağı)  
**Durum:** Karar bekleyen iş politikaları açıkça işaretlenmiştir.  
**Teknoloji hedefi:** Java 17, Spring Boot, Maven, PostgreSQL, Spring Security, Spring Data JPA, Thymeleaf, Bootstrap, JUnit 5, Mockito, Selenium, GitHub Actions, Docker, Ollama.

Bu doküman seti kod değildir; 10 günlük temel teslim için doğrulanabilir tasarım önerisidir. İşletme politikası olarak verilmemiş seçenekler **öneri** etiketi taşır ve ürün kararı olmadan kesin iş kuralı sayılmaz.

## Doküman haritası

- [Kapsam, senaryolar ve gereksinimler](01-scope-requirements.md)
- [Modüller, roller ve ekran akışları](02-modules-roles-flows.md)
- [Veri modeli ve ER diyagramı](03-data-model.md)
- [API taslağı](04-api.md)
- [Mimari ve test stratejisi](05-architecture-testing.md)
- [AI Agent ve CI/CD](06-ai-cicd.md)
- [Açık kararlar ve 10 günlük teslim sınırı](07-decisions-and-scope.md)

## Tasarım temelleri

Katmanlar: Controller → Service → Repository → PostgreSQL; Entity/DTO ayrımı, Mapper, Security, Exception ve Config paketleri. Controller web/API sınırıdır; iş kuralları servislerde uygulanır. DTO dış sözleşme, Entity kalıcılık modelidir. Veri erişimi Spring Data JPA ile yapılır. Thymeleaf/Bootstrap arayüzü aynı servis katmanını çağırır. REST endpoint taslağı ayrıca verilmiştir.

### İzlenebilirlik

Her FR, ilgili modül ve doğrulayıcı test türüyle eşleştirilmiştir. NFR ve BR için de doğrulama yöntemi belirtilmiştir. Test türleri: **U** unit, **I** integration, **E** Selenium E2E. Entegrasyonlarda PostgreSQL uyumlu gerçek veritabanı (tercihen Testcontainers; mevcut ortam kararı bekler) kullanılmalıdır.
