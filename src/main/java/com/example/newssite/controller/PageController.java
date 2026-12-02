package com.example.newssite.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class PageController {

    // @GetMapping("/")
    // public String index(Model model) {
    //     model.addAttribute("title", "Главная");
    //     return "index";
    // }

    @GetMapping("/about")
    public String about(Model model) {
        model.addAttribute("title", "О нас");
        return "about";
    }

    @GetMapping("/contacts")
    public String contacts(Model model) {
        model.addAttribute("title", "Контакты");

        List<ContactItem> contacts = List.of(
                new ContactItem("Телефон",   "+7 (999) 123-45-67"),
                new ContactItem("Email",     "info@newssite.ru"),
                new ContactItem("Адрес",     "г. Москва, ул. 123, д. 123"),
                new ContactItem("Telegram",  "@newssite"),
                new ContactItem("Время работы", "Пн–Пт, 09:00–18:00")
        );
        model.addAttribute("contacts", contacts);

        return "contacts";
    }

    public record ContactItem(String label, String value) {}
}