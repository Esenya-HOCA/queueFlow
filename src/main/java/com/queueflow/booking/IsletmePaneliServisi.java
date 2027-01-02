package com.queueflow.booking;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;

/** Read models and local workspace operations for the business dashboard. */
@Service
public class IsletmePaneliServisi {
    public record Isletme(UUID id, String ad, String kategori, String adres, String bolge) {}
    public record Hizmet(UUID id, String ad, String aciklama, int dakika, BigDecimal fiyat, String para, boolean etkin) {}
    public record EkipUyesi(UUID id, String ad, String unvan, boolean etkin) {}
    public record Mesai(int gun, String acilis, String kapanis, boolean etkin) {}
    public record AjandaSatiri(UUID id, String musteri, String hizmet, String calisan, String baslangic, String bitis, String durum, String not) {}
    public record BildirimSatiri(String baslik, String icerik, String zaman) {}
    public record IzinSatiri(UUID id, String calisan, String baslangic, String bitis, String durum, String neden) {}
    public record Profil(String ad,String aciklama,String adres,String telefon) {}
    private final JdbcTemplate db;
    private final Clock clock;
    public IsletmePaneliServisi(JdbcTemplate db, Clock clock) { this.db=db; this.clock=clock; }

    public List<Isletme> isletmeler(String arama) {
        return db.query("""
            select b.id,b.name,c.name,b.address,b.timezone from businesses b
            join business_categories c on c.id=b.category_id
            where b.status='ACTIVE' and (?='' or lower(b.name) like ? or lower(c.name) like ?)
            order by b.name
            """, (r,n)->new Isletme(r.getObject(1,UUID.class),r.getString(2),r.getString(3),r.getString(4),r.getString(5)),
            arama,"%"+arama.toLowerCase(Locale.ROOT)+"%","%"+arama.toLowerCase(Locale.ROOT)+"%");
    }
    public List<Hizmet> hizmetler(UUID id) {
        return db.query("select id,name,description,duration_minutes,price,currency,active from services where business_id=? order by name",
            (r,n)->new Hizmet(r.getObject(1,UUID.class),r.getString(2),r.getString(3),r.getInt(4),r.getBigDecimal(5),r.getString(6),r.getBoolean(7)),id);
    }
    public List<EkipUyesi> ekip(UUID id) {
        return db.query("""
            select e.id,concat(u.first_name,' ',u.last_name),e.title,e.active
            from business_employees e join users u on u.id=e.user_id
            where e.business_id=? order by u.first_name
            """,(r,n)->new EkipUyesi(r.getObject(1,UUID.class),r.getString(2),r.getString(3),r.getBoolean(4)),id);
    }
    public Profil profil(UUID id) {
        return db.queryForObject("select name,description,address,phone from businesses where id=?",
            (r,n)->new Profil(r.getString(1),r.getString(2),r.getString(3),r.getString(4)),id);
    }
    @Transactional
    public void profilKaydet(UUID id,String ad,String aciklama,String adres,String telefon) {
        if (ad==null || ad.isBlank() || ad.length()>180 || adres==null || adres.isBlank() || adres.length()>2000
            || (aciklama!=null && aciklama.length()>4000) || (telefon!=null && telefon.length()>40))
            throw new IllegalArgumentException("İşletme bilgilerini kontrol edin.");
        if (db.update("update businesses set name=?,description=?,address=?,phone=? where id=?",
            ad.trim(),aciklama,adres.trim(),telefon,id)!=1) throw new IllegalArgumentException("İşletme bulunamadı.");
    }
    @Transactional
    public void hizmetKaydet(UUID business,UUID id,String ad,int dakika,BigDecimal fiyat,String aciklama) {
        if (ad==null || ad.isBlank() || ad.length()>160 || dakika<5 || dakika>480 || fiyat==null
            || fiyat.signum()<0 || fiyat.compareTo(new BigDecimal("9999999999.99"))>0 || (aciklama!=null && aciklama.length()>2000))
            throw new IllegalArgumentException("Hizmet bilgilerini kontrol edin.");
        if (db.update("update services set name=?,duration_minutes=?,price=?,description=? where id=? and business_id=?",
            ad.trim(),dakika,fiyat,aciklama,id,business)!=1) throw new IllegalArgumentException("Hizmet bulunamadı.");
    }
    @Transactional
    public void ekipKaydet(UUID business,UUID employee,String unvan,boolean etkin) {
        if (unvan==null || unvan.isBlank() || unvan.length()>120) throw new IllegalArgumentException("Unvanı kontrol edin.");
        if (!etkin && db.queryForObject("select count(*) from appointments where employee_id=? and status='CONFIRMED' and starts_at>now()",
            Integer.class,employee)>0) throw new IllegalArgumentException("Gelecek randevuları olan çalışan pasifleştirilemez.");
        if (db.update("update business_employees set title=?,active=? where id=? and business_id=?",
            unvan.trim(),etkin,employee,business)!=1) throw new IllegalArgumentException("Çalışan bulunamadı.");
    }
    public List<Mesai> mesai(UUID id) {
        return db.query("select day_of_week,opens_at,closes_at,active from business_working_hours where business_id=? order by day_of_week,opens_at",
            (r,n)->new Mesai(r.getInt(1),r.getTime(2).toLocalTime().toString(),r.getTime(3).toLocalTime().toString(),r.getBoolean(4)),id);
    }
    public List<AjandaSatiri> ajanda(Isletme b, LocalDate gun) {
        ZoneId zone=ZoneId.of(b.bolge());
        return db.query("""
            select a.id,concat(c.first_name,' ',c.last_name),s.name,concat(eu.first_name,' ',eu.last_name),
                   a.starts_at,a.ends_at,a.status,a.customer_note
            from appointments a join users c on c.id=a.customer_id join services s on s.id=a.service_id
            join business_employees e on e.id=a.employee_id join users eu on eu.id=e.user_id
            where a.business_id=? and a.starts_at>=? and a.starts_at<? order by a.starts_at
            """,(r,n)->new AjandaSatiri(r.getObject(1,UUID.class),r.getString(2),r.getString(3),r.getString(4),
                r.getTimestamp(5).toInstant().atZone(zone).toLocalTime().toString(),
                r.getTimestamp(6).toInstant().atZone(zone).toLocalTime().toString(),r.getString(7),r.getString(8)),
            b.id(),Timestamp.from(gun.atStartOfDay(zone).toInstant()),Timestamp.from(gun.plusDays(1).atStartOfDay(zone).toInstant()));
    }
    public List<BildirimSatiri> bildirimler(UUID user) {
        return db.query("select title,body,created_at from notifications where user_id=? order by created_at desc limit 50",
            (r,n)->new BildirimSatiri(r.getString(1),r.getString(2),r.getTimestamp(3).toInstant().atZone(ZoneId.of("Europe/Istanbul")).toLocalDateTime().toString()),user);
    }
    public List<IzinSatiri> izinler(Isletme b) {
        ZoneId zone=ZoneId.of(b.bolge());
        return db.query("""
            select l.id,concat(u.first_name,' ',u.last_name),l.starts_at,l.ends_at,l.status,l.reason
            from employee_leaves l join business_employees e on e.id=l.business_employee_id
            join users u on u.id=e.user_id where e.business_id=? order by l.starts_at desc limit 100
            """,(r,n)->new IzinSatiri(r.getObject(1,UUID.class),r.getString(2),
            r.getTimestamp(3).toInstant().atZone(zone).toLocalDateTime().toString(),
            r.getTimestamp(4).toInstant().atZone(zone).toLocalDateTime().toString(),r.getString(5),r.getString(6)),b.id());
    }
    @Transactional
    public void izinEkle(Isletme business, UUID employee, LocalDateTime start, LocalDateTime end, String reason) {
        if (start==null || end==null || !start.isBefore(end) || (reason!=null && reason.length()>2000))
            throw new IllegalArgumentException("İzin tarihlerini ve açıklamayı kontrol edin.");
        ZoneId zone=ZoneId.of(business.bolge());
        Instant from=start.atZone(zone).toInstant(), to=end.atZone(zone).toInstant();
        if (!from.isBefore(to) || from.isBefore(clock.instant()))
            throw new IllegalArgumentException("İzin gelecekte ve geçerli bir aralıkta olmalıdır.");
        if (db.query("select id from business_employees where id=? and business_id=? and active for update",
            (r,n)->r.getObject(1,UUID.class),employee,business.id()).isEmpty())
            throw new IllegalArgumentException("Çalışan bulunamadı.");
        int bookings=db.queryForObject("""
            select count(*) from appointments where employee_id=? and status='CONFIRMED' and starts_at<? and ends_at>?
            """,Integer.class,employee,Timestamp.from(to),Timestamp.from(from));
        int leaves=db.queryForObject("""
            select count(*) from employee_leaves where business_employee_id=? and status='APPROVED' and starts_at<? and ends_at>?
            """,Integer.class,employee,Timestamp.from(to),Timestamp.from(from));
        if (bookings>0 || leaves>0) throw new IllegalArgumentException("Bu aralıkta randevu veya onaylı izin bulunuyor.");
        db.update("insert into employee_leaves(id,business_employee_id,starts_at,ends_at,status,reason) values (?,?,?,?,'APPROVED',?)",
            UUID.randomUUID(),employee,Timestamp.from(from),Timestamp.from(to),reason);
    }
    @Transactional
    public void izinKaldir(UUID business, UUID leave) {
        int updated=db.update("""
            update employee_leaves set status='CANCELLED' where id=? and status='APPROVED'
            and business_employee_id in (select id from business_employees where business_id=?)
            """,leave,business);
        if (updated!=1) throw new IllegalArgumentException("Onaylı izin bulunamadı.");
    }
    @Transactional
    public void hizmetEkle(UUID business, String ad, int dakika, BigDecimal fiyat, String aciklama) {
        if (ad==null || ad.isBlank() || ad.length()>160 || dakika<5 || dakika>480 || fiyat==null
            || fiyat.signum()<0 || fiyat.compareTo(new BigDecimal("9999999999.99"))>0 || (aciklama!=null && aciklama.length()>2000))
            throw new IllegalArgumentException("Hizmet bilgilerini kontrol edin.");
        db.update("insert into services(id,business_id,name,description,duration_minutes,price,currency,active) values (?,?,?,?,?,?,'TRY',true)",
            UUID.randomUUID(),business,ad.trim(),aciklama,dakika,fiyat);
    }
    @Transactional
    public void hizmetDurumu(UUID business, UUID hizmet, boolean etkin) {
        if (db.update("update services set active=? where id=? and business_id=?",etkin,hizmet,business)!=1)
            throw new IllegalArgumentException("Hizmet bulunamadı.");
    }
    @Transactional
    public void mesaiKaydet(UUID business, int gun, LocalTime acilis, LocalTime kapanis, boolean etkin) {
        if (gun<1 || gun>7 || acilis==null || kapanis==null || !acilis.isBefore(kapanis))
            throw new IllegalArgumentException("Açılış saati kapanıştan önce olmalıdır.");
        if (db.queryForObject("select count(*) from business_working_hours where business_id=? and day_of_week=?",Integer.class,business,gun)>1)
            throw new IllegalArgumentException("Birden fazla aralığı olan gün bu ekrandan değiştirilemez.");
        // Keep existing rows and update the day's configured interval.
        int updated=db.update("update business_working_hours set opens_at=?,closes_at=?,active=? where business_id=? and day_of_week=?",
            acilis,kapanis,etkin,business,gun);
        if (updated==0) db.update("insert into business_working_hours(id,business_id,day_of_week,opens_at,closes_at,active) values (?,?,?,?,?,?)",
            UUID.randomUUID(),business,gun,acilis,kapanis,etkin);
    }
    @Transactional
    public void tamamla(UUID business, UUID appointment) {
        var rows=db.queryForList("""
            select a.customer_id,a.starts_at,b.owner_id from appointments a join businesses b on b.id=a.business_id
            where a.id=? and a.business_id=? and a.status='CONFIRMED' for update
            """,appointment,business);
        if (rows.isEmpty() || clock.instant().isBefore(((Timestamp)rows.get(0).get("starts_at")).toInstant()))
            throw new IllegalArgumentException("Yalnızca başlamış, onaylı randevular tamamlanabilir.");
        var row=rows.get(0);
        db.update("update appointments set status='COMPLETED',updated_at=now() where id=?",appointment);
        db.update("insert into appointment_status_history(id,appointment_id,from_status,to_status,actor_user_id) values (?,?,'CONFIRMED','COMPLETED',?)",
            UUID.randomUUID(),appointment,row.get("owner_id"));
        db.update("insert into notifications(id,user_id,appointment_id,type,title,body) values (?,?,?,'APPOINTMENT',?,?)",
            UUID.randomUUID(),row.get("customer_id"),appointment,"Randevu tamamlandı","Hizmet tamamlandı.");
    }
}
