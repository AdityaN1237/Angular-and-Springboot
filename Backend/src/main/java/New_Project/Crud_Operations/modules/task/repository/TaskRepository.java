package New_Project.Crud_Operations.modules.task.repository;

import New_Project.Crud_Operations.modules.task.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByAssignedTo(Long userId);
}
