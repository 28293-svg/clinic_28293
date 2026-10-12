package kigali.clinic.rw.repository;

import java.util.UUID;
import java.util.List;
import java.util.Date;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.domain.Patient;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    List<Appointment> findByPatientId(UUID patient);
    List<Appointment> findByDoctorId(UUID doctor);

    List<Appointment> findByDoctorAndAppointmentDateAndStatusNot(Doctor doctor, Date appointmentDate, AppointmentStatus status);
    List<Appointment> findByPatientAndAppointmentDateAndStatusNot(Patient patient, Date appointmentDate, AppointmentStatus status);

    boolean existsByDoctorAndAppointmentDateAndStatusNotAndIdNot(Doctor doctor, java.sql.Date appointmentDate, AppointmentStatus status, UUID id);

    List<Appointment> findByPatientAndAppointmentDateGreaterThanEqualAndStatusInOrderByAppointmentDateAsc(Patient patient, java.sql.Date from, List<AppointmentStatus> statuses);

    long countByAppointmentDate(java.sql.Date appointmentDate);

    long countByStatus(AppointmentStatus status);

    // completed per doctor in a date range, busiest first
    @Query("SELECT d.firstName, d.lastName, COUNT(a) FROM Appointment a JOIN a.doctor d WHERE a.status = :st AND a.appointmentDate BETWEEN :s AND :e GROUP BY d.id, d.firstName, d.lastName ORDER BY COUNT(a) DESC")
    List<Object[]> workload(@Param("st") AppointmentStatus st, @Param("s") java.sql.Date s, @Param("e") java.sql.Date e);

    List<Appointment> findByStatus(AppointmentStatus status);

    List<Appointment> findByAppointmentDateBetween(Date start, Date end);

    // one row per status that exists, biggest first
    @Query("SELECT a.status, COUNT(a) FROM Appointment a GROUP BY a.status ORDER BY COUNT(a) DESC")
    List<Object[]> statusCounts();

    // only touches open ones (scheduled/confirmed), done ones stay
    @Modifying(clearAutomatically = true)
    @Transactional
    @Query("UPDATE Appointment a SET a.status = ?1 WHERE a.appointmentDate = ?2 AND a.status IN (?3) AND a.doctor.id = ?4")
    int cancelOpen(AppointmentStatus to, java.sql.Date day, List<AppointmentStatus> open, UUID docId);

    @Modifying
    @Transactional
    @Query("DELETE FROM Appointment a WHERE a.appointmentDate < ?1 AND a.status = ?2")
    int purgeOld(java.sql.Date cutoff, AppointmentStatus st);

}