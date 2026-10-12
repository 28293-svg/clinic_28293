package kigali.clinic.rw.repository;

import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.domain.Office;

@Repository
public interface OfficeRepository extends JpaRepository<Office, UUID> {

    List<Office> findByName(String label);

    Optional<Office> findByNameAndOfficeNumber(String label, String roomCode);

    Optional<Office> findByDoctor(Doctor physician);

    Optional<Office> findByOfficeNumber(int roomCode);

    // offices nobody uses
    @Query("SELECT o FROM Office o WHERE NOT EXISTS (SELECT d FROM Doctor d WHERE d.office = o) ORDER BY o.officeNumber")
    List<Office> findFree();

    @Query("SELECT o.name, o.officeNumber, COUNT(a) FROM Office o JOIN o.doctor d JOIN d.appointments a GROUP BY o.id, o.name, o.officeNumber ORDER BY COUNT(a) DESC")
    List<Object[]> findBusiest(Pageable window);

}