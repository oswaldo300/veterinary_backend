package com.tecnm.veterinary.domain.repository;

import com.tecnm.veterinary.domain.Appointment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface AppointmentRepository {

    Page<Appointment> getAll(Pageable pageable);

    Optional<Appointment> getAppointment(Long appointmentId);

    Page<Appointment> getByPet(Long petId, Pageable pageable);

    Page<Appointment> getByStatus(String status, Pageable pageable);

    Appointment save(Appointment appointment);

    void delete(Long appointmentId);
}
