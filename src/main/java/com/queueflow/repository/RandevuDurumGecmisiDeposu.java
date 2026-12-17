package com.queueflow.repository;

import com.queueflow.entity.RandevuDurumGecmisi;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface RandevuDurumGecmisiDeposu extends JpaRepository<RandevuDurumGecmisi, UUID> {
}






