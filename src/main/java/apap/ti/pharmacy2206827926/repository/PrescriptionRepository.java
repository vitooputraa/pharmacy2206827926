package apap.ti.pharmacy2206827926.repository;

import apap.ti.pharmacy2206827926.model.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, String> {
    List<Prescription> findAllByOrderByCreatedDateDesc();

    List<Prescription> findByStatusOrderByCreatedDateDesc(Integer status);

    long countByStatusIn(List<Integer> statuses);

    boolean existsByStatusInAndMedicineQuantities_Medicine_Id(List<Integer> statuses, String medicineId);
}