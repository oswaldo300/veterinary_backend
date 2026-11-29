package com.tecnm.veterinary.persistence.crud;

import com.tecnm.veterinary.persistence.entity.Servicio;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;

public interface ServicioCrudRepository extends CrudRepository<Servicio, Long>, PagingAndSortingRepository<Servicio, Long> {
}
