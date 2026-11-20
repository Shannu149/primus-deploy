package com.example.demo;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminPage {
    @GetMapping({"/admin", "/admin/"})
    public String show(CsrfToken csrfToken) {
        if (csrfToken != null) csrfToken.getToken();
        return "forward:/index.html";
    }
}
