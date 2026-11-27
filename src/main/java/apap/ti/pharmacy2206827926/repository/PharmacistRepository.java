package apap.ti.pharmacy2206827926.repository;

import apap.ti.pharmacy2206827926.model.Pharmacist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PharmacistRepository extends JpaRepository<Pharmacist, UUID> {
    Optional<Pharmacist> findByNameIgnoreCase(String name);

    boolean existsByEmailIgnoreCase(String email);

    List<Pharmacist> findAllByOrderByNameAsc();
}