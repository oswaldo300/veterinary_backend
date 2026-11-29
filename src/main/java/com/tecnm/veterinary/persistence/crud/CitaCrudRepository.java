package com.tecnm.veterinary.persistence.crud;

import com.tecnm.veterinary.persistence.entity.Cita;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;

public interface CitaCrudRepository extends CrudRepository<Cita, Long>, PagingAndSortingRepository<Cita, Long> {

    Page<Cita> findByMascotaIdMascota(Long petId, Pageable pageable);

    Page<Cita> findByEstado(String status, Pageable pageable);
}
