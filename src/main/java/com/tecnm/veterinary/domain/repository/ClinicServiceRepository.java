package com.tecnm.veterinary.domain.repository;

import com.tecnm.veterinary.domain.ClinicService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface ClinicServiceRepository {

    Page<ClinicService> getAll(Pageable pageable);

    Optional<ClinicService> getService(Long serviceId);

    ClinicService save(ClinicService service);

    void delete(Long serviceId);
}
