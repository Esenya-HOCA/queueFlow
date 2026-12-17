package com.queueflow.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import java.util.UUID;

@MappedSuperclass
public abstract class TemelVarlik {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID kimlik;

    protected TemelVarlik() { }
    protected TemelVarlik(UUID kimlik) { this.kimlik = kimlik; }
    public UUID kimligiAl() { return kimlik; }
    public void kimligiAyarla(UUID kimlik) { this.kimlik = kimlik; }
}






