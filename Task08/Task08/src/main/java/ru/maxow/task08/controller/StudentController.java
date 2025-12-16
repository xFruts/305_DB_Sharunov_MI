package ru.maxow.task08.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.maxow.task08.entity.Group;
import ru.maxow.task08.entity.Student;
import ru.maxow.task08.service.GroupService;
import ru.maxow.task08.service.StudentService;

import jakarta.validation.Valid;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping({"/", "/students"})
public class StudentController {

    private final StudentService studentService;
    private final GroupService groupService;

    @GetMapping
    public String listStudents(@RequestParam(value = "group", required = false) String groupCode,
                               Model model) {
        List<Group> groups = groupService.getAllGroupsOrdered();
        model.addAttribute("groups", groups);
        model.addAttribute("selectedGroup", groupCode);

        if (groupCode != null && !groupCode.isBlank()) {
            model.addAttribute("students", studentService.getStudentsByGroupCode(groupCode));
        } else {
            model.addAttribute("students", studentService.getAllStudentsOrdered());
        }

        return "students/index";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("student", new Student());
        model.addAttribute("groups", groupService.getAllGroupsOrdered());
        return "students/form";
    }

    @PostMapping
    public String createStudent(@Valid @ModelAttribute("student") Student student,
                                BindingResult bindingResult,
                                Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("groups", groupService.getAllGroupsOrdered());
            return "students/form";
        }
        studentService.save(student);
        return "redirect:/students";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Student student = studentService.getById(id);
        model.addAttribute("student", student);
        model.addAttribute("groups", groupService.getAllGroupsOrdered());
        return "students/form";
    }

    @PostMapping("/{id}")
    public String updateStudent(@PathVariable Long id,
                                @Valid @ModelAttribute("student") Student student,
                                BindingResult bindingResult,
                                Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("groups", groupService.getAllGroupsOrdered());
            return "students/form";
        }
        student.setId(id);
        studentService.save(student);
        return "redirect:/students";
    }

    @GetMapping("/{id}/delete")
    public String showDeleteConfirm(@PathVariable Long id, Model model) {
        model.addAttribute("student", studentService.getById(id));
        return "students/confirm-delete";
    }

    @PostMapping("/{id}/delete")
    public String deleteStudent(@PathVariable Long id) {
        studentService.delete(id);
        return "redirect:/students";
    }
}

