package com.queueflow.repository;

import com.queueflow.entity.Isletme;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface IsletmeDeposu extends JpaRepository<Isletme, UUID> {
}






