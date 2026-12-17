package com.queueflow.repository;

import com.queueflow.entity.Bildirim;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface BildirimDeposu extends JpaRepository<Bildirim, UUID> {
}






