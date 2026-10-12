package kigali.clinic.rw.service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.domain.Prescription;
import kigali.clinic.rw.repository.AppointmentRepository;
import kigali.clinic.rw.repository.PrescriptionRepository;

@Service
public class PrescriptionService {

    @Autowired
    private PrescriptionRepository rxDao;

    @Autowired
    private AppointmentRepository apptDao;

    // C1
    public String savePrescription(UUID appointmentId, Prescription rx) {
        Appointment a = apptDao.findById(appointmentId).orElse(null);
        if (a == null) {
            return "The appointment with that id does not exist";
        }
        if (a.getStatus() != AppointmentStatus.COMPLETED) {
            return "Prescriptions are only for COMPLETED appointments";
        }
        rx.setIssuedDate(LocalDate.now());
        rx.setAppointment(a);
        rxDao.save(rx);
        return "Prescription saved successfully";
    }

    // C2, controller checks the appointment exists
    public List<Prescription> getByAppointment(UUID appointmentId) {
        Appointment a = apptDao.findById(appointmentId).orElse(null);
        return rxDao.findByAppointment(a);
    }

    // C3
    public List<Prescription> getByPatient(String ssNumber) {
        return rxDao.findByPatientSs(ssNumber);
    }

    // C4, only these 3 fields change
    public String updatePrescription(UUID id, Prescription incoming) {
        Prescription p = rxDao.findById(id).orElse(null);
        if (p == null) {
            return "The prescription with that id does not exist";
        }
        p.setMedicineName(incoming.getMedicineName());
        p.setDosage(incoming.getDosage());
        p.setDurationDays(incoming.getDurationDays());
        rxDao.save(p);
        return "Prescription updated successfully";
    }

    public String deletePrescription(UUID id) {
        Prescription p = rxDao.findById(id).orElse(null);
        if (p == null) {
            return "The prescription with that id does not exist";
        }
        rxDao.delete(p);
        return "Prescription deleted successfully";
    }

    // bonus
    public List<Object[]> getTopMedicines() {
        return rxDao.topMedicines();
    }
}
