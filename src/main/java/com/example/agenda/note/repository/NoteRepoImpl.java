package com.example.agenda.note.repository;

import com.example.agenda.note.model.Note;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class NoteRepoImpl implements NoteRepository{

    private final Map<Long, Note> notesMap = new HashMap<>();
    private long nextId = 1L;

    @Override
    public Note save(Note note) {
            if (note.getId() == null) {
                note = new Note(nextId++, note.getTitle(), note.getContent(), note.getTaskId());
            }
            notesMap.put(note.getId(), note);
            return note;

        }

    @Override
    public Optional<Note> findById(Long id) {
        return Optional.empty();
    }

    @Override
    public List<Note> findAll() {
        return List.of();
    }

    @Override
    public List<Note> findByTaskId(Long taskId) {
        return List.of();
    }

    @Override
    public void deleteById(Long id) {
        return note;
    }

}
