package kigali.clinic.rw.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.service.DoctorService;

@RestController 
@RequestMapping (value = {"/api/doctor", "/api/doctors"})

public class DoctorController {

    @Autowired 
    private DoctorService doctorService;

    @PostMapping (value="/save", consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE
    )

    public ResponseEntity<?> saveDoctor(@RequestBody Doctor doctor){
        

        String returnedMessage = doctorService.saveDoctor(doctor, doctor.getOfficeNumber()); 
        return new ResponseEntity<>(returnedMessage, HttpStatus.CREATED);

    }
    @GetMapping (value="/find/all", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getAllDoctors(){
        List<Doctor> doctors = doctorService.getAllDoctors();
        return new ResponseEntity<>(doctors, HttpStatus.OK);
    }
    @GetMapping (value="/find/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getDoctorById(@PathVariable UUID id){
        Doctor doctor = doctorService.getDoctorById(id);
        if(doctor == null){
            return new ResponseEntity<>("Doctor with id "+id+" not found",HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(doctor, HttpStatus.OK);
    }
    @PutMapping (value="/update/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> updateDoctor(@PathVariable UUID id, @RequestBody Doctor doctor){
        String returnedMessage = doctorService.updateDoctor(id, doctor);
        return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
    }
    @DeleteMapping (value="/delete/{id}")
    public ResponseEntity<?> deleteDoctor(@PathVariable UUID id){
        String returnedMessage = doctorService.deleteDoctor(id);
        return new ResponseEntity<>(returnedMessage, HttpStatus.OK);
    }

    @GetMapping (value="/by-specialization", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getDoctorsBySpecialization(@RequestParam("name") String name){
        List<Doctor> doctors = doctorService.getDoctorsBySpecialization(name);
        return new ResponseEntity<>(doctors, HttpStatus.OK);
    }

    @GetMapping (value="/without-office", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getDoctorsWithoutOffice(){
        List<Doctor> doctors = doctorService.getDoctorsWithoutOffice();
        return new ResponseEntity<>(doctors, HttpStatus.OK);
    }

    // A1 - attach a specialization to a doctor
    @PutMapping ("/{doctorId}/specializations/{specializationId}")
    public ResponseEntity<?> addSpecialization(@PathVariable UUID doctorId, @PathVariable UUID specializationId){
        String m = doctorService.addSpecialization(doctorId, specializationId);
        if (m.contains("does not exist")) {
            return new ResponseEntity<>(m, HttpStatus.NOT_FOUND);
        } else if (m.contains("already has")) {
            return new ResponseEntity<>(m, HttpStatus.CONFLICT);
        }
        return new ResponseEntity<>(m, HttpStatus.OK);
    }

    // A2 - remove it
    @DeleteMapping ("/{doctorId}/specializations/{specializationId}")
    public ResponseEntity<?> removeSpecialization(@PathVariable UUID doctorId, @PathVariable UUID specializationId){
        String m = doctorService.removeSpecialization(doctorId, specializationId);
        if (m.contains("does not exist")) {
            return new ResponseEntity<>(m, HttpStatus.NOT_FOUND);
        } else if (m.contains("does not have")) {
            return new ResponseEntity<>(m, HttpStatus.CONFLICT);
        }
        return new ResponseEntity<>(m, HttpStatus.OK);
    }

    // A4 - move doctor to a different office, one at a time
    @PatchMapping ("/{doctorId}/office")
    public ResponseEntity<?> changeOffice(@PathVariable UUID doctorId, @RequestParam("officeNumber") int officeNumber){
        String m = doctorService.changeOffice(doctorId, officeNumber);
        if (m.contains("does not exist")) {
            return new ResponseEntity<>(m, HttpStatus.NOT_FOUND);
        } else if (m.contains("taken")) {
            return new ResponseEntity<>(m, HttpStatus.CONFLICT);
        }
        return new ResponseEntity<>(m, HttpStatus.OK);
    }

    // D1 - one day's appointments for a doctor. Checking existence here too so we
    // can send a proper 404 instead of an empty list
    @GetMapping (value="/{doctorId}/agenda", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getAgenda(@PathVariable UUID doctorId,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date){
        if (doctorService.getDoctorById(doctorId) == null) {
            return new ResponseEntity<>("The doctor with that id does not exist", HttpStatus.NOT_FOUND);
        }
        List<Appointment> rows = doctorService.getAgenda(doctorId, date);
        return new ResponseEntity<>(rows, HttpStatus.OK);
    }

    // D3 - partial name search, case-insensitive
    @GetMapping (value="/search", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> searchDoctors(@RequestParam("name") String name){
        List<Doctor> doctors = doctorService.searchDoctors(name);
        return new ResponseEntity<>(doctors, HttpStatus.OK);
    }

    // bonus
    @GetMapping (value="/workload", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getWorkload(
            @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end){
        return ResponseEntity.ok(doctorService.getWorkload(start, end));
    }

}