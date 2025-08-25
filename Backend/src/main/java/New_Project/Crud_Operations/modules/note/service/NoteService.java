package New_Project.Crud_Operations.modules.note.service;

import New_Project.Crud_Operations.modules.note.model.Note;
import New_Project.Crud_Operations.modules.note.repository.NoteRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class NoteService {

    private final NoteRepository noteRepository;

    public NoteService(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
    }

    public Note createNote(Note note) {
        return noteRepository.save(note);
    }

    public List<Note> getAllNotes() {
        return noteRepository.findAll();
    }

    public Note updateNote(Long id, Note noteDetails) {
        Note note = noteRepository.findById(id).orElseThrow(() -> new RuntimeException("Note not found"));
        note.setTitle(noteDetails.getTitle());
        note.setTags(noteDetails.getTags());
        note.setPriority(noteDetails.getPriority());
        note.setDescription(noteDetails.getDescription());
        return noteRepository.save(note);
    }

    public void deleteNote(Long id) {
        noteRepository.deleteById(id);
    }

    public void deleteAllNotes() {
        noteRepository.deleteAll();
    }

}
