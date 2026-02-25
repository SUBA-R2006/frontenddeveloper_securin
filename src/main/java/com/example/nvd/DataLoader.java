package com.example.nvd;



import com.example.nvd.service.CveService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final CveService cveService;

    public DataLoader(CveService cveService) {
        this.cveService = cveService;
    }

    @Override
    public void run(String... args) {
        System.out.println("Fetching CVEs...");
        cveService.fetchAndStoreCves();
    }
}