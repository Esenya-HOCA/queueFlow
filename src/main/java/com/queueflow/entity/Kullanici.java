package com.queueflow.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "users")
public class Kullanici extends TemelVarlik {
    @Column(name = "email", nullable = false, unique = true, length = 320) private String eposta;
    @Column(name = "password_hash", nullable = false, length = 255) private String parolaOzeti;
    @Column(name = "first_name", nullable = false, length = 100) private String ad;
    @Column(name = "last_name", nullable = false, length = 100) private String soyad;
    @Column(name = "phone", length = 40) private String telefon;
    @Column(name = "role", nullable = false, length = 30) private String rol;
    @Column(name = "enabled", nullable = false) private boolean etkin = true;
    protected Kullanici() { }
    public Kullanici(UUID kimlik) { super(kimlik); }
    public String epostayiAl() { return eposta; } public void epostayiAyarla(String eposta) { this.eposta = eposta; }
    public String parolaOzetiniAl() { return parolaOzeti; } public void parolaOzetiniAyarla(String deger) { parolaOzeti = deger; }
    public String adiAl() { return ad; } public void adiAyarla(String deger) { ad = deger; }
    public String soyadiAl() { return soyad; } public void soyadiAyarla(String deger) { soyad = deger; }
    public String telefonuAl() { return telefon; } public void telefonuAyarla(String telefon) { this.telefon = telefon; }
    public String roluAl() { return rol; } public void roluAyarla(String rol) { this.rol = rol; }
    public boolean etkinMi() { return etkin; } public void etkinligiAyarla(boolean etkin) { this.etkin = etkin; }
}






