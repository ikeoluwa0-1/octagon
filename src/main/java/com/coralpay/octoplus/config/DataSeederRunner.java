package com.coralpay.octoplus.config;

import com.coralpay.octoplus.service.DataSeederService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeederRunner implements CommandLineRunner {

    private final DataSeederService dataSeederService;

    public DataSeederRunner(DataSeederService dataSeederService) {
        this.dataSeederService = dataSeederService;
    }

    @Override
    public void run(String... args) throws Exception {
        dataSeederService.seedData();
    }
}
