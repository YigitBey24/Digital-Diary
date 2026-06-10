package com.fileEncryption.secure_notes_api.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/test")
    public String test() {
    	
        return "Backend calisiyor, Görev başarılı"+"Dosya ve web mobil bitirme projesi";
        
    }
}