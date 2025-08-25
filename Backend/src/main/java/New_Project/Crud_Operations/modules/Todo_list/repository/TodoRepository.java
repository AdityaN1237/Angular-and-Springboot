package New_Project.Crud_Operations.modules.Todo_list.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import New_Project.Crud_Operations.modules.Todo_list.model.Todo;

public interface TodoRepository extends JpaRepository<Todo, Long> {
}
