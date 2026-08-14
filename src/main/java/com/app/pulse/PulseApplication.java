package com.app.pulse;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.app.pulse.cli.PulseCLI;

@SpringBootApplication
public class PulseApplication {

    public static void main(String[] args) throws Exception {
        var context = SpringApplication.run(PulseApplication.class, args);
        PulseCLI cli = context.getBean(PulseCLI.class);
        cli.start();
    }

}
