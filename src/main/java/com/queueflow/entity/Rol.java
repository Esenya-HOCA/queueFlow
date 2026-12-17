package com.queueflow.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "roles")
public class Rol extends TemelVarlik {
    @Column(name = "name", nullable = false, unique = true, length = 30) private String ad;
    protected Rol() { }
    public Rol(UUID kimlik) { super(kimlik); }
    public String adiAl() { return ad; } public void adiAyarla(String ad) { this.ad = ad; }
}






