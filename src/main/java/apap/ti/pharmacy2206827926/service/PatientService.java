package apap.ti.pharmacy2206827926.service;

import apap.ti.pharmacy2206827926.model.Patient;

import java.util.Optional;
import java.util.UUID;

public interface PatientService {
    Optional<Patient> findByNik(String nik);

    Patient getById(UUID id);

    long countPatients();
}