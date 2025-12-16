package ru.maxow.task08.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.maxow.task08.entity.Group;
import ru.maxow.task08.service.GroupService;

import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/groups")
public class GroupController {

    private final GroupService groupService;

    @GetMapping
    public String listGroups(Model model) {
        List<Group> groups = groupService.getAllGroupsOrdered();
        model.addAttribute("groups", groups);
        return "groups/index";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("group", new Group());
        return "groups/form";
    }

    @PostMapping
    public String createGroup(@Valid @ModelAttribute("group") Group group,
                              BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "groups/form";
        }
        groupService.save(group);
        return "redirect:/groups";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Group group = groupService.getById(id);
        model.addAttribute("group", group);
        return "groups/form";
    }

    @PostMapping("/{id}")
    public String updateGroup(@PathVariable Long id,
                              @Valid @ModelAttribute("group") Group group,
                              BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "groups/form";
        }
        group.setId(id);
        groupService.save(group);
        return "redirect:/groups";
    }

    @GetMapping("/{id}/delete")
    public String showDeleteConfirm(@PathVariable Long id, Model model) {
        Group group = groupService.getById(id);
        model.addAttribute("group", group);
        return "groups/confirm-delete";
    }

    @PostMapping("/{id}/delete")
    public String deleteGroup(@PathVariable Long id) {
        groupService.delete(id);
        return "redirect:/groups";
    }
}

