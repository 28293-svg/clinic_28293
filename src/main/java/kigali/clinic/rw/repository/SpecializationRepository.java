package kigali.clinic.rw.repository;

import java.util.List;
import org.springframework.data.jpa.repository.Query;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import kigali.clinic.rw.domain.Specialization;

@Repository

public interface SpecializationRepository extends JpaRepository<Specialization, UUID> {

    // left join
    @Query("SELECT s FROM Specialization s LEFT JOIN s.doctors d WHERE d.id IS NULL ORDER BY s.name")
    List<Specialization> findWithNoDoctors();

}
