package apap.ti.pharmacy2206827926.repository;

import apap.ti.pharmacy2206827926.model.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MedicineRepository extends JpaRepository<Medicine, String> {
    List<Medicine> findByDeletedAtIsNullOrderByIdAsc();

    Optional<Medicine> findByIdAndDeletedAtIsNull(String id);

    boolean existsByNameIgnoreCaseAndDeletedAtIsNull(String name);

    boolean existsByNameIgnoreCaseAndIdNotAndDeletedAtIsNull(String name, String id);

    long countByDeletedAtIsNull();
}