package com.tecnm.veterinary.persistence;

import com.tecnm.veterinary.domain.ClinicService;
import com.tecnm.veterinary.domain.repository.ClinicServiceRepository;
import com.tecnm.veterinary.persistence.crud.ServicioCrudRepository;
import com.tecnm.veterinary.persistence.entity.Servicio;
import com.tecnm.veterinary.persistence.mapper.ClinicServiceMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;

@Repository
public class ServicioRepository implements ClinicServiceRepository {

    // Domain (JSON) sort names -> JPA entity field names.
    private static final Map<String, String> SORT = Map.of(
            "id", "idServicio",
            "name", "nombre",
            "description", "descripcion",
            "price", "precio");

    @Autowired
    private ServicioCrudRepository servicioCrudRepository;

    @Autowired
    private ClinicServiceMapper mapper;

    @Override
    public Page<ClinicService> getAll(Pageable pageable) {
        return servicioCrudRepository.findAll(PageableTranslator.translate(pageable, SORT)).map(mapper::toClinicService);
    }

    @Override
    public Optional<ClinicService> getService(Long serviceId) {
        return servicioCrudRepository.findById(serviceId).map(mapper::toClinicService);
    }

    @Override
    public ClinicService save(ClinicService service) {
        return mapper.toClinicService(servicioCrudRepository.save(mapper.toServicio(service)));
    }

    @Override
    public void delete(Long serviceId) {
        servicioCrudRepository.deleteById(serviceId);
    }
}
