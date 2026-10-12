package kigali.clinic.rw.service;

import java.util.UUID;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Patient;
import kigali.clinic.rw.repository.PatientRepository;
import kigali.clinic.rw.repository.AppointmentRepository;
import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import java.time.LocalDate;

@Service 
public class PatientService {

    @Autowired 
    private PatientRepository patientRepo;

    @Autowired
    private AppointmentRepository apptRepo;

    public String savePatient(Patient patient) {
        patientRepo.save(patient);
        return "Patient saved successfully";
    }

    public List<Patient> getAllPatients(){
        return patientRepo.findAll();                                // free from JpaRepository
    }

    // READ ONE
    public Patient getPatientById(UUID id){
        return patientRepo.findById(id).orElse(null);                // no natural key, so raw UUID lookup
    }

    // UPDATE
    public String updatePatient(UUID id, Patient updatedPatient){

        Optional<Patient> existingPatient = patientRepo.findById(id);
        if (existingPatient.isEmpty()) {
            return "No patient found with id " + id;
        }

        Patient patientToUpdate = existingPatient.get();              
        patientToUpdate.setFirstName(updatedPatient.getFirstName());
        patientToUpdate.setLastName(updatedPatient.getLastName());
        patientToUpdate.setDateOfBirth(updatedPatient.getDateOfBirth());
        patientToUpdate.setSsNumber(updatedPatient.getSsNumber());

        patientRepo.save(patientToUpdate);                            
        return "updated successfully";
    }

    // DELETE
    public String deletePatient(UUID id){
        if (patientRepo.existsById(id)) {                             
            patientRepo.deleteById(id);
            return "Patient deleted successfully";
        } else {
            return "No patient found with id " + id;
        }
    }

    public List<Patient> getPatientByLastName(String lastName){
        return patientRepo.findByLastName(lastName);
    }

    public List<Patient> getPatientsOfDoctor(UUID doctorId){
        return patientRepo.findPatientsOfDoctor(doctorId);
    }

    public List<Patient> getFrequentPatients(long min){
        return patientRepo.findFrequent(min);
    }

    // D2
    public Patient getPatientBySsNumber(String ssNumber){
        return patientRepo.findBySsNumber(ssNumber).orElse(null);
    }

    public List<Appointment> getUpcoming(Patient p){
        return apptRepo.findByPatientAndAppointmentDateGreaterThanEqualAndStatusInOrderByAppointmentDateAsc(
            p, java.sql.Date.valueOf(LocalDate.now()),
            List.of(AppointmentStatus.SCHEDULED, AppointmentStatus.CONFIRMED));
    }

}
