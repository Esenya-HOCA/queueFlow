package com.queueflow.repository;

import com.queueflow.entity.Degerlendirme;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface DegerlendirmeDeposu extends JpaRepository<Degerlendirme, UUID> {
}






