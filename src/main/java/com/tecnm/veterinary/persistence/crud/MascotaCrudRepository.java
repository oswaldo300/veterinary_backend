package com.tecnm.veterinary.persistence.crud;

import com.tecnm.veterinary.persistence.entity.Mascota;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;

public interface MascotaCrudRepository extends CrudRepository<Mascota, Long>, PagingAndSortingRepository<Mascota, Long> {
}
