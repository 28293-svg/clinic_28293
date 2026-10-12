package kigali.clinic.rw.service;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.data.domain.PageRequest;

import java.util.Optional;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.Office;
import kigali.clinic.rw.repository.OfficeRepository;

@Service
public class OfficeService {

    @Autowired
    private OfficeRepository officeDao;

    private Office lookupByNumber(int officeNumber) {
        return officeDao.findByOfficeNumber(officeNumber).orElse(null);
    }

    public String saveOffice(Office office) {
        if (officeDao.findByOfficeNumber(office.getOfficeNumber()).isPresent()) {
            return "Office with number " + office.getOfficeNumber() + " already exists";
        }
        officeDao.save(office);
        return "saved successfully";
    }

    public List<Office> getAllOffices() {
        return officeDao.findAll();
    }

    public Office getOfficeByOfficeNumber(int officeNumber) {
        return lookupByNumber(officeNumber);
    }

    public String updateOffice(int officeNumber, Office incoming) {
        Optional<Office> maybe = officeDao.findByOfficeNumber(officeNumber);

        if (maybe.isEmpty()) {
            return "Office with that number " + officeNumber + " not found";
        }

        Office target = maybe.get();
        target.setName(incoming.getName());
        target.setOfficeNumber(incoming.getOfficeNumber());
        officeDao.save(target);
        return "Office with number " + officeNumber + " updated successfully";
    }

    public String deleteOneOffice(int officeNumber) {
        Office maybe = lookupByNumber(officeNumber);

        if (maybe == null) {
            return "we don't have office with that office Number " + officeNumber;
        }
        officeDao.deleteById(maybe.getId());
        return "Office with number " + officeNumber + " deleted successfully";
    }

    public List<Office> getFreeOffices() {
        return officeDao.findFree();
    }

    public Map<String, Object> getBusiestOffice() {
        List<Object[]> hits = officeDao.findBusiest(PageRequest.of(0, 1));
        if (hits.isEmpty()) {
            return null;
        }
        Object[] top = hits.get(0);
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("name", top[0]);
        res.put("officeNumber", top[1]);
        res.put("appointments", top[2]);
        return res;
    }
}