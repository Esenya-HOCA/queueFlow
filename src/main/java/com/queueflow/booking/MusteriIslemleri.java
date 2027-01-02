package com.queueflow.booking;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;

/** Customer-facing local workspace records. */
@Service
public class MusteriIslemleri {
    public record Profil(String ad, String soyad, String telefon) {}
    public record Bildirim(UUID id, String baslik, String icerik, String zaman, boolean okundu) {}
    public record Sikayet(UUID id, String konu, String aciklama, String durum, String yanit, String zaman) {}
    public record Kategori(UUID id, String ad, String aciklama) {}
    public record Ozet(int musteriler, int isletmeler, int randevular, int acikSikayetler) {}
    private final JdbcTemplate db;
    public MusteriIslemleri(JdbcTemplate db) { this.db=db; }
    public Profil profil(UUID user) {
        return db.queryForObject("select first_name,last_name,phone from users where id=?",
            (r,n)->new Profil(r.getString(1),r.getString(2),r.getString(3)),user);
    }
    @Transactional
    public void profilKaydet(UUID user,String ad,String soyad,String telefon) {
        if (ad==null || ad.isBlank() || ad.length()>100 || soyad==null || soyad.isBlank() || soyad.length()>100
            || (telefon!=null && telefon.length()>40)) throw new IllegalArgumentException("Profil bilgilerini kontrol edin.");
        db.update("update users set first_name=?,last_name=?,phone=?,updated_at=now() where id=?",
            ad.trim(),soyad.trim(),telefon,user);
    }
    public List<Bildirim> bildirimler(UUID user) {
        return db.query("select id,title,body,created_at,read_at from notifications where user_id=? order by created_at desc limit 50",
            (r,n)->new Bildirim(r.getObject(1,UUID.class),r.getString(2),r.getString(3),zaman(r.getTimestamp(4)),r.getTimestamp(5)!=null),user);
    }
    private String zaman(java.sql.Timestamp t) {
        return t.toInstant().atZone(ZoneId.of("Europe/Istanbul")).format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
    }
    @Transactional
    public void okundu(UUID user,UUID id) {
        if (db.update("update notifications set read_at=coalesce(read_at,now()) where id=? and user_id=?",id,user)!=1)
            throw new IllegalArgumentException("Bildirim bulunamadı.");
    }
    public List<Sikayet> sikayetler(UUID user) {
        return db.query("select id,subject,description,status,resolution_note,created_at from complaints where reporter_user_id=? order by created_at desc",
            (r,n)->new Sikayet(r.getObject(1,UUID.class),r.getString(2),r.getString(3),r.getString(4),r.getString(5),zaman(r.getTimestamp(6))),user);
    }
    @Transactional
    public void sikayetEkle(UUID user,String konu,String aciklama,UUID randevu) {
        if (konu==null || konu.isBlank() || konu.length()>180 || aciklama==null || aciklama.isBlank() || aciklama.length()>4000)
            throw new IllegalArgumentException("Konu ve açıklamayı kontrol edin.");
        UUID business=null;
        if (randevu!=null) {
            var rows=db.query("select business_id from appointments where id=? and customer_id=?",
                (r,n)->r.getObject(1,UUID.class),randevu,user);
            if (rows.isEmpty()) throw new IllegalArgumentException("Randevu bulunamadı.");
            business=rows.get(0);
        }
        db.update("insert into complaints(id,reporter_user_id,business_id,appointment_id,subject,description,status) values (?,?,?,?,?,?,'OPEN')",
            UUID.randomUUID(),user,business,randevu,konu.trim(),aciklama.trim());
    }
    @Transactional
    public void sikayetYanitla(UUID user,UUID id,String status,String note) {
        if (status==null || !Set.of("IN_REVIEW","RESOLVED").contains(status) || note==null || note.isBlank() || note.length()>4000)
            throw new IllegalArgumentException("Durum ve yanıtı kontrol edin.");
        if (db.update("update complaints set status=?,resolution_note=?,updated_at=now() where id=? and reporter_user_id=?",
            status,note.trim(),id,user)!=1) throw new IllegalArgumentException("Şikâyet bulunamadı.");
    }
    public Ozet ozet(UUID demoCustomer) {
        return new Ozet(
            db.queryForObject("select count(*) from users where role='CUSTOMER'",Integer.class),
            db.queryForObject("select count(*) from businesses",Integer.class),
            db.queryForObject("select count(*) from appointments",Integer.class),
            db.queryForObject("select count(*) from complaints where reporter_user_id=? and status<>'RESOLVED'",Integer.class,demoCustomer));
    }
    public List<Kategori> kategoriler() {
        return db.query("select id,name,description from business_categories order by name",
            (r,n)->new Kategori(r.getObject(1,UUID.class),r.getString(2),r.getString(3)));
    }
    @Transactional
    public void kategoriKaydet(UUID id,String ad,String aciklama) {
        if (ad==null || ad.isBlank() || ad.length()>120 || (aciklama!=null && aciklama.length()>2000))
            throw new IllegalArgumentException("Kategori bilgilerini kontrol edin.");
        if (id==null) {
            UUID key=UUID.randomUUID();
            db.update("insert into business_categories(id,name,slug,description) values (?,?,?,?)",
                key,ad.trim(),"kategori-"+key,aciklama);
        } else if (db.update("update business_categories set name=?,description=? where id=?",ad.trim(),aciklama,id)!=1)
            throw new IllegalArgumentException("Kategori bulunamadı.");
    }
}
