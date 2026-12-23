package com.meditrack;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MediTrackApplication {

    @Value("${server.port:8080}")
    private String port;

    public static void main(String[] args) {
        SpringApplication.run(MediTrackApplication.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void printApplicationUrl() {
        System.out.println("\n--------------------------------------------------");
        System.out.println("  MediTrack is running!");
        System.out.println("  Open: http://localhost:" + port + "/login");
        System.out.println("--------------------------------------------------\n");
    }
}