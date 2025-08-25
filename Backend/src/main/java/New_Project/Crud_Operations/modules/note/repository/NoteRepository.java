package New_Project.Crud_Operations.modules.note.repository;

import New_Project.Crud_Operations.modules.note.model.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NoteRepository extends JpaRepository<Note, Long> {
}
