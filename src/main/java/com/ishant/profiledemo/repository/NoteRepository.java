package com.ishant.profiledemo.repository;

import com.ishant.profiledemo.model.Note;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NoteRepository extends JpaRepository<Note, Long> {
}
