package com.tecnm.veterinary.domain.repository;

import com.tecnm.veterinary.domain.Pet;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface PetRepository {

    Page<Pet> getAll(Pageable pageable);

    Optional<Pet> getPet(Long petId);

    Pet save(Pet pet);

    void delete(Long petId);
}
