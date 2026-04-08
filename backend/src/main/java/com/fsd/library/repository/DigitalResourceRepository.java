package com.fsd.library.repository;

import com.fsd.library.entity.DigitalResource;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DigitalResourceRepository extends JpaRepository<DigitalResource, Long> {
}
