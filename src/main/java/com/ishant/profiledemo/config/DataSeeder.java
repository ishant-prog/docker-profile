package com.ishant.profiledemo.config;

import com.ishant.profiledemo.model.Note;
import com.ishant.profiledemo.repository.NoteRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Sample data for every profile EXCEPT prod (production data must never be auto-seeded). */
@Component
@Profile("!prod")
public class DataSeeder implements CommandLineRunner {

    private final NoteRepository repository;

    public DataSeeder(NoteRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() == 0) {
            repository.save(new Note("Welcome", "This note exists only in non-prod profiles."));
            repository.save(new Note("Dev tip", "Open /h2-console to browse the in-memory database."));
            repository.save(new Note("Profiles", "Switch with SPRING_PROFILES_ACTIVE=dev|prod."));
        }
    }
}
