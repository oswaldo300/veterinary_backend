package com.tecnm.veterinary.persistence;

import com.tecnm.veterinary.domain.Owner;
import com.tecnm.veterinary.domain.repository.OwnerRepository;
import com.tecnm.veterinary.persistence.crud.PropietarioCrudRepository;
import com.tecnm.veterinary.persistence.entity.Propietario;
import com.tecnm.veterinary.persistence.mapper.OwnerMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;

@Repository
public class PropietarioRepository implements OwnerRepository {

    // Domain (JSON) sort names -> JPA entity field names.
    private static final Map<String, String> SORT = Map.of(
            "id", "id",
            "firstName", "nombre",
            "lastName", "apellidos",
            "phone", "telefono",
            "email", "correoElectronico");

    @Autowired
    private PropietarioCrudRepository propietarioCrudRepository;

    @Autowired
    private OwnerMapper mapper;

    @Override
    public Page<Owner> getAll(Pageable pageable) {
        return propietarioCrudRepository.findAll(PageableTranslator.translate(pageable, SORT)).map(mapper::toOwner);
    }

    @Override
    public Optional<Owner> getOwner(String ownerId) {
        return propietarioCrudRepository.findById(ownerId).map(mapper::toOwner);
    }

    @Override
    public Owner save(Owner owner) {
        return mapper.toOwner(propietarioCrudRepository.save(mapper.toPropietario(owner)));
    }

    @Override
    public void delete(String ownerId) {
        propietarioCrudRepository.deleteById(ownerId);
    }
}
