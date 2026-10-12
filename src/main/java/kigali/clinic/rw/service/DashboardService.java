package kigali.clinic.rw.service;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.repository.AppointmentRepository;
import kigali.clinic.rw.repository.DoctorRepository;
import kigali.clinic.rw.repository.OfficeRepository;
import kigali.clinic.rw.repository.PatientRepository;
import kigali.clinic.rw.repository.PrescriptionRepository;

@Service
public class DashboardService {

    @Autowired
    private PatientRepository patientDao;

    @Autowired
    private DoctorRepository doctorDao;

    @Autowired
    private OfficeRepository officeDao;

    @Autowired
    private AppointmentRepository apptDao;

    @Autowired
    private PrescriptionRepository rxDao;

    public Map<String, Long> summary() {
        Map<String, Long> m = new LinkedHashMap<>();
        m.put("patients", patientDao.count());
        m.put("doctors", doctorDao.count());
        m.put("freeOffices", (long) officeDao.findFree().size());
        m.put("appointmentsToday", apptDao.countByAppointmentDate(java.sql.Date.valueOf(LocalDate.now())));
        m.put("scheduled", apptDao.countByStatus(AppointmentStatus.SCHEDULED));
        m.put("prescriptions", rxDao.count());
        return m;
    }
}
