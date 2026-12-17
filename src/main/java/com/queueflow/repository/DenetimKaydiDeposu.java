package com.queueflow.repository;

import com.queueflow.entity.DenetimKaydi;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface DenetimKaydiDeposu extends JpaRepository<DenetimKaydi, UUID> {
}






