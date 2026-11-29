package com.tecnm.veterinary.persistence.crud;

import com.tecnm.veterinary.persistence.entity.Propietario;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;

public interface PropietarioCrudRepository extends CrudRepository<Propietario, String>, PagingAndSortingRepository<Propietario, String> {
}
