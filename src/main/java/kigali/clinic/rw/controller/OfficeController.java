package kigali.clinic.rw.controller;

import java.util.List;
import java.util.Map;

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
import org.springframework.web.bind.annotation.RestController;

import kigali.clinic.rw.domain.Office;
import kigali.clinic.rw.service.OfficeService;


@RestController
@RequestMapping(value = {"/api/office", "/api/offices"})
public class OfficeController {

    @Autowired
    private OfficeService officeApi;

    @PostMapping(value = "/save", consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> submitNew(@RequestBody Office office) {
        String outcome = officeApi.saveOffice(office);
        return new ResponseEntity<>(outcome, HttpStatus.CREATED);
    }

    @GetMapping(value = "/find/all", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> listAll() {
        List<Office> rows = officeApi.getAllOffices();
        return new ResponseEntity<>(rows, HttpStatus.OK);
    }

    @GetMapping(value = "/find/{officeNumber}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> lookupByNumber(@PathVariable int officeNumber) {
        Office row = officeApi.getOfficeByOfficeNumber(officeNumber);
        if (row != null) {
            return new ResponseEntity<>(row, HttpStatus.OK);
        }
        return new ResponseEntity<>("Office with number " + officeNumber + " not found", HttpStatus.NOT_FOUND);
    }

    @PutMapping(value = "/update/{officeNumber}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> applyUpdate(@PathVariable int officeNumber, @RequestBody Office office) {
        String outcome = officeApi.updateOffice(officeNumber, office);
        return new ResponseEntity<>(outcome, HttpStatus.OK);
    }

    @DeleteMapping(value = "/delete/{officeNumber}")
    public ResponseEntity<?> dropByNumber(@PathVariable int officeNumber) {
        String outcome = officeApi.deleteOneOffice(officeNumber);
        return new ResponseEntity<>(outcome, HttpStatus.OK);
    }

    // A3
    @GetMapping(value = "/free", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> free() {
        return ResponseEntity.ok(officeApi.getFreeOffices());
    }

    @GetMapping(value = "/busiest", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> busiest() {
        Map<String, Object> payload = officeApi.getBusiestOffice();
        if (payload != null) {
            return new ResponseEntity<>(payload, HttpStatus.OK);
        }
        return new ResponseEntity<>("No appointments yet", HttpStatus.OK);
    }
}