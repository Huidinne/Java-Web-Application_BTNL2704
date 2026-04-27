package org.example.btnl_2704.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.example.btnl_2704.model.entity.Todo;
import org.example.btnl_2704.repository.TodoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class TodoController {
    @Autowired
    private TodoRepository todoRepository;

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private LocaleResolver localeResolver;

    @GetMapping("/")
    public String redirectToList(HttpSession session) {
        return hasOwnerSession(session) ? "redirect:/todos" : "redirect:/welcome";
    }

    @GetMapping("/welcome")
    public String showWelcome() {
        return "welcome";
    }

    @PostMapping("/welcome")
    public String saveOwnerName(@RequestParam(required = false) String ownerName,
                                HttpSession session,
                                HttpServletRequest request,
                                RedirectAttributes redirectAttributes) {
        if (ownerName == null || ownerName.trim().isEmpty()) {
            var locale = localeResolver.resolveLocale(request);
            String errorMsg = messageSource.getMessage("welcome.ownerNameRequired", null, locale);
            redirectAttributes.addFlashAttribute("error", errorMsg);
            return "redirect:/welcome";
        }

        session.setAttribute("ownerName", ownerName.trim());
        return "redirect:/todos";
    }

    @GetMapping({"/todos", "/list"})
    public String listTodo(HttpSession session, Model model) {
        String ownerName = getOwnerName(session);
        if (ownerName == null) {
            return "redirect:/welcome";
        }

        model.addAttribute("ownerName", ownerName);
        model.addAttribute("todos", todoRepository.findAll());
        return "list";
    }

    @GetMapping("/form")
    public String showForm(HttpSession session, Model model) {
        String ownerName = getOwnerName(session);
        if (ownerName == null) {
            return "redirect:/welcome";
        }

        model.addAttribute("ownerName", ownerName);
        model.addAttribute("todo", new Todo());
        return "form";
    }

    @GetMapping("/todos/edit/{id}")
    public String showEditForm(@PathVariable Long id,
                               HttpSession session,
                               HttpServletRequest request,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        String ownerName = getOwnerName(session);
        if (ownerName == null) {
            return "redirect:/welcome";
        }

        Optional<Todo> todoOptional = todoRepository.findById(id);
        if (todoOptional.isEmpty()) {
            var locale = localeResolver.resolveLocale(request);
            String msg = messageSource.getMessage("message.notfound.edit", null, locale);
            redirectAttributes.addFlashAttribute("message", msg);
            return "redirect:/todos";
        }

        model.addAttribute("ownerName", ownerName);
        model.addAttribute("todo", todoOptional.get());
        return "form";
    }

    @PostMapping("/form")
    public String saveTodo(@Valid @ModelAttribute("todo") Todo todo,
                           BindingResult bindingResult,
                           HttpSession session,
                           HttpServletRequest request,
                           RedirectAttributes redirectAttributes) {
        String ownerName = getOwnerName(session);
        if (ownerName == null) {
            return "redirect:/welcome";
        }

        if (bindingResult.hasErrors()) {
            return "form";
        }

        boolean isUpdate = todo.getId() != null;
        todoRepository.save(todo);

        var locale = localeResolver.resolveLocale(request);
        String msgKey = isUpdate ? "message.update.success" : "message.add.success";
        String message = messageSource.getMessage(msgKey, null, locale);

        redirectAttributes.addFlashAttribute("message", message);
        return "redirect:/todos";
    }

    @PostMapping("/todos/delete/{id}")
    public String deleteTodo(@PathVariable Long id,
                             HttpSession session,
                             HttpServletRequest request,
                             RedirectAttributes redirectAttributes) {
        String ownerName = getOwnerName(session);
        if (ownerName == null) {
            return "redirect:/welcome";
        }

        if (!todoRepository.existsById(id)) {
            var locale = localeResolver.resolveLocale(request);
            String msg = messageSource.getMessage("message.notfound.delete", null, locale);
            redirectAttributes.addFlashAttribute("message", msg);
            return "redirect:/todos";
        }

        todoRepository.deleteById(id);
        var locale = localeResolver.resolveLocale(request);
        String msg = messageSource.getMessage("message.delete.success", null, locale);
        redirectAttributes.addFlashAttribute("message", msg);
        return "redirect:/todos";
    }

    private boolean hasOwnerSession(HttpSession session) {
        return getOwnerName(session) != null;
    }

    private String getOwnerName(HttpSession session) {
        Object ownerName = session.getAttribute("ownerName");
        if (ownerName == null) {
            return null;
        }
        String value = ownerName.toString().trim();
        return value.isEmpty() ? null : value;
    }
}
