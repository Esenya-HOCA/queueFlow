package com.queueflow.repository;

import com.queueflow.entity.Kullanici;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface KullaniciDeposu extends JpaRepository<Kullanici, UUID> {
}






