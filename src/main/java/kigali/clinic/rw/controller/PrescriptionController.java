package kigali.clinic.rw.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import kigali.clinic.rw.domain.Prescription;
import kigali.clinic.rw.service.AppointmentService;
import kigali.clinic.rw.service.PrescriptionService;

@RestController
@RequestMapping(value = {"/api/prescription", "/api/prescriptions"})
public class PrescriptionController {

    @Autowired
    private PrescriptionService rxService;

    @Autowired
    private AppointmentService apptService;

    @PostMapping(value = "/save", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> save(@RequestParam("appointmentId") UUID appointmentId,
            @RequestBody Prescription rx) {
        String m = rxService.savePrescription(appointmentId, rx);
        if (m.contains("does not exist")) {
            return new ResponseEntity<>(m, HttpStatus.NOT_FOUND);
        } else if (m.contains("only for")) {
            return new ResponseEntity<>(m, HttpStatus.BAD_REQUEST);
        }
        return new ResponseEntity<>(m, HttpStatus.CREATED);
    }

    @GetMapping(value = "/appointment/{appointmentId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> byAppointment(@PathVariable UUID appointmentId) {
        if (apptService.getAppointmentById(appointmentId) == null) {
            return new ResponseEntity<>("The appointment with that id does not exist", HttpStatus.NOT_FOUND);
        }
        List<Prescription> rows = rxService.getByAppointment(appointmentId);
        return new ResponseEntity<>(rows, HttpStatus.OK);
    }

    @GetMapping(value = "/patient/{ssNumber}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> byPatient(@PathVariable String ssNumber) {
        List<Prescription> rows = rxService.getByPatient(ssNumber);
        return new ResponseEntity<>(rows, HttpStatus.OK);
    }

    @PutMapping(value = "/update/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> update(@PathVariable UUID id, @RequestBody Prescription rx) {
        String m = rxService.updatePrescription(id, rx);
        if (m.contains("does not exist")) {
            return new ResponseEntity<>(m, HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(m, HttpStatus.OK);
    }

    @DeleteMapping(value = "/delete/{id}")
    public ResponseEntity<?> delete(@PathVariable UUID id) {
        String m = rxService.deletePrescription(id);
        if (m.contains("does not exist")) {
            return new ResponseEntity<>(m, HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(m, HttpStatus.OK);
    }

    // bonus
    @GetMapping(value = "/stats/top-medicines", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> topMedicines() {
        return ResponseEntity.ok(rxService.getTopMedicines());
    }
}
