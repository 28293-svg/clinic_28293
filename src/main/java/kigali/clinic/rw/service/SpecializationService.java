package kigali.clinic.rw.service;

import java.util.List;
import java.util.UUID;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.repository.SpecializationRepository;
import kigali.clinic.rw.domain.Specialization;

@Service

public class SpecializationService {

    @Autowired
    private SpecializationRepository specDao;

    public String saveSpecialization(Specialization specialization) {
        specDao.save(specialization);
        return "Specialization saved successfully";
    }

    public List<Specialization> getAllSpecializations() {
        return specDao.findAll();
    }

    public Specialization getSpecializationById(UUID id) {
        return specDao.findById(id).orElse(null);
    }

    public String updateSpecialization(UUID id, Specialization incoming) {

        Optional<Specialization> maybe = specDao.findById(id);
        if (maybe.isEmpty()) {
            return "No specialization found with id " + id;
        }

        Specialization target = maybe.get();
        target.setName(incoming.getName());

        specDao.save(target);
        return "updated successfully";
    }

    public String deleteSpecialization(UUID id) {
        if (!specDao.existsById(id)) {
            return "No specialization found with id " + id;
        }
        specDao.deleteById(id);
        return "Specialization deleted successfully";
    }

    public List<Specialization> getSpecsWithNoDoctors() {
        return specDao.findWithNoDoctors();
    }
}