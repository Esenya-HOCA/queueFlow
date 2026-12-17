package com.queueflow.repository;

import com.queueflow.entity.CalisanIzni;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface CalisanIzniDeposu extends JpaRepository<CalisanIzni, UUID> {
}






