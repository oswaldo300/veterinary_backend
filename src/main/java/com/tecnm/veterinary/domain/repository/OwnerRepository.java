package com.tecnm.veterinary.domain.repository;

import com.tecnm.veterinary.domain.Owner;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface OwnerRepository {

    Page<Owner> getAll(Pageable pageable);

    Optional<Owner> getOwner(String ownerId);

    Owner save(Owner owner);

    void delete(String ownerId);
}
