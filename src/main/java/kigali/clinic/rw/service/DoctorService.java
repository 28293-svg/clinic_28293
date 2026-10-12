package kigali.clinic.rw.service;

import java.util.List;
import java.util.UUID;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.domain.Office;
import kigali.clinic.rw.domain.Specialization;
import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;

import kigali.clinic.rw.repository.AppointmentRepository;
import kigali.clinic.rw.repository.DoctorRepository;
import kigali.clinic.rw.repository.OfficeRepository;
import kigali.clinic.rw.repository.SpecializationRepository;

import java.time.LocalDate;

@Service
public class DoctorService {

    @Autowired
    private DoctorRepository doctorDao;

    @Autowired
    private SpecializationRepository specDao;

    @Autowired
    private OfficeRepository officeDao;

    @Autowired
    private AppointmentRepository apptDao;

    // office number is what the client sends
    private Office resolveOffice(Integer officeKey) {
        if (officeKey == null) {
            return null;
        }
        return officeDao.findByOfficeNumber(officeKey).orElse(null);
    }

    public String saveDoctor(Doctor doctor, int officeKey) {

        // officeKey param isn't used, we read it on the doctor body instead
        if (doctor.getOfficeNumber() != null) {
            doctor.setOffice(resolveOffice(doctor.getOfficeNumber()));
        }
        doctorDao.save(doctor);
        return "Doctor saved successfully";
    }

    public List<Doctor> getAllDoctors() {
        return doctorDao.findAll();
    }

    public Doctor getDoctorById(UUID id) {
        return doctorDao.findById(id).orElse(null);
    }

    public String updateDoctor(UUID id, Doctor incoming) {

        Optional<Doctor> maybe = doctorDao.findById(id);
        if (maybe.isEmpty()) {
            return "No doctor found with id " + id;
        }

        Doctor target = maybe.get();
        target.setFirstName(incoming.getFirstName());
        target.setLastName(incoming.getLastName());
        target.setDateOfBirth(incoming.getDateOfBirth());

        if (incoming.getOfficeNumber() != null) {
            target.setOffice(resolveOffice(incoming.getOfficeNumber()));
        }

        doctorDao.save(target);
        return "updated successfully";
    }

    public String deleteDoctor(UUID id) {

        if (!doctorDao.existsById(id)) {
            return "No doctor found with id " + id;
        }
        doctorDao.deleteById(id);
        return "Doctor deleted successfully";
    }

    public List<Doctor> getDoctorsBySpecialization(String name) {
        return doctorDao.findBySpec(name.trim());
    }

    public List<Doctor> getDoctorsWithoutOffice() {
        return doctorDao.findNoOffice();
    }

    // A1 - give a doctor a specialization
    @Transactional
    public String addSpecialization(UUID doctorId, UUID specId) {
        Doctor d = doctorDao.findById(doctorId).orElse(null);
        if (d == null) {
            return "The doctor with that id does not exist";
        }
        Specialization s = specDao.findById(specId).orElse(null);
        if (s == null) {
            return "That specialization does not exist";
        }
        // contains() works because Specialization doesn't override equals
        if (d.getSpecializations().contains(s)) {
            return "The doctor already has that specialization";
        }
        d.getSpecializations().add(s);
        doctorDao.save(d);
        return "Specialization added to the doctor";
    }

    // A2 - take it away
    @Transactional
    public String removeSpecialization(UUID doctorId, UUID specId) {
        Doctor d = doctorDao.findById(doctorId).orElse(null);
        if (d == null) {
            return "The doctor with that id does not exist";
        }
        Specialization s = specDao.findById(specId).orElse(null);
        if (s == null) {
            return "That specialization does not exist";
        }
        if (!d.getSpecializations().contains(s)) {
            return "The doctor does not have that specialization";
        }
        d.getSpecializations().remove(s);
        doctorDao.save(d);
        return "Specialization removed from the doctor";
    }

    // A4
    public String changeOffice(UUID doctorId, int officeNumber) {
        Doctor d = doctorDao.findById(doctorId).orElse(null);
        if (d == null) {
            return "The doctor with that id does not exist";
        }
        Office o = officeDao.findByOfficeNumber(officeNumber).orElse(null);
        if (o == null) {
            return "The office with that office number does not exist";
        }
        if (doctorDao.existsByOfficeAndIdNot(o, doctorId)) {
            return "That office is taken by other doctor";
        }
        d.setOffice(o);
        doctorDao.save(d);
        return "Office changed successfully";
    }

    // D1 - one doctor's day
    public List<Appointment> getAgenda(UUID doctorId, LocalDate date) {
        Doctor d = doctorDao.findById(doctorId).orElse(null);
        return apptDao.findByDoctorAndAppointmentDateAndStatusNot(
                d, java.sql.Date.valueOf(date), AppointmentStatus.CANCELLED);
    }

    // D3 - search by partial name
    public List<Doctor> searchDoctors(String name) {
        return doctorDao.search(name.trim());
    }

    // bonus: completed appointments per doctor
    public List<Object[]> getWorkload(LocalDate start, LocalDate end) {
        return apptDao.workload(AppointmentStatus.COMPLETED,
                java.sql.Date.valueOf(start), java.sql.Date.valueOf(end));
    }
}