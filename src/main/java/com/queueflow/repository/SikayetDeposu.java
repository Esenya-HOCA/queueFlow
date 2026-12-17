package com.queueflow.repository;

import com.queueflow.entity.Sikayet;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface SikayetDeposu extends JpaRepository<Sikayet, UUID> {
}






