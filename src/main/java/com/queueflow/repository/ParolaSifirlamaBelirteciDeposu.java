package com.queueflow.repository;

import com.queueflow.entity.ParolaSifirlamaBelirteci;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface ParolaSifirlamaBelirteciDeposu extends JpaRepository<ParolaSifirlamaBelirteci, UUID> {
}






