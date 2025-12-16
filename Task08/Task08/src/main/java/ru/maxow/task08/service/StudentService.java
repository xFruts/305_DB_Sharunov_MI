package ru.maxow.task08.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.maxow.task08.entity.Student;
import ru.maxow.task08.repository.StudentRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudentService {

    private final StudentRepository studentRepository;

    public List<Student> getAllStudentsOrdered() {
        return studentRepository.findAllByOrderByGroup_CodeAscLastNameAsc();
    }

    public List<Student> getStudentsByGroupCode(String groupCode) {
        return studentRepository.findByGroup_CodeOrderByLastNameAsc(groupCode);
    }

    public Student getById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + id));
    }

    @Transactional
    public Student save(Student student) {
        return studentRepository.save(student);
    }

    @Transactional
    public void delete(Long id) {
        studentRepository.deleteById(id);
    }
}

