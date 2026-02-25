package com.example.nvd.controller;



import com.example.nvd.model.Cve;
import com.example.nvd.service.CveService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cves")
@CrossOrigin
public class CveController {

    private final CveService cveService;

    // ✅ Constructor Injection (IMPORTANT)
    public CveController(CveService cveService) {
        this.cveService = cveService;
    }

    // ✅ Fetch API endpoint
    @GetMapping("/fetch")
    public String fetchCves() {
        cveService.fetchAndStoreCves();
        return "Fetch Completed";
    }

    // Existing methods
    @GetMapping("/list")
    public Page<Cve> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return cveService.getAll(page, size);
    }

    @GetMapping("/{id}")
    public Cve getById(@PathVariable String id) {
        return cveService.getById(id);
    }
}