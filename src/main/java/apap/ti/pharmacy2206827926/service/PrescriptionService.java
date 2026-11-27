package apap.ti.pharmacy2206827926.service;

import apap.ti.pharmacy2206827926.dto.CreatePrescriptionDTO;
import apap.ti.pharmacy2206827926.dto.MedicineStatisticDTO;
import apap.ti.pharmacy2206827926.dto.UpdatePrescriptionDTO;
import apap.ti.pharmacy2206827926.model.Prescription;

import java.util.List;
import java.util.UUID;

public interface PrescriptionService {
    List<Prescription> getAllPrescriptions(Integer status);

    Prescription getPrescriptionById(String id);

    Prescription createPrescriptionForNewPatient(CreatePrescriptionDTO dto);

    Prescription createPrescriptionForRegisteredPatient(UUID patientId, CreatePrescriptionDTO dto);

    Prescription updatePrescription(UpdatePrescriptionDTO dto);

    Prescription markPrescriptionAsDone(String prescriptionId, UUID pharmacistId);

    Prescription cancelPrescription(String prescriptionId);

    List<MedicineStatisticDTO> getTopMedicineUsage(int month, int year);

    String getStatusLabel(Integer status);
}