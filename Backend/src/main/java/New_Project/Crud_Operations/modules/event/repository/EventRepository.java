package New_Project.Crud_Operations.modules.event.repository;

import New_Project.Crud_Operations.modules.event.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, Long> {
}
