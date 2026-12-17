package com.queueflow.repository;

import com.queueflow.entity.Hizmet;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface HizmetDeposu extends JpaRepository<Hizmet, UUID> {
}






