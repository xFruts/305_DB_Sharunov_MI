package ru.maxow.task08.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import ru.maxow.task08.entity.Discipline;
import ru.maxow.task08.service.DisciplineService;

import jakarta.validation.Valid;

@Controller
@RequiredArgsConstructor
@RequestMapping("/disciplines")
public class DisciplineController {

    private final DisciplineService disciplineService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("disciplines", disciplineService.findAll());
        return "disciplines/index";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("discipline", new Discipline());
        return "disciplines/form";
    }

    @PostMapping
    public String create(@Valid Discipline discipline, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("discipline", discipline);
            return "disciplines/form";
        }
        disciplineService.save(discipline);
        return "redirect:/disciplines";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Discipline discipline = disciplineService.getById(id);
        model.addAttribute("discipline", discipline);
        return "disciplines/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid Discipline discipline, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("discipline", discipline);
            return "disciplines/form";
        }
        discipline.setId(id);
        disciplineService.save(discipline);
        return "redirect:/disciplines";
    }

    @GetMapping("/{id}/delete")
    public String deleteConfirm(@PathVariable Long id, Model model) {
        Discipline discipline = disciplineService.getById(id);
        model.addAttribute("discipline", discipline);
        return "disciplines/confirm-delete";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        disciplineService.delete(id);
        return "redirect:/disciplines";
    }
}

