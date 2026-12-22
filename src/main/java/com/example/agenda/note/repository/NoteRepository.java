package com.example.agenda.note.repository;

import com.example.agenda.note.model.Note;

import java.util.List;
import java.util.Optional;

public interface NoteRepository {
    Note save(Note note);
    Optional<Note> findById(Long id);
    List<Note> findAll();
    List<Note> findByTaskId(Long taskId);
    void deleteById(Long id);
}
