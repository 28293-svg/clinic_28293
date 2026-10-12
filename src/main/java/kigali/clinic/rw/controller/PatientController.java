package kigali.clinic.rw.controller;

import org.springframework.web.bind.annotation.RequestParam;
import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.service.DoctorService;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


import kigali.clinic.rw.service.PatientService;
import kigali.clinic.rw.domain.Patient;
import kigali.clinic.rw.domain.Appointment;

@RestController
@RequestMapping(value = {"/api/patient", "/api/patients"})

public class PatientController {

    @Autowired 
    private PatientService patientService;

    @Autowired
    private DoctorService doctorService;

    @PostMapping(value = "/save", consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)

    public ResponseEntity<?> savePatient(@RequestBody Patient patient) {
        String returnedMessage = patientService.savePatient(patient);
        return new ResponseEntity<>(returnedMessage, HttpStatus.CREATED);
    }

    @GetMapping(value = "/find/all", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getAllPatients(){
        List<Patient> patients = patientService.getAllPatients();
        return new ResponseEntity<>(patients, HttpStatus.OK);                   
    }

    
    @GetMapping(value = "/find/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getPatientById(@PathVariable UUID id){
        Patient patient = patientService.getPatientById(id);
        if (patient == null) {
            return new ResponseEntity<>("No patient found with id " + id, HttpStatus.NOT_FOUND);  
        }
        return new ResponseEntity<>(patient, HttpStatus.OK);
    }
    //QnA1
    @GetMapping (value = "/find/lastname/{lastname}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getPatientByLastName(@PathVariable String lastname){
        List<Patient> patients = patientService.getPatientByLastName(lastname);
        if (patients.isEmpty()) {
            return new ResponseEntity<>("No patient found with last name " + lastname, HttpStatus.NOT_FOUND);  
        }
        return new ResponseEntity<>(patients, HttpStatus.OK);
    }

    
    @PutMapping(value = "/update/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> updatePatient(@PathVariable UUID id, @RequestBody Patient patient){
        String returnedMessage = patientService.updatePatient(id, patient);
        return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
    }

    
    @DeleteMapping(value = "/delete/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> deletePatient(@PathVariable UUID id){
        String returnedMessage = patientService.deletePatient(id);
        return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
    }

    @GetMapping(value = "/of-doctor/{doctorId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getPatientsOfDoctor(@PathVariable UUID doctorId){
        Doctor doc = doctorService.getDoctorById(doctorId);
        if (doc == null) {
            return new ResponseEntity<>("The doctor with that id does not exist", HttpStatus.NOT_FOUND);
        }
        List<Patient> pats = patientService.getPatientsOfDoctor(doctorId);
        return new ResponseEntity<>(pats, HttpStatus.OK);
    }

    // D2
    @GetMapping(value = "/{ssNumber}/upcoming", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getUpcoming(@PathVariable String ssNumber){
        Patient pat = patientService.getPatientBySsNumber(ssNumber);
        if (pat == null) {
            return new ResponseEntity<>("That patient with that ssnumber does not exist", HttpStatus.NOT_FOUND);
        }
        List<Appointment> upcoming = patientService.getUpcoming(pat);
        return new ResponseEntity<>(upcoming, HttpStatus.OK);
    }

    @GetMapping(value = "/frequent", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getFrequentPatients(@RequestParam("min") long min){
        List<Patient> pats = patientService.getFrequentPatients(min);

        return ResponseEntity.ok(pats);
    }

}