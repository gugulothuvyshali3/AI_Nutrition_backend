package com.nutrismart.controller;

import com.nutrismart.model.Student;
import com.nutrismart.repository.StudentRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
@CrossOrigin(originPatterns = "*")
public class StudentController {

    private final StudentRepository studentRepository;

    public StudentController(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @PostMapping
    public ResponseEntity<?> createStudent(@Valid @RequestBody Student student) {
        try {
            if (student.getName() == null || student.getName().trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Student name is required");
            }
            if (student.getAge() == null || student.getAge() <= 0) {
                return ResponseEntity.badRequest().body("Valid age is required");
            }
            if (student.getBudget() == null || student.getBudget() <= 0) {
                return ResponseEntity.badRequest().body("Daily budget must be greater than zero");
            }

            Student saved = studentRepository.save(student);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error saving student: " + e.getMessage());
        }
    }

    @GetMapping
    public List<Student> getAllStudents() {
        return studentRepository.findAllByOrderByIdDesc();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
        return studentRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateStudent(@PathVariable Long id, @Valid @RequestBody Student updated) {
        return studentRepository.findById(id)
                .map(existing -> {
                    existing.setName(updated.getName());
                    existing.setAge(updated.getAge());
                    existing.setGender(updated.getGender());
                    existing.setHeight(updated.getHeight());
                    existing.setWeight(updated.getWeight());
                    existing.setActivityLevel(updated.getActivityLevel());
                    existing.setGoal(updated.getGoal());
                    existing.setBudget(updated.getBudget());
                    existing.setFoodPreference(updated.getFoodPreference());
                    existing.setAvailableFoods(updated.getAvailableFoods());
                    existing.setAllergies(updated.getAllergies());
                    existing.setHealthCondition(updated.getHealthCondition());
                    existing.setNutritionDetails(updated.getNutritionDetails());
                    return ResponseEntity.ok(studentRepository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteStudent(@PathVariable Long id) {
        if (!studentRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        studentRepository.deleteById(id);
        return ResponseEntity.ok().body("Student deleted successfully");
    }
}
