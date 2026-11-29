package com.tecnm.veterinary.persistence.crud;

import com.tecnm.veterinary.persistence.entity.Veterinario;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;

public interface VeterinarioCrudRepository extends CrudRepository<Veterinario, Long>, PagingAndSortingRepository<Veterinario, Long> {
}
