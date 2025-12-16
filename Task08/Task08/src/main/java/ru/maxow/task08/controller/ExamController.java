package ru.maxow.task08.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.maxow.task08.entity.Discipline;
import ru.maxow.task08.entity.Exam;
import ru.maxow.task08.entity.Student;
import ru.maxow.task08.service.DisciplineService;
import ru.maxow.task08.service.ExamService;
import ru.maxow.task08.service.StudentService;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/students/{studentId}/exams")
public class ExamController {

    private final ExamService examService;
    private final StudentService studentService;
    private final DisciplineService disciplineService;

    @GetMapping
    public String listExams(@PathVariable Long studentId, Model model) {
        Student student = studentService.getById(studentId);
        model.addAttribute("student", student);
        model.addAttribute("exams", examService.getExamsByStudent(studentId));
        return "exams/list";
    }

    @GetMapping("/new")
    public String showCreateForm(@PathVariable Long studentId, Model model) {
        Student student = studentService.getById(studentId);
        Exam exam = new Exam();
        exam.setStudent(student);
        exam.setExamDate(LocalDate.now());

        List<Discipline> disciplines = examService.getAllowedDisciplinesForExam(student, exam.getExamDate());

        model.addAttribute("student", student);
        model.addAttribute("exam", exam);
        model.addAttribute("disciplines", disciplines);
        return "exams/form";
    }

    @PostMapping
    public String createExam(@PathVariable Long studentId,
                             @Valid @ModelAttribute("exam") Exam exam,
                             BindingResult bindingResult,
                             Model model) {
        Student student = studentService.getById(studentId);
        exam.setStudent(student);

        if (bindingResult.hasErrors()) {
            model.addAttribute("student", student);
            model.addAttribute("disciplines", disciplineService.findAll());
            return "exams/form";
        }

        examService.save(exam);
        return "redirect:/students/" + studentId + "/exams";
    }

    @GetMapping("/{examId}/edit")
    public String showEditForm(@PathVariable Long studentId,
                               @PathVariable Long examId,
                               Model model) {
        Student student = studentService.getById(studentId);
        Exam exam = examService.getExamsByStudent(studentId).stream()
                .filter(e -> e.getId().equals(examId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Exam not found: " + examId));

        List<Discipline> disciplines = examService.getAllowedDisciplinesForExam(student, exam.getExamDate());

        model.addAttribute("student", student);
        model.addAttribute("exam", exam);
        model.addAttribute("disciplines", disciplines);
        return "exams/form";
    }

    @PostMapping("/{examId}")
    public String updateExam(@PathVariable Long studentId,
                             @PathVariable Long examId,
                             @Valid @ModelAttribute("exam") Exam exam,
                             BindingResult bindingResult,
                             Model model) {
        Student student = studentService.getById(studentId);
        exam.setStudent(student);
        exam.setId(examId);

        if (bindingResult.hasErrors()) {
            model.addAttribute("student", student);
            model.addAttribute("disciplines", disciplineService.findAll());
            return "exams/form";
        }

        examService.save(exam);
        return "redirect:/students/" + studentId + "/exams";
    }

    @GetMapping("/{examId}/delete")
    public String showDeleteConfirm(@PathVariable Long studentId,
                                    @PathVariable Long examId,
                                    Model model) {
        Student student = studentService.getById(studentId);
        Exam exam = examService.getExamsByStudent(studentId).stream()
                .filter(e -> e.getId().equals(examId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Exam not found: " + examId));

        model.addAttribute("student", student);
        model.addAttribute("exam", exam);
        return "exams/confirm-delete";
    }

    @PostMapping("/{examId}/delete")
    public String deleteExam(@PathVariable Long studentId,
                             @PathVariable Long examId) {
        examService.delete(examId);
        return "redirect:/students/" + studentId + "/exams";
    }
}

