package kigali.clinic.rw.repository;

import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.domain.Office;


@Repository 
public interface DoctorRepository extends JpaRepository<Doctor,UUID> {

    @Query("SELECT DISTINCT d FROM Specialization s JOIN s.doctors d WHERE UPPER(s.name) = UPPER(:spec) ORDER BY d.lastName")
    List<Doctor> findBySpec(@Param("spec") String spec);

    boolean existsByOfficeAndIdNot(Office office, UUID id);

    @Query("SELECT d FROM Doctor d WHERE LOWER(d.firstName) LIKE LOWER(CONCAT('%', :name, '%')) OR LOWER(d.lastName) LIKE LOWER(CONCAT('%', :name, '%')) ORDER BY d.lastName")
    List<Doctor> search(@Param("name") String name);

    @Query("SELECT d FROM Doctor d LEFT JOIN d.office o WHERE o.id IS NULL ORDER BY d.firstName")
    List<Doctor> findNoOffice();

}
