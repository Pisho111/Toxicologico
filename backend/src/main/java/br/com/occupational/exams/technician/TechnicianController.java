package br.com.occupational.exams.technician;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(path = "/api/technicians", produces = MediaType.APPLICATION_JSON_VALUE)
public class TechnicianController {

    private final TechnicianRepository technicians;

    public TechnicianController(TechnicianRepository technicians) {
        this.technicians = technicians;
    }

    @GetMapping
    public List<TechnicianEntity> list() {
        return technicians.findByActiveTrueOrderByNameAsc();
    }
}
