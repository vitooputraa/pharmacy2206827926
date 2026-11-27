package apap.ti.pharmacy2206827926.service;

import apap.ti.pharmacy2206827926.model.Pharmacist;

import java.util.List;
import java.util.UUID;

public interface PharmacistService {
    List<Pharmacist> getAllPharmacists();

    Pharmacist getPharmacistById(UUID id);

    Pharmacist getPharmacistByName(String name);
}