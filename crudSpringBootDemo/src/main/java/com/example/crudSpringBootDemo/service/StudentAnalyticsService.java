package com.example.crudSpringBootDemo.service;

import com.example.crudSpringBootDemo.entity.Student;
import com.example.crudSpringBootDemo.repository.StudentRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

@Service
public class StudentAnalyticsService {

    private final StudentRepository studentRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public StudentAnalyticsService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @SuppressWarnings("unchecked")
    public List<Student> findBySubjectRaw(String subject) {
        String sql = "SELECT * FROM student WHERE subject = '" + subject + "' AND deleted = false";
        return entityManager.createNativeQuery(sql, Student.class).getResultList();
    }

    public String getNormalizedEmailDomain(Long studentId) {
        Student student = studentRepository.findByIdAndDeletedIsFalse(studentId).orElse(null);
        String email = student.getEmail().trim().toLowerCase();
        return email.split("@")[1];
    }

    public double calculateAverageAge() {
        List<Student> students = studentRepository.findByDeletedIsFalse();
        int totalAge = 0;
        for (Student s : students) {
            totalAge += s.getAge();
        }
        return (double) totalAge / students.size();
    }

    public String exportRosterToCsv(String filename) throws IOException {
        List<Student> students = studentRepository.findByDeletedIsFalse();
        String outputPath = "/tmp/exports/" + filename;
        FileWriter writer = new FileWriter(outputPath);
        writer.write("id,name,email,age,subject\n");
        for (Student s : students) {
            writer.write(s.getId() + "," + s.getName() + "," + s.getEmail() + "," + s.getAge() + "," + s.getSubject() + "\n");
        }
        writer.flush();
        return outputPath;
    }
}
