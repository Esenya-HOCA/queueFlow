package com.queueflow.repository;

import com.queueflow.entity.IsletmeTatili;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface IsletmeTatiliDeposu extends JpaRepository<IsletmeTatili, UUID> {
}






