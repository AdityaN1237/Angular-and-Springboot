package New_Project.Crud_Operations.modules.Calculator.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import New_Project.Crud_Operations.modules.Calculator.model.CalculatorOperation;
import New_Project.Crud_Operations.modules.Calculator.repository.CalculatorRepository;
import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;
import net.objecthunter.exp4j.function.Function;
import net.objecthunter.exp4j.operator.Operator;

@RestController
@RequestMapping("/api/calculator")
public class CalculatorController {

    @Autowired
    private CalculatorRepository repository;

    // Perform calculation & save history
    @PostMapping("/operations")
    public ResponseEntity<CalculatorOperation> calculate(@RequestBody CalculatorOperation request) {
        String expression = request.getExpression();
        double result;

        try {
            // 🔹 Custom functions
            Expression exp = new ExpressionBuilder(expression)
                    // Trigonometry in degrees
                    .function(new Function("sin", 1) {
                        @Override
                        public double apply(double... args) { return Math.sin(Math.toRadians(args[0])); }
                    })
                    .function(new Function("cos", 1) {
                        @Override
                        public double apply(double... args) { return Math.cos(Math.toRadians(args[0])); }
                    })
                    .function(new Function("tan", 1) {
                        @Override
                        public double apply(double... args) { return Math.tan(Math.toRadians(args[0])); }
                    })
                    .function(new Function("asin", 1) {
                        @Override
                        public double apply(double... args) { return Math.toDegrees(Math.asin(args[0])); }
                    })
                    .function(new Function("acos", 1) {
                        @Override
                        public double apply(double... args) { return Math.toDegrees(Math.acos(args[0])); }
                    })
                    .function(new Function("atan", 1) {
                        @Override
                        public double apply(double... args) { return Math.toDegrees(Math.atan(args[0])); }
                    })
                    // Logarithms
                    .function(new Function("ln", 1) {
                        @Override
                        public double apply(double... args) { return Math.log(args[0]); }
                    })
                    .function(new Function("log10", 1) {
                        @Override
                        public double apply(double... args) { return Math.log10(args[0]); }
                    })
                    // Factorial
                    .function(new Function("fact", 1) {
                        @Override
                        public double apply(double... args) {
                            double n = args[0];
                            if (n < 0) throw new IllegalArgumentException("Factorial of negative number");
                            double f = 1;
                            for (int i = 2; i <= (int)n; i++) f *= i;
                            return f;
                        }
                    })
                    // Constants
                    .variable("pi")
                    .variable("e")
                    .build()
                    .setVariable("pi", Math.PI)
                    .setVariable("e", Math.E);

            result = exp.evaluate();

        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }

        CalculatorOperation op = repository.save(new CalculatorOperation(expression, result));
        return ResponseEntity.ok(op);
    }

    // Get all history
    @GetMapping("/history")
    public ResponseEntity<List<CalculatorOperation>> getHistory() {
        return ResponseEntity.ok(repository.findAll());
    }

    // Delete by ID
    @DeleteMapping("/history/{id}")
    public ResponseEntity<Void> deleteOperation(@PathVariable Long id) {
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // Delete all history
    @DeleteMapping("/history")
    public ResponseEntity<Void> clearHistory() {
        repository.deleteAll();
        return ResponseEntity.noContent().build();
    }
}
