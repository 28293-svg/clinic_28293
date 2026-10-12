package kigali.clinic.rw.controller;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.service.AppointmentService;

@RestController
@RequestMapping(value = {"/api/appointment", "/api/appointments"})
public class AppointmentController {

    @Autowired
    private AppointmentService svc;

    // accepts "column" or "column,dir"
    private static Sort orderBy(String spec) {
        String[] tokens = spec.split(",");
        String column = tokens[0];
        if (tokens.length <= 1) {
            return Sort.by(Sort.Direction.ASC, column);
        }
        Sort.Direction direction = Sort.Direction.fromString(tokens[1]);
        return Sort.by(direction, column);
    }

    @PostMapping(value = "/save",
        consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> submitNew(@RequestBody Appointment appointment) {
        String outcome = svc.saveAppointment(appointment);
        if (outcome.equals("Appointment date cannot be in the past")) {
            return new ResponseEntity<>(outcome, HttpStatus.BAD_REQUEST);
        }
        return new ResponseEntity<>(outcome, HttpStatus.CREATED);
    }

    @GetMapping(value = "/find/all", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> listAll() {
        List<Appointment> rows = svc.getAllAppointments();
        return new ResponseEntity<>(rows, HttpStatus.OK);
    }

    @GetMapping(value = "/find/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> lookupOne(@PathVariable UUID id) {
        Appointment row = svc.getAppointmentById(id);
        if (row != null) {
            return new ResponseEntity<>(row, HttpStatus.OK);
        }
        return new ResponseEntity<>("Appointment with id " + id + " not found", HttpStatus.NOT_FOUND);
    }

    @PutMapping(value = "/update/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> applyUpdate(@PathVariable UUID id, @RequestBody Appointment appointment) {
        String outcome = svc.updateAppointment(id, appointment);
        return new ResponseEntity<>(outcome, HttpStatus.OK);
    }

    @DeleteMapping(value = "/delete/{id}")
    public ResponseEntity<?> dropById(@PathVariable UUID id) {
        String outcome = svc.deleteAppointment(id);
        if (outcome.contains("has prescriptions")) {
            return new ResponseEntity<>(outcome, HttpStatus.CONFLICT);
        }
        return new ResponseEntity<>(outcome, HttpStatus.OK);
    }

    // B2 - status transition
    @PatchMapping(value = "/{id}/status")
    public ResponseEntity<?> changeStatus(@PathVariable UUID id,
            @RequestParam("status") AppointmentStatus status) {
        String m = svc.changeStatus(id, status);
        if (m.contains("does not exist")) {
            return new ResponseEntity<>(m, HttpStatus.NOT_FOUND);
        } else if (m.startsWith("Cannot change")) {
            return new ResponseEntity<>(m, HttpStatus.BAD_REQUEST);
        }
        return new ResponseEntity<>(m, HttpStatus.OK);
    }

    // B3 - move appointment to a new date
    @PatchMapping(value = "/{id}/reschedule")
    public ResponseEntity<?> reschedule(@PathVariable UUID id,
            @RequestParam("newDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate newDate) {
        String m = svc.reschedule(id, newDate);
        if (m.contains("does not exist")) {
            return new ResponseEntity<>(m, HttpStatus.NOT_FOUND);
        } else if (m.contains("cannot be")) {
            return new ResponseEntity<>(m, HttpStatus.BAD_REQUEST);
        } else if (m.contains("already booked")) {
            return new ResponseEntity<>(m, HttpStatus.CONFLICT);
        }
        return new ResponseEntity<>(m, HttpStatus.OK);
    }

    @GetMapping(value = "/summary/status", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> statusTally() {
        return ResponseEntity.ok(svc.statusTotals());
    }

    @PatchMapping(value = "/doctor/{docId}/cancel")
    public ResponseEntity<?> cancelWholeDay(@PathVariable UUID docId,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(svc.cancelDay(docId, date));
    }

    @GetMapping(value = "/paged", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> pagedView(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "appointmentDate,desc") String sort) {

        Page<Appointment> pg = svc.getAppointmentPage(PageRequest.of(page, size, orderBy(sort)));

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("page", pg.getNumber());
        res.put("size", pg.getSize());
        res.put("totalElements", pg.getTotalElements());
        res.put("totalPages", pg.getTotalPages());
        res.put("content", pg.getContent());
        return ResponseEntity.ok(res);
    }

    @DeleteMapping(value = "/purge-cancelled")
    public ResponseEntity<?> purgeCancelledBefore(
            @RequestParam("before") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate before) {
        return ResponseEntity.ok(svc.deleteCancelledBefore(before));
    }
}