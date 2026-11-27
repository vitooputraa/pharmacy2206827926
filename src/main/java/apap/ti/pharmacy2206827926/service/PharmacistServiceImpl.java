package apap.ti.pharmacy2206827926.service;

import apap.ti.pharmacy2206827926.model.Pharmacist;
import apap.ti.pharmacy2206827926.repository.PharmacistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PharmacistServiceImpl implements PharmacistService {

    private final PharmacistRepository pharmacistRepository;

    @Override
    public List<Pharmacist> getAllPharmacists() {
        return pharmacistRepository.findAllByOrderByNameAsc();
    }

    @Override
    public Pharmacist getPharmacistById(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("Pharmacist wajib dipilih.");
        }
        return pharmacistRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pharmacist tidak ditemukan."));
    }

    @Override
    public Pharmacist getPharmacistByName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Nama Pharmacist wajib dipilih.");
        }
        return pharmacistRepository.findByNameIgnoreCase(name.trim())
                .orElseThrow(() -> new IllegalArgumentException("Pharmacist '" + name + "' tidak ditemukan."));
    }
}