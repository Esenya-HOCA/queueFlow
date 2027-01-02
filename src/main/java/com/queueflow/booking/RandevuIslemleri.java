package com.queueflow.booking;

import com.queueflow.scheduling.RezervasyonKurallari;
import com.queueflow.scheduling.RezervasyonKurallari.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.stream.IntStream;

/** Business calendars and appointment lifecycle. All writes are transactional. */
@Service
public class RandevuIslemleri {
    public record Isletme(UUID id, String ad, String adres, String bolge) {}
    public record Hizmet(UUID id, String ad, int dakika, BigDecimal fiyat, String para) {}
    public record Calisan(UUID id, String ad) {}
    public record Randevu(UUID id, String isletme, String hizmet, String calisan,
                          Instant baslangic, Instant bitis, String durum, String bolge) {}
    public record GecmisSatiri(String onceki, String sonraki, String not, Instant zaman) {}
    private record Plan(UUID isletme, int dakika, ZoneId bolge) {}
    private final JdbcTemplate db;
    private final Clock clock;
    public RandevuIslemleri(JdbcTemplate db, Clock clock) { this.db = db; this.clock = clock; }

    public List<Isletme> isletmeler() {
        return db.query("select id,name,address,timezone from businesses where status='ACTIVE' order by name",
            (r,n) -> new Isletme(r.getObject(1,UUID.class),r.getString(2),r.getString(3),r.getString(4)));
    }
    public List<Hizmet> hizmetler(UUID id) {
        return db.query("select s.id,s.name,s.duration_minutes,s.price,s.currency from services s join businesses b on b.id=s.business_id where b.id=? and b.status='ACTIVE' and s.active order by s.name",
            (r,n) -> new Hizmet(r.getObject(1,UUID.class),r.getString(2),r.getInt(3),r.getBigDecimal(4),r.getString(5)), id);
    }
    public List<Calisan> calisanlar(UUID id) {
        return db.query("select e.id,concat(u.first_name,' ',u.last_name) from business_employees e join users u on u.id=e.user_id join businesses b on b.id=e.business_id where b.id=? and b.status='ACTIVE' and e.active and u.enabled order by u.first_name",
            (r,n) -> new Calisan(r.getObject(1,UUID.class),r.getString(2)), id);
    }
    private Plan plan(UUID hizmet, UUID calisan) {
        return db.query("""
            select b.id,s.duration_minutes,b.timezone from services s
            join businesses b on b.id=s.business_id
            join business_employees e on e.business_id=b.id
            join users u on u.id=e.user_id
            where s.id=? and e.id=? and s.active and e.active and u.enabled and b.status='ACTIVE'
            """, (r,n) -> new Plan(r.getObject(1,UUID.class),r.getInt(2),ZoneId.of(r.getString(3))), hizmet, calisan)
            .stream().findFirst().orElseThrow(() -> new IllegalArgumentException("Hizmet veya çalışan bulunamadı."));
    }
    private List<Mesai> mesai(UUID isletme) {
        return db.query("select day_of_week,opens_at,closes_at from business_working_hours where business_id=? and active",
            (r,n) -> new Mesai(DayOfWeek.of(r.getInt(1)),r.getObject(2,LocalTime.class),r.getObject(3,LocalTime.class)), isletme);
    }
    private List<Aralik> araliklar(String sql, Object... args) {
        return db.query(sql, (r,n) -> new Aralik(r.getTimestamp(1).toInstant(),r.getTimestamp(2).toInstant()), args);
    }
    private List<Aralik> izinler(Plan p, UUID calisan) {
        var sonuc = new ArrayList<>(araliklar("select starts_at,ends_at from employee_leaves where business_employee_id=? and status='APPROVED'",calisan));
        sonuc.addAll(araliklar("select starts_at,ends_at from business_holidays where business_id=?",p.isletme()));
        return sonuc;
    }
    private List<Aralik> dolu(UUID calisan) {
        return araliklar("select starts_at,ends_at from appointments where employee_id=? and status in ('CONFIRMED','COMPLETED')",calisan);
    }
    private void calisaniKilitle(UUID calisan) {
        if (db.query("select id from business_employees where id=? for update",
                (r,n) -> r.getObject(1,UUID.class),calisan).isEmpty())
            throw new IllegalArgumentException("Çalışan bulunamadı.");
    }
    public List<Instant> musait(UUID hizmet, UUID calisan, LocalDate gun) {
        Plan p = plan(hizmet,calisan);
        var hours = mesai(p.isletme()); var leaves = izinler(p,calisan); var booked = dolu(calisan);
        Instant now = clock.instant();
        return IntStream.range(0,48).mapToObj(i -> gun.atStartOfDay().plusMinutes(i * 30L).atZone(p.bolge()).toInstant())
            .filter(t -> RezervasyonKurallari.kontrol(now,t,p.dakika(),p.bolge(),hours,leaves,booked).equals("UYGUN")).toList();
    }
    /** Move an existing appointment without changing its employee or service. */
    @Transactional
    public void yenidenPlanla(UUID musteri, UUID id, Instant yeniBaslangic) {
        if (yeniBaslangic == null) throw new IllegalArgumentException("Başlangıç zamanı gerekli.");
        var rows = db.queryForList("select employee_id,service_id,status,starts_at from appointments where id=? and customer_id=?",
            id,musteri);
        if (rows.isEmpty()) throw new IllegalArgumentException("Randevu bulunamadı.");
        var row = rows.get(0);
        UUID employee = (UUID) row.get("employee_id"), service = (UUID) row.get("service_id");
        calisaniKilitle(employee);
        var locked = db.queryForList("select status,starts_at from appointments where id=? and customer_id=? for update",id,musteri);
        if (locked.isEmpty() || !"CONFIRMED".equals(locked.get(0).get("status"))
            || !clock.instant().isBefore(((Timestamp)locked.get(0).get("starts_at")).toInstant()))
            throw new IllegalArgumentException("Randevu yeniden planlanamaz.");
        Plan p = plan(service,employee);
        var other = araliklar("select starts_at,ends_at from appointments where employee_id=? and id<>? and status in ('CONFIRMED','COMPLETED')",
            employee,id);
        String result = RezervasyonKurallari.kontrol(clock.instant(),yeniBaslangic,p.dakika(),p.bolge(),mesai(p.isletme()),izinler(p,employee),other);
        if (!result.equals("UYGUN")) throw new IllegalArgumentException(result);
        db.update("update appointments set starts_at=?,ends_at=?,updated_at=now() where id=?",
            Timestamp.from(yeniBaslangic),Timestamp.from(yeniBaslangic.plusSeconds(p.dakika()*60L)),id);
        db.update("insert into appointment_status_history(id,appointment_id,from_status,to_status,actor_user_id,note) values (?,?, 'CONFIRMED','CONFIRMED',?,?)",
            UUID.randomUUID(),id,musteri,"Randevu yeniden planlandı.");
        db.update("insert into notifications(id,user_id,appointment_id,type,title,body) values (?,?,?,'APPOINTMENT',?,?)",
            UUID.randomUUID(),musteri,id,"Randevu yeniden planlandı",yeniBaslangic.toString());
    }
    public List<Instant> yenidenPlanlamaSaatleri(UUID musteri, UUID id, LocalDate gun) {
        var rows = db.queryForList("select employee_id,service_id from appointments where id=? and customer_id=? and status='CONFIRMED'",id,musteri);
        if (rows.isEmpty()) return List.of();
        return musait((UUID)rows.get(0).get("service_id"),(UUID)rows.get(0).get("employee_id"),gun);
    }
    @Transactional
    public UUID olustur(UUID musteri, UUID hizmet, UUID calisan, Instant baslangic, String not) {
        if (baslangic == null || (not != null && not.length() > 2000)) throw new IllegalArgumentException("Geçersiz randevu bilgisi.");
        // Serialize bookings for the same employee, including requests from different application instances.
        calisaniKilitle(calisan);
        Plan p = plan(hizmet,calisan);
        if (db.queryForObject("select count(*) from users where id=? and role='CUSTOMER' and enabled",Integer.class,musteri) != 1)
            throw new IllegalArgumentException("Müşteri bulunamadı.");
        String sonuc = RezervasyonKurallari.kontrol(clock.instant(),baslangic,p.dakika(),p.bolge(),mesai(p.isletme()),izinler(p,calisan),dolu(calisan));
        if (!sonuc.equals("UYGUN")) throw new IllegalArgumentException(sonuc);
        UUID id = UUID.randomUUID();
        db.update("insert into appointments(id,customer_id,business_id,employee_id,service_id,starts_at,ends_at,status,customer_note) values (?,?,?,?,?,?,?,'CONFIRMED',?)",
            id,musteri,p.isletme(),calisan,hizmet,Timestamp.from(baslangic),Timestamp.from(baslangic.plusSeconds(p.dakika()*60L)),not);
        kaydet(id,musteri,null,"CONFIRMED");
        return id;
    }
    private void kaydet(UUID id, UUID musteri, String eski, String yeni) {
        db.update("insert into appointment_status_history(id,appointment_id,from_status,to_status,actor_user_id) values (?,?,?,?,?)",
            UUID.randomUUID(),id,eski,yeni,musteri);
        db.update("insert into notifications(id,user_id,appointment_id,type,title,body) values (?,?,?,'APPOINTMENT',?,?)",
            UUID.randomUUID(),musteri,id,"Randevu güncellendi",yeni);
    }
    @Transactional
    public void degistir(UUID musteri, UUID id, String hedef) {
        if (hedef == null || !Set.of("CANCELLED","COMPLETED").contains(hedef)) throw new IllegalArgumentException("Geçersiz durum.");
        var rows = db.queryForList("select status,starts_at from appointments where id=? and customer_id=? for update",id,musteri);
        if (rows.isEmpty() || !"CONFIRMED".equals(rows.get(0).get("status"))) throw new IllegalArgumentException("Randevu bulunamadı veya durum değiştirilemez.");
        Instant baslangic = ((Timestamp) rows.get(0).get("starts_at")).toInstant();
        if (hedef.equals("CANCELLED") && !clock.instant().isBefore(baslangic)) throw new IllegalArgumentException("Başlayan randevu iptal edilemez.");
        if (hedef.equals("COMPLETED") && clock.instant().isBefore(baslangic)) throw new IllegalArgumentException("Randevu henüz başlamadı.");
        db.update("update appointments set status=?,updated_at=now() where id=?",hedef,id);
        kaydet(id,musteri,"CONFIRMED",hedef);
    }
    public List<Randevu> listele(UUID musteri) {
        return db.query("""
            select a.id,b.name,s.name,concat(u.first_name,' ',u.last_name),a.starts_at,a.ends_at,a.status,b.timezone
            from appointments a join businesses b on b.id=a.business_id join services s on s.id=a.service_id
            join business_employees e on e.id=a.employee_id join users u on u.id=e.user_id
            where a.customer_id=? order by a.starts_at desc
            """, (r,n) -> new Randevu(r.getObject(1,UUID.class),r.getString(2),r.getString(3),r.getString(4),
                r.getTimestamp(5).toInstant(),r.getTimestamp(6).toInstant(),r.getString(7),r.getString(8)),musteri);
    }
    public List<GecmisSatiri> gecmis(UUID musteri, UUID randevu) {
        return db.query("""
            select h.from_status,h.to_status,h.note,h.changed_at
            from appointment_status_history h join appointments a on a.id=h.appointment_id
            where a.customer_id=? and a.id=? order by h.changed_at,h.id
            """,(r,n)->new GecmisSatiri(r.getString(1),r.getString(2),r.getString(3),r.getTimestamp(4).toInstant()),musteri,randevu);
    }
    @Transactional
    public void degerlendir(UUID musteri, UUID id, int puan, String yorum) {
        if (puan < 1 || puan > 5 || (yorum != null && yorum.length() > 2000)) throw new IllegalArgumentException("Geçersiz değerlendirme.");
        var rows = db.queryForList("select business_id from appointments where id=? and customer_id=? and status='COMPLETED' for update",id,musteri);
        if (rows.isEmpty()) throw new IllegalArgumentException("Tamamlanmış randevu bulunamadı.");
        if (db.queryForObject("select count(*) from reviews where appointment_id=?",Integer.class,id) != 0)
            throw new IllegalArgumentException("Randevu zaten değerlendirildi.");
        db.update("insert into reviews(id,appointment_id,customer_id,business_id,rating,comment,moderation_status) values (?,?,?,?,?,?,'PENDING')",
            UUID.randomUUID(),id,musteri,rows.get(0).get("business_id"),puan,yorum);
    }
}
