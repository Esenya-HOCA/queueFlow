package com.queueflow.repository;

import com.queueflow.entity.Randevu;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface RandevuDeposu extends JpaRepository<Randevu, UUID> {
}






