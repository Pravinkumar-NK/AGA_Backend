package com.aquagreen;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.util.TimeZone;
@SpringBootApplication
public class AquaGreenApplication {
    public static void main(String[] args) {
        // The container this runs in defaults to UTC, but every LocalDateTime.now()
        // call in the codebase (createdAt/completedAt/etc.) assumes it's getting
        // wall-clock IST — without this, timestamps get saved ~5.5 hours behind
        // actual Indian time, which is why History timeline entries showed the
        // right date but the wrong time. Setting this before anything else runs
        // makes every LocalDateTime.now() in the app return real IST time.
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata"));
        SpringApplication.run(AquaGreenApplication.class, args);
    }
}
