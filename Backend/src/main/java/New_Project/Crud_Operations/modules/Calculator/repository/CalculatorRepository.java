package New_Project.Crud_Operations.modules.Calculator.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import New_Project.Crud_Operations.modules.Calculator.model.CalculatorOperation;

public interface CalculatorRepository extends JpaRepository<CalculatorOperation, Long> {
}
