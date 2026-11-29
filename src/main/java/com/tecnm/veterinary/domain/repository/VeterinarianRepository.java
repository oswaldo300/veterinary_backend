package com.tecnm.veterinary.domain.repository;

import com.tecnm.veterinary.domain.Veterinarian;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface VeterinarianRepository {

    Page<Veterinarian> getAll(Pageable pageable);

    Optional<Veterinarian> getVeterinarian(Long veterinarianId);

    Veterinarian save(Veterinarian veterinarian);

    void delete(Long veterinarianId);
}
