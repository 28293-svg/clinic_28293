package kigali.clinic.rw.repository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import kigali.clinic.rw.domain.Patient;


@Repository 
public interface PatientRepository extends JpaRepository<Patient, UUID>{

    List<Patient> findByLastName(String lastName);

    Optional<Patient> findBySsNumber(String ssNumber);

    @Query("SELECT DISTINCT a.patient FROM Appointment a WHERE a.doctor.id = :did")
    List<Patient> findPatientsOfDoctor(@Param("did") UUID did);

    @Query("SELECT a.patient FROM Appointment a GROUP BY a.patient HAVING COUNT(a) >= :n ORDER BY COUNT(a) DESC")
    List<Patient> findFrequent(@Param("n") long n);

}
