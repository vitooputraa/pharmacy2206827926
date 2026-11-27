package apap.ti.pharmacy2206827926.service;

import apap.ti.pharmacy2206827926.model.Patient;
import apap.ti.pharmacy2206827926.repository.PatientRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;

    public PatientServiceImpl(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    @Override
    public Optional<Patient> findByNik(String nik) {
        if (nik == null || nik.isBlank()) {
            return Optional.empty();
        }
        return patientRepository.findByNik(nik.trim());
    }

    @Override
    public Patient getById(UUID id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Data pasien tidak ditemukan."));
    }

    @Override
    public long countPatients() {
        return patientRepository.count();
    }
}