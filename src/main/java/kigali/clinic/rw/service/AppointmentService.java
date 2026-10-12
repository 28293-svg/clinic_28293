package kigali.clinic.rw.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.domain.Patient;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.repository.AppointmentRepository;
import kigali.clinic.rw.repository.DoctorRepository;
import kigali.clinic.rw.repository.PatientRepository;
import kigali.clinic.rw.repository.PrescriptionRepository;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository apptDao;

    @Autowired
    private PatientRepository patientDao;

    @Autowired
    private DoctorRepository doctorDao;

    @Autowired
    private PrescriptionRepository rxDao;

    private Patient resolvePatient(UUID key) {
        if (key == null) {
            return null;
        }
        return patientDao.findById(key).orElse(null);
    }

    private Doctor resolveDoctor(UUID key) {
        if (key == null) {
            return null;
        }
        return doctorDao.findById(key).orElse(null);
    }

    private List<Appointment> patientHits(Patient subject, Date when, UUID skipKey) {
        List<Appointment> raw = apptDao.findByPatientAndAppointmentDateAndStatusNot(
                subject, when, AppointmentStatus.CANCELLED);
        if (skipKey == null) {
            return raw;
        }
        return raw.stream().filter(a -> !a.getId().equals(skipKey)).toList();
    }

    private List<Appointment> doctorHits(Doctor physician, Date when, UUID skipKey) {
        List<Appointment> raw = apptDao.findByDoctorAndAppointmentDateAndStatusNot(
                physician, when, AppointmentStatus.CANCELLED);
        if (skipKey == null) {
            return raw;
        }
        return raw.stream().filter(a -> !a.getId().equals(skipKey)).toList();
    }

    public String saveAppointment(Appointment appointment) {

        if (appointment.getAppointmentDate() != null
                && appointment.getAppointmentDate().toLocalDate().isBefore(LocalDate.now())) {
            return "Appointment date cannot be in the past";
        }
        // always starts scheduled, ignore the body
        appointment.setStatus(AppointmentStatus.SCHEDULED);

        UUID incomingPatientKey = appointment.getPatientId();
        if (incomingPatientKey != null) {
            Patient subject = resolvePatient(incomingPatientKey);
            appointment.setPatient(subject);

            if (subject != null && appointment.getAppointmentDate() != null) {
                if (!patientHits(subject, appointment.getAppointmentDate(), null).isEmpty()) {
                    return "Patient " + subject.getFirstName() + " " + subject.getLastName()
                            + " already has an appointment on " + appointment.getAppointmentDate()
                            + ". Please choose a different date or patient.";
                }
            }
        }

        UUID incomingDoctorKey = appointment.getDoctorId();
        if (incomingDoctorKey != null) {
            Doctor physician = resolveDoctor(incomingDoctorKey);
            appointment.setDoctor(physician);

            if (physician != null && appointment.getAppointmentDate() != null) {
                if (!doctorHits(physician, appointment.getAppointmentDate(), null).isEmpty()) {
                    return "Dr." + physician.getFirstName() + " " + physician.getLastName()
                            + " already has an appointment on " + appointment.getAppointmentDate()
                            + ". Please choose a different date or doctor.";
                }
            }
        }

        apptDao.save(appointment);
        return "saved successfully";
    }

    public List<Appointment> getAllAppointments() {
        return apptDao.findAll();
    }

    public Appointment getAppointmentById(UUID id) {
        return apptDao.findById(id).orElse(null);
    }

    // Qn4A2 get by appointment status
    public List<Appointment> getAppointmentByStatus(String status) {
        return apptDao.findByStatus(AppointmentStatus.valueOf(status));
    }

    // Quest4A4 get by date range
    public List<Appointment> getAppointmentByDateRange(Date start, Date end) {
        return apptDao.findByAppointmentDateBetween(start, end);
    }

    public String updateAppointment(UUID id, Appointment updatedAppointment) {

        Optional<Appointment> maybe = apptDao.findById(id);
        if (maybe.isEmpty()) {
            return "No appointment found with id " + id;
        }

        Appointment target = maybe.get();
        target.setReason(updatedAppointment.getReason());

        UUID updatedPatientKey = updatedAppointment.getPatientId();
        if (updatedPatientKey != null) {
            Patient subject = resolvePatient(updatedPatientKey);
            target.setPatient(subject);

            if (subject != null && updatedAppointment.getAppointmentDate() != null) {
                if (!patientHits(subject, updatedAppointment.getAppointmentDate(), id).isEmpty()) {
                    return "Patient " + subject.getFirstName() + " " + subject.getLastName()
                            + " already has an appointment on " + updatedAppointment.getAppointmentDate()
                            + ". Please choose a different date or patient.";
                }
            }
        }

        UUID updatedDoctorKey = updatedAppointment.getDoctorId();
        if (updatedDoctorKey != null) {
            Doctor physician = resolveDoctor(updatedDoctorKey);
            target.setDoctor(physician);

            if (physician != null && updatedAppointment.getAppointmentDate() != null) {
                if (!doctorHits(physician, updatedAppointment.getAppointmentDate(), id).isEmpty()) {
                    return "Dr." + physician.getFirstName() + " " + physician.getLastName()
                            + " already has an appointment on " + updatedAppointment.getAppointmentDate()
                            + ". Please choose a different date or doctor.";
                }
            }
        }

        apptDao.save(target);
        return "updated successfully";
    }

    public String deleteAppointment(UUID id) {

        if (!apptDao.existsById(id)) {
            return "No appointment found with id " + id;
        }
        if (rxDao.existsByAppointmentId(id)) {
            return "That appointment has prescriptions, delete them first";
        }
        apptDao.deleteById(id);
        return "Appointment deleted successfully";
    }

    // B2
    public String changeStatus(UUID id, AppointmentStatus nw) {
        Appointment a = apptDao.findById(id).orElse(null);
        if (a == null) {
            return "The appointment with that id does not exist";
        }
        AppointmentStatus cur = a.getStatus();
        boolean ok = (cur == AppointmentStatus.SCHEDULED
                && (nw == AppointmentStatus.CONFIRMED || nw == AppointmentStatus.CANCELLED))
                || (cur == AppointmentStatus.CONFIRMED
                && (nw == AppointmentStatus.COMPLETED || nw == AppointmentStatus.CANCELLED));
        if (!ok) {
            return "Cannot change status from " + cur + " to " + nw;
        }
        a.setStatus(nw);
        apptDao.save(a);
        return "Appointment status updated successfully";
    }

    // B3
    public String reschedule(UUID id, LocalDate nd) {
        Appointment a = apptDao.findById(id).orElse(null);
        if (a == null) {
            return "The appointment with that id does not exist";
        }
        if (a.getStatus() == AppointmentStatus.COMPLETED || a.getStatus() == AppointmentStatus.CANCELLED) {
            return "A " + a.getStatus() + " appointment cannot be rescheduled";
        }
        if (nd.isBefore(LocalDate.now())) {
            return "Appointment date cannot be in the past";
        }
        java.sql.Date day = java.sql.Date.valueOf(nd);
        if (a.getDoctor() != null && apptDao.existsByDoctorAndAppointmentDateAndStatusNotAndIdNot(
                a.getDoctor(), day, AppointmentStatus.CANCELLED, a.getId())) {
            return "Doctor is already booked on that date";
        }
        a.setAppointmentDate(day);
        a.setStatus(AppointmentStatus.SCHEDULED);
        apptDao.save(a);
        return "Appointment rescheduled successfully";
    }

    public Map<String, Long> statusTotals() {
        Map<String, Long> out = new LinkedHashMap<>();
        for (Object[] r : apptDao.statusCounts()) {
            out.put(String.valueOf(r[0]), (Long) r[1]);
        }
        return out;
    }

    public String cancelDay(UUID docId, LocalDate day) {
        List<AppointmentStatus> open = List.of(AppointmentStatus.SCHEDULED, AppointmentStatus.CONFIRMED);
        int n = apptDao.cancelOpen(AppointmentStatus.CANCELLED, java.sql.Date.valueOf(day), open, docId);
        return "Cancelled " + n + " appointment(s) for that doctor on " + day;
    }

    public Page<Appointment> getAppointmentPage(Pageable pageable) {
        return apptDao.findAll(pageable);
    }

    public String deleteCancelledBefore(LocalDate cutoff) {
        int n = apptDao.purgeOld(java.sql.Date.valueOf(cutoff), AppointmentStatus.CANCELLED);
        return "Removed " + n + " old cancelled appointment(s)";
    }
}