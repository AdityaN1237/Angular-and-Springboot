package New_Project.Crud_Operations.modules.Tutorials.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import New_Project.Crud_Operations.modules.Tutorials.model.Tutorial;
import New_Project.Crud_Operations.modules.Tutorials.repository.TutorialRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tutorials")
public class TutorialController {

    @Autowired
    private TutorialRepository tutorialRepository;

    // Create new Tutorial
    @PostMapping
    public ResponseEntity<Tutorial> createTutorial(@RequestBody Tutorial tutorial) {
        Tutorial _tutorial = tutorialRepository
                .save(new Tutorial(tutorial.getTitle(), tutorial.getDescription(), tutorial.isPublished()));
        return ResponseEntity.ok(_tutorial);
    }

    // Get all Tutorials (with optional title filter)
    @GetMapping
    public ResponseEntity<List<Tutorial>> getAllTutorials(@RequestParam(required = false) String title) {
        List<Tutorial> tutorials = new ArrayList<>();

        if (title == null)
            tutorialRepository.findAll().forEach(tutorials::add);
        else
            tutorialRepository.findByTitleContaining(title).forEach(tutorials::add);

        if (tutorials.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(tutorials);
    }

    // Get Tutorial by ID
    @GetMapping("/{id}")
    public ResponseEntity<Tutorial> getTutorialById(@PathVariable("id") long id) {
        Optional<Tutorial> tutorialData = tutorialRepository.findById(id);

        if (tutorialData.isPresent()) {
            return ResponseEntity.ok(tutorialData.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Update Tutorial by ID
    @PutMapping("/{id}")
    public ResponseEntity<Tutorial> updateTutorial(@PathVariable("id") long id, @RequestBody Tutorial tutorial) {
        Optional<Tutorial> tutorialData = tutorialRepository.findById(id);

        if (tutorialData.isPresent()) {
            Tutorial _tutorial = tutorialData.get();
            _tutorial.setTitle(tutorial.getTitle());
            _tutorial.setDescription(tutorial.getDescription());
            _tutorial.setPublished(tutorial.isPublished());
            return ResponseEntity.ok(tutorialRepository.save(_tutorial));
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Delete Tutorial by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTutorial(@PathVariable("id") long id) {
        try {
            tutorialRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    // Delete all Tutorials
    @DeleteMapping
    public ResponseEntity<Void> deleteAllTutorials() {
        try {
            tutorialRepository.deleteAll();
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
