package com.esprit.livraison.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RefreshScope
@RestController
public class WelcomeController {
    @Value("${vendo.welcome:Bienvenue au service de livraison}")
    private String welcome;

    @GetMapping("/welcome")
    public String welcome() {
        return welcome;
    }
}
