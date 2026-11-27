package apap.ti.pharmacy2206827926.repository;

import apap.ti.pharmacy2206827926.model.MedicineQuantity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MedicineQuantityRepository extends JpaRepository<MedicineQuantity, UUID> {
    List<MedicineQuantity> findByPrescription_Id(String prescriptionId);
}